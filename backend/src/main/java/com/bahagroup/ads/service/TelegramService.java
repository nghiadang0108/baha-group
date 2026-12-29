package com.bahagroup.ads.service;

import com.bahagroup.ads.adapter.AdPlatformAdapter;
import com.bahagroup.ads.adapter.PlatformAdapterRegistry;
import com.bahagroup.ads.config.AppProperties;
import com.bahagroup.ads.model.BudgetEstimate;
import com.bahagroup.ads.model.CampaignDraft;
import com.bahagroup.ads.model.TelegramLogEntry;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Service
public class TelegramService {

    private final AppProperties appProperties;
    private final PlatformAdapterRegistry adapterRegistry;
    private final CampaignValidationService validationService;
    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    public TelegramService(
            AppProperties appProperties,
            PlatformAdapterRegistry adapterRegistry,
            CampaignValidationService validationService,
            RestClient.Builder restClientBuilder,
            ObjectMapper objectMapper
    ) {
        this.appProperties = appProperties;
        this.adapterRegistry = adapterRegistry;
        this.validationService = validationService;
        this.restClient = restClientBuilder.build();
        this.objectMapper = objectMapper;
    }

    public boolean isConfigured() {
        String token = appProperties.getTelegram().getBotToken();
        String chatId = appProperties.getTelegram().getChatId();
        return token != null && !token.trim().isEmpty()
                && chatId != null && !chatId.trim().isEmpty();
    }

    public String formatCampaignMessage(CampaignDraft campaign, String eventType, String extraNote) {
        AdPlatformAdapter adapter = adapterRegistry.getAdapter(campaign.getPlatform());
        BudgetEstimate estimate = validationService.calculateBudgetEstimate(campaign);

        String header = switch (eventType) {
            case "APPROVAL_REQUIRED" -> "⏳ YÊU CẦU PHÊ DUYỆT CHIẾN DỊCH (NGÂN SÁCH CAO)";
            case "APPROVED" -> "✅ CHIẾN DỊCH ĐÃ ĐƯỢC PHÊ DUYỆT";
            case "REJECTED" -> "❌ CHIẾN DỊCH ĐÃ BỊ TỪ CHỐI";
            case "VALIDATION_WARNING" -> "⚠️ CẢNH BÁO THIẾU THÔNG TIN CHIẾN DỊCH";
            case "INTEGRATION_ERROR" -> "🚨 LỖI KẾT NỐI NỀN TẢNG QUẢNG CÁO";
            case "TEST" -> "🔔 KIỂM TRA KẾT NỐI TELEGRAM TỪ BAHA ADS";
            default -> "📢 CHIẾN DỊCH QUẢNG CÁO MỚI ĐÃ ĐƯỢC TẠO";
        };

        StringBuilder sb = new StringBuilder();
        sb.append(header).append("\n");
        sb.append("────────────────────────\n");
        sb.append("• Tên chiến dịch: ").append(
                campaign.getCampaignName() == null || campaign.getCampaignName().isBlank()
                        ? campaign.getProductName()
                        : campaign.getCampaignName()
        ).append("\n");
        sb.append("• Nền tảng: ").append(adapter.getDisplayName()).append("\n");
        sb.append("• Ngân sách: ").append(CampaignValidationService.formatVnd(estimate.dailyBudget()))
                .append("/ngày (Tổng ").append(CampaignValidationService.formatVnd(estimate.totalBudget())).append(")\n");
        sb.append("• Thời gian: ").append(campaign.getDurationDays()).append(" ngày (từ ")
                .append(campaign.getStartDate()).append(")\n");
        sb.append("• Khu vực: ").append(campaign.getLocation()).append("\n");
        sb.append("• Trạng thái: ").append(campaign.getStatus()).append("\n");

        if (campaign.getExternalCampaignId() != null && !campaign.getExternalCampaignId().isBlank()) {
            sb.append("• Mã tham chiếu: ").append(campaign.getExternalCampaignId()).append("\n");
        }
        if (extraNote != null && !extraNote.isBlank()) {
            sb.append("• Ghi chú: ").append(extraNote).append("\n");
        }

        sb.append("────────────────────────\n");
        sb.append(campaign.isSimulated()
                ? "ℹ️ Lưu ý: Đang ở chế độ Mô phỏng an toàn, chưa trừ tiền thật."
                : "ℹ️ Đã ghi nhận kết nối nền tảng.");
        return sb.toString();
    }

    public TelegramLogEntry sendNotification(CampaignDraft campaign, String eventType, String customText, String extraNote) {
        String text = (customText != null && !customText.isBlank())
                ? customText
                : (campaign != null ? formatCampaignMessage(campaign, eventType, extraNote)
                : "Kiểm tra thông báo từ hệ thống BAHA Ads Assistant.");

        TelegramLogEntry log = new TelegramLogEntry();
        log.setId("tg_" + UUID.randomUUID().toString().substring(0, 8));
        log.setCampaignId(campaign != null ? campaign.getId() : "system");
        log.setCampaignName(campaign != null
                ? (campaign.getCampaignName() == null || campaign.getCampaignName().isBlank()
                ? campaign.getProductName()
                : campaign.getCampaignName())
                : "Hệ thống");
        log.setEventType(eventType);
        log.setMessageText(text);
        log.setCreatedAt(Instant.now().toString());

        if (!isConfigured()) {
            log.setSuccess(false);
            log.setSimulatedFallback(true);
            log.setErrorMessage("Chưa cấu hình TELEGRAM_BOT_TOKEN hoặc TELEGRAM_CHAT_ID trong tệp .env");
            return log;
        }

        String token = appProperties.getTelegram().getBotToken().trim();
        String chatId = appProperties.getTelegram().getChatId().trim();

        try {
            String resp = restClient.post()
                    .uri("https://api.telegram.org/bot" + token + "/sendMessage")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of(
                            "chat_id", chatId,
                            "text", text
                    ))
                    .retrieve()
                    .body(String.class);

            JsonNode root = objectMapper.readTree(resp);
            if (!root.path("ok").asBoolean(false)) {
                log.setSuccess(false);
                log.setSimulatedFallback(false);
                log.setErrorMessage(root.path("description").asText("Telegram API trả về lỗi"));
                return log;
            }

            log.setSuccess(true);
            log.setSimulatedFallback(false);
            log.setTelegramMessageId(root.path("result").path("message_id").asLong());
            return log;
        } catch (Exception ex) {
            log.setSuccess(false);
            log.setSimulatedFallback(false);
            log.setErrorMessage(ex.getMessage());
            return log;
        }
    }
}
