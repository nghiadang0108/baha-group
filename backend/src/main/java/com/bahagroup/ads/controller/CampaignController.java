package com.bahagroup.ads.controller;

import com.bahagroup.ads.adapter.AdPlatformAdapter;
import com.bahagroup.ads.adapter.PlatformAdapterRegistry;
import com.bahagroup.ads.model.BudgetEstimate;
import com.bahagroup.ads.model.CampaignDraft;
import com.bahagroup.ads.model.PlatformSubmissionResult;
import com.bahagroup.ads.model.TelegramLogEntry;
import com.bahagroup.ads.model.ValidationIssue;
import com.bahagroup.ads.security.JwtService;
import com.bahagroup.ads.service.CampaignValidationService;
import com.bahagroup.ads.service.StorageService;
import com.bahagroup.ads.service.TelegramService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/campaigns")
public class CampaignController {

    private final StorageService storageService;
    private final CampaignValidationService validationService;
    private final PlatformAdapterRegistry adapterRegistry;
    private final TelegramService telegramService;

    public CampaignController(
            StorageService storageService,
            CampaignValidationService validationService,
            PlatformAdapterRegistry adapterRegistry,
            TelegramService telegramService
    ) {
        this.storageService = storageService;
        this.validationService = validationService;
        this.adapterRegistry = adapterRegistry;
        this.telegramService = telegramService;
    }

    public record SaveCampaignRequest(String mode, CampaignDraft campaign) {}
    public record ApprovalActionRequest(String action, String note) {}
    public record ToggleStatusRequest(boolean activate) {}

    private JwtService.JwtClaims currentClaims(Authentication auth) {
        if (auth != null && auth.getPrincipal() instanceof JwtService.JwtClaims claims) {
            return claims;
        }
        return new JwtService.JwtClaims("usr_owner_1", "owner@bahagroup.vn", "OWNER");
    }

    @GetMapping
    public Map<String, Object> listAll(Authentication auth) {
        JwtService.JwtClaims claims = currentClaims(auth);
        boolean isAdmin = "ADMIN".equalsIgnoreCase(claims.role());
        return Map.of(
                "ok", true,
                "campaigns", storageService.listCampaigns(claims.userId(), isAdmin),
                "telegramLogs", storageService.listTelegramLogs(claims.userId(), isAdmin)
        );
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> saveOrSubmit(
            @RequestBody SaveCampaignRequest req,
            Authentication auth
    ) {
        if (req.campaign() == null) {
            return ResponseEntity.badRequest().body(Map.of("ok", false, "error", "Thiếu dữ liệu chiến dịch."));
        }

        JwtService.JwtClaims claims = currentClaims(auth);
        CampaignDraft draft = req.campaign();
        String now = Instant.now().toString();
        if (draft.getId() == null || draft.getId().isBlank()) {
            draft.setId("cmp_" + UUID.randomUUID().toString().substring(0, 8));
        }
        draft.setOwnerId(claims.userId());
        if (draft.getCreatedAt() == null || draft.getCreatedAt().isBlank()) {
            draft.setCreatedAt(now);
        }
        draft.setUpdatedAt(now);

        if (draft.getCampaignName() == null || draft.getCampaignName().isBlank()) {
            draft.setCampaignName(
                    draft.getProductName() != null && !draft.getProductName().isBlank()
                            ? draft.getProductName()
                            : "Chiến dịch mới"
            );
        }
        if (draft.getStartDate() == null || draft.getStartDate().isBlank()) {
            draft.setStartDate(LocalDate.now().toString());
        }

        AdPlatformAdapter adapter = adapterRegistry.getAdapter(draft.getPlatform());

        if ("draft".equalsIgnoreCase(req.mode())) {
            draft.setStatus("Bản nháp");
            draft.setSimulated(!adapter.hasLiveCredentials());
            draft.setPlatformPayloadPreview(adapter.buildPayload(draft));
            storageService.upsertCampaign(draft);

            return ResponseEntity.ok(Map.of(
                    "ok", true,
                    "campaign", draft,
                    "message", "Đã lưu bản nháp thành công."
            ));
        }

        List<ValidationIssue> issues = validationService.validate(draft);
        List<ValidationIssue> errors = issues.stream()
                .filter(i -> "error".equals(i.severity()))
                .toList();
        if (!errors.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of(
                    "ok", false,
                    "error", errors.get(0).message(),
                    "issues", issues
            ));
        }

        BudgetEstimate estimate = validationService.calculateBudgetEstimate(draft);
        if (estimate.requiresManagerApproval()) {
            draft.setStatus("Chờ phê duyệt");
            draft.setRequiresApproval(true);
            draft.setSimulated(!adapter.hasLiveCredentials());
            draft.setPlatformPayloadPreview(adapter.buildPayload(draft));
            storageService.upsertCampaign(draft);

            TelegramLogEntry tgLog = telegramService.sendNotification(
                    draft,
                    "APPROVAL_REQUIRED",
                    null,
                    "Ngân sách ngày vượt ngưỡng an toàn. Vui lòng quản lý vào mục Quản lý chiến dịch để phê duyệt."
            );
            storageService.appendTelegramLog(tgLog, claims.userId());

            Map<String, Object> body = new LinkedHashMap<>();
            body.put("ok", true);
            body.put("campaign", draft);
            body.put("telegramLog", tgLog);
            body.put("message", "Chiến dịch đã được lưu ở trạng thái Chờ phê duyệt và đã gửi thông báo Telegram.");
            return ResponseEntity.ok(body);
        }

        PlatformSubmissionResult submission = adapter.submitCampaign(draft);
        draft.setSimulated(submission.isSimulated());
        draft.setPlatformPayloadPreview(submission.payloadPreview());
        draft.setExternalCampaignId(submission.externalCampaignId());
        draft.setExternalAdSetId(submission.externalAdSetId());
        draft.setExternalAdId(submission.externalAdId());

        if (!submission.success()) {
            draft.setStatus("Bản nháp");
            draft.setLastError(submission.error() != null ? submission.error() : submission.message());
            storageService.upsertCampaign(draft);

            TelegramLogEntry errLog = telegramService.sendNotification(
                    draft, "INTEGRATION_ERROR", null, draft.getLastError()
            );
            storageService.appendTelegramLog(errLog, claims.userId());

            return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(Map.of(
                    "ok", false,
                    "error", draft.getLastError(),
                    "campaign", draft,
                    "telegramLog", errLog
            ));
        }

        draft.setStatus(submission.status());
        draft.setLastError(null);
        storageService.upsertCampaign(draft);

        TelegramLogEntry tgLog = telegramService.sendNotification(
                draft, "CREATED", null, submission.message()
        );
        storageService.appendTelegramLog(tgLog, claims.userId());

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("ok", true);
        body.put("campaign", draft);
        body.put("telegramLog", tgLog);
        body.put("message", submission.message());
        return ResponseEntity.ok(body);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Map<String, Object>> approveOrReject(
            @PathVariable String id,
            @RequestBody ApprovalActionRequest req,
            Authentication auth
    ) {
        JwtService.JwtClaims claims = currentClaims(auth);
        CampaignDraft existing = storageService.findById(id).orElse(null);
        if (existing == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("ok", false, "error", "Không tìm thấy chiến dịch."));
        }

        String note = req.note() == null ? "" : req.note().trim();
        existing.setUpdatedAt(Instant.now().toString());

        if ("reject".equalsIgnoreCase(req.action())) {
            existing.setStatus("Đã từ chối");
            existing.setApprovalNote(note.isEmpty() ? "Quản lý từ chối phê duyệt" : note);
            storageService.upsertCampaign(existing);

            TelegramLogEntry tgLog = telegramService.sendNotification(
                    existing, "REJECTED", null, existing.getApprovalNote()
            );
            storageService.appendTelegramLog(tgLog, existing.getOwnerId());

            return ResponseEntity.ok(Map.of(
                    "ok", true,
                    "campaign", existing,
                    "telegramLog", tgLog,
                    "message", "Đã từ chối chiến dịch và gửi thông báo Telegram."
            ));
        }

        if ("approve".equalsIgnoreCase(req.action())) {
            AdPlatformAdapter adapter = adapterRegistry.getAdapter(existing.getPlatform());
            PlatformSubmissionResult submission = adapter.submitCampaign(existing);

            existing.setSimulated(submission.isSimulated());
            existing.setPlatformPayloadPreview(submission.payloadPreview());
            existing.setExternalCampaignId(submission.externalCampaignId());
            existing.setExternalAdSetId(submission.externalAdSetId());
            existing.setExternalAdId(submission.externalAdId());
            existing.setApprovalNote(note.isEmpty() ? "Quản lý đã phê duyệt" : note);

            if (!submission.success()) {
                existing.setLastError(submission.error() != null ? submission.error() : submission.message());
                storageService.upsertCampaign(existing);

                TelegramLogEntry errLog = telegramService.sendNotification(
                        existing, "INTEGRATION_ERROR", null, existing.getLastError()
                );
                storageService.appendTelegramLog(errLog, existing.getOwnerId());

                return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(Map.of(
                        "ok", false,
                        "error", existing.getLastError(),
                        "campaign", existing,
                        "telegramLog", errLog
                ));
            }

            existing.setStatus(submission.status());
            existing.setLastError(null);
            storageService.upsertCampaign(existing);

            TelegramLogEntry tgLog = telegramService.sendNotification(
                    existing, "APPROVED", null, existing.getApprovalNote() + ". " + submission.message()
            );
            storageService.appendTelegramLog(tgLog, existing.getOwnerId());

            return ResponseEntity.ok(Map.of(
                    "ok", true,
                    "campaign", existing,
                    "telegramLog", tgLog,
                    "message", "Đã phê duyệt chiến dịch và gửi thông báo Telegram."
            ));
        }

        return ResponseEntity.badRequest().body(Map.of(
                "ok", false,
                "error", "Hành động không hợp lệ."
        ));
    }

    @PostMapping("/{id}/toggle-status")
    public ResponseEntity<Map<String, Object>> toggleStatus(
            @PathVariable String id,
            @RequestBody ToggleStatusRequest req
    ) {
        CampaignDraft existing = storageService.findById(id).orElse(null);
        if (existing == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("ok", false, "error", "Không tìm thấy chiến dịch."));
        }

        AdPlatformAdapter adapter = adapterRegistry.getAdapter(existing.getPlatform());
        PlatformSubmissionResult res = adapter.toggleCampaignStatus(existing, req.activate());
        if (!res.success()) {
            return ResponseEntity.badRequest().body(Map.of(
                    "ok", false,
                    "error", res.error() != null ? res.error() : res.message()
            ));
        }

        existing.setStatus(res.status());
        existing.setUpdatedAt(Instant.now().toString());
        storageService.upsertCampaign(existing);

        TelegramLogEntry tgLog = telegramService.sendNotification(
                existing, "APPROVED", null, res.message()
        );
        storageService.appendTelegramLog(tgLog, existing.getOwnerId());

        return ResponseEntity.ok(Map.of(
                "ok", true,
                "campaign", existing,
                "telegramLog", tgLog,
                "message", res.message()
        ));
    }

    @GetMapping("/{id}/insights")
    public ResponseEntity<Map<String, Object>> syncInsights(@PathVariable String id) {
        CampaignDraft existing = storageService.findById(id).orElse(null);
        if (existing == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("ok", false, "error", "Không tìm thấy chiến dịch."));
        }

        AdPlatformAdapter adapter = adapterRegistry.getAdapter(existing.getPlatform());
        AdPlatformAdapter.InsightsSnapshot snap = adapter.fetchInsights(existing);
        if (!snap.success()) {
            return ResponseEntity.badRequest().body(Map.of(
                    "ok", false,
                    "error", snap.error()
            ));
        }

        existing.setInsightsReach(snap.reach());
        existing.setInsightsImpressions(snap.impressions());
        existing.setInsightsSpendVnd(snap.spendVnd());
        existing.setInsightsResults(snap.results());
        existing.setInsightsUpdatedAt(Instant.now().toString());
        storageService.upsertCampaign(existing);

        return ResponseEntity.ok(Map.of(
                "ok", true,
                "campaign", existing,
                "message", "Đã đồng bộ số liệu hiệu quả thực tế từ nền tảng."
        ));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> delete(@PathVariable String id) {
        boolean removed = storageService.deleteCampaign(id);
        if (!removed) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("ok", false, "error", "Không tìm thấy chiến dịch để xóa."));
        }
        return ResponseEntity.ok(Map.of("ok", true));
    }
}
