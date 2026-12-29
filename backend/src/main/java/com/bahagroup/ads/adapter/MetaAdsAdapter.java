package com.bahagroup.ads.adapter;

import com.bahagroup.ads.config.AppProperties;
import com.bahagroup.ads.model.BudgetEstimate;
import com.bahagroup.ads.model.CampaignDraft;
import com.bahagroup.ads.model.PlatformSubmissionResult;
import com.bahagroup.ads.service.CampaignValidationService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class MetaAdsAdapter implements AdPlatformAdapter {

    private static final String GRAPH_BASE = "https://graph.facebook.com/v21.0";

    private final AppProperties appProperties;
    private final CampaignValidationService validationService;
    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    public MetaAdsAdapter(
            AppProperties appProperties,
            CampaignValidationService validationService,
            RestClient.Builder restClientBuilder,
            ObjectMapper objectMapper
    ) {
        this.appProperties = appProperties;
        this.validationService = validationService;
        this.restClient = restClientBuilder.build();
        this.objectMapper = objectMapper;
    }

    @Override public String getId() { return "meta"; }
    @Override public String getDisplayName() { return "Facebook / Instagram Ads (Meta Ads)"; }
    @Override public String getShortDesc() { return "Hiển thị quảng cáo trên Bảng tin Facebook, Messenger và Instagram."; }
    @Override public String getAuthMethod() { return "OAuth 2.0 / Meta System User Access Token (Marketing API v21.0)"; }
    @Override public boolean isImplemented() { return true; }

    @Override
    public boolean hasLiveCredentials() {
        String token = appProperties.getMeta().getAccessToken();
        String accountId = appProperties.getMeta().getAdAccountId();
        return token != null && !token.trim().isEmpty()
                && accountId != null && !accountId.trim().isEmpty();
    }

    @Override
    public Map<String, Object> buildPayload(CampaignDraft draft) {
        BudgetEstimate estimate = validationService.calculateBudgetEstimate(draft);
        List<Integer> genders = switch (draft.getGender() == null ? "all" : draft.getGender()) {
            case "female" -> List.of(2);
            case "male" -> List.of(1);
            default -> List.of(1, 2);
        };

        String metaObjective = switch (draft.getObjective() == null ? "messages" : draft.getObjective()) {
            case "traffic" -> "OUTCOME_TRAFFIC";
            case "sales" -> "OUTCOME_SALES";
            default -> "OUTCOME_ENGAGEMENT";
        };

        String optGoal = switch (draft.getObjective() == null ? "messages" : draft.getObjective()) {
            case "traffic" -> "LINK_CLICKS";
            case "sales" -> "OFFSITE_CONVERSIONS";
            default -> "CONVERSATIONS";
        };

        String ctaType = switch (draft.getCallToAction() == null ? "" : draft.getCallToAction()) {
            case "Đặt lịch ngay" -> "BOOK_NOW";
            case "Tìm hiểu thêm" -> "LEARN_MORE";
            default -> "SEND_MESSAGE";
        };

        String startDateStr = (draft.getStartDate() == null || draft.getStartDate().isBlank())
                ? LocalDate.now().toString()
                : draft.getStartDate();
        LocalDate endLocal = LocalDate.parse(startDateStr).plusDays(Math.max(1, draft.getDurationDays()));

        String accountPlaceholder = appProperties.getMeta().getAdAccountId().isBlank()
                ? "<AD_ACCOUNT_ID>"
                : appProperties.getMeta().getAdAccountId().trim();
        String pagePlaceholder = appProperties.getMeta().getPageId().isBlank()
                ? "<FANPAGE_ID>"
                : appProperties.getMeta().getPageId().trim();

        String name = (draft.getCampaignName() == null || draft.getCampaignName().isBlank())
                ? draft.getProductName()
                : draft.getCampaignName();

        Map<String, Object> campaign = new LinkedHashMap<>();
        campaign.put("name", name);
        campaign.put("objective", metaObjective);
        campaign.put("status", "PAUSED");
        campaign.put("special_ad_categories", List.of("NONE"));
        campaign.put("is_adset_budget_sharing_enabled", false);

        Map<String, Object> adSet = new LinkedHashMap<>();
        adSet.put("name", name + " - Nhóm đối tượng");
        adSet.put("daily_budget", estimate.dailyBudget());
        adSet.put("billing_event", "IMPRESSIONS");
        adSet.put("optimization_goal", optGoal);
        adSet.put("bid_strategy", "LOWEST_COST_WITHOUT_CAP");
        adSet.put("start_time", startDateStr + "T00:00:00+0700");
        adSet.put("end_time", endLocal + "T23:59:59+0700");
        adSet.put("status", "PAUSED");
        adSet.put("targeting", Map.of(
                "geo_locations", Map.of(
                        "custom_locations_note", draft.getLocation(),
                        "countries", List.of("VN")
                ),
                "age_min", draft.getAgeMin(),
                "age_max", draft.getAgeMax(),
                "genders", genders,
                "flexible_spec_keywords", draft.getAudienceInterests()
        ));

        Map<String, Object> adCreative = new LinkedHashMap<>();
        adCreative.put("name", name + " - Nội dung");
        adCreative.put("object_story_spec", Map.of(
                "page_id", pagePlaceholder,
                "link_data", Map.of(
                        "message", draft.getAdPrimaryText(),
                        "name", draft.getAdHeadline(),
                        "link", "https://facebook.com/" + pagePlaceholder,
                        "call_to_action", Map.of("type", ctaType)
                )
        ));

        Map<String, Object> root = new LinkedHashMap<>();
        root.put("apiVersion", "v21.0");
        root.put("endpoint", "/act_" + accountPlaceholder.replaceFirst("^act_", "") + "/campaigns");
        root.put("campaign", campaign);
        root.put("adSet", adSet);
        root.put("adCreative", adCreative);
        return root;
    }

    @Override
    @SuppressWarnings("unchecked")
    public PlatformSubmissionResult submitCampaign(CampaignDraft draft) {
        Map<String, Object> payload = buildPayload(draft);

        if (!hasLiveCredentials()) {
            return new PlatformSubmissionResult(
                    true,
                    true,
                    "Mô phỏng",
                    "SIM_META_" + System.currentTimeMillis(),
                    null,
                    null,
                    payload,
                    "Đã tạo và kiểm tra cấu trúc chiến dịch Meta Ads ở chế độ Mô phỏng (chưa gắn tài khoản quảng cáo thật nên không phát sinh chi phí).",
                    null
            );
        }

        String token = appProperties.getMeta().getAccessToken().trim();
        String adAccountId = appProperties.getMeta().getAdAccountId().trim().replaceFirst("^act_", "");

        try {
            // 1. Tạo Campaign (PAUSED)
            Map<String, Object> campaignBody = (Map<String, Object>) payload.get("campaign");
            String campId = postGraphAndGetId(
                    GRAPH_BASE + "/act_" + adAccountId + "/campaigns",
                    token,
                    campaignBody
            );

            // 2. Tạo AdSet gắn vào campaign_id
            Map<String, Object> adSetBody = new LinkedHashMap<>((Map<String, Object>) payload.get("adSet"));
            adSetBody.put("campaign_id", campId);
            String pageId = appProperties.getMeta().getPageId().trim();
            if ("messages".equalsIgnoreCase(draft.getObjective()) && !pageId.isEmpty()) {
                adSetBody.put("destination_type", "MESSENGER");
                adSetBody.put("promoted_object", Map.of("page_id", pageId));
            }
            // Lọc các field chuẩn Meta khi gửi thật
            Map<String, Object> targeting = new LinkedHashMap<>((Map<String, Object>) adSetBody.get("targeting"));
            targeting.put("geo_locations", Map.of("countries", List.of("VN")));
            targeting.remove("flexible_spec_keywords");
            adSetBody.put("targeting", targeting);

            String adSetId = postGraphAndGetId(
                    GRAPH_BASE + "/act_" + adAccountId + "/adsets",
                    token,
                    adSetBody
            );

            // 3. Tạo AdCreative & Ad (nếu đã cấu hình META_PAGE_ID)
            String adId = null;
            if (!pageId.isEmpty()) {
                Map<String, Object> creativeBody = (Map<String, Object>) payload.get("adCreative");
                String creativeId = postGraphAndGetId(
                        GRAPH_BASE + "/act_" + adAccountId + "/adcreatives",
                        token,
                        creativeBody
                );
                Map<String, Object> adBody = Map.of(
                        "name", draft.getCampaignName() + " - Quảng cáo",
                        "adset_id", adSetId,
                        "creative", Map.of("creative_id", creativeId),
                        "status", "PAUSED"
                );
                adId = postGraphAndGetId(
                        GRAPH_BASE + "/act_" + adAccountId + "/ads",
                        token,
                        adBody
                );
            }

            return new PlatformSubmissionResult(
                    true,
                    false,
                    "Đã gửi nền tảng",
                    campId,
                    adSetId,
                    adId,
                    payload,
                    "Đã tạo hoàn chỉnh chiến dịch trên Meta Ads (Campaign: " + campId + ", trạng thái PAUSED an toàn). Bạn có thể bấm Kích hoạt chạy thật khi sẵn sàng.",
                    null
            );
        } catch (Exception ex) {
            return new PlatformSubmissionResult(
                    false,
                    false,
                    "Bản nháp",
                    null,
                    null,
                    null,
                    payload,
                    "Lỗi kết nối tới Meta Ads API.",
                    ex.getMessage()
            );
        }
    }

    @Override
    public PlatformSubmissionResult toggleCampaignStatus(CampaignDraft draft, boolean activate) {
        if (draft.isSimulated() || !hasLiveCredentials() || draft.getExternalCampaignId() == null) {
            return new PlatformSubmissionResult(
                    false,
                    true,
                    draft.getStatus(),
                    draft.getExternalCampaignId(),
                    draft.getExternalAdSetId(),
                    draft.getExternalAdId(),
                    draft.getPlatformPayloadPreview(),
                    "Chiến dịch đang ở chế độ Mô phỏng, cần gắn META_ACCESS_TOKEN & META_AD_ACCOUNT_ID để kích hoạt chạy thật.",
                    "Chưa có kết nối tài khoản quảng cáo Meta thật."
            );
        }

        String token = appProperties.getMeta().getAccessToken().trim();
        String targetStatus = activate ? "ACTIVE" : "PAUSED";
        try {
            MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
            form.add("status", targetStatus);
            restClient.post()
                    .uri(GRAPH_BASE + "/" + draft.getExternalCampaignId())
                    .header("Authorization", "Bearer " + token)
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(form)
                    .retrieve()
                    .body(String.class);

            String appStatus = activate ? "Đang chạy thực tế" : "Đã gửi nền tảng";
            String msg = activate
                    ? "Đã kích hoạt chiến dịch CHẠY THỰC TẾ trên Meta Ads!"
                    : "Đã tạm dừng (PAUSED) chiến dịch trên Meta Ads.";

            return new PlatformSubmissionResult(
                    true,
                    false,
                    appStatus,
                    draft.getExternalCampaignId(),
                    draft.getExternalAdSetId(),
                    draft.getExternalAdId(),
                    draft.getPlatformPayloadPreview(),
                    msg,
                    null
            );
        } catch (Exception ex) {
            return new PlatformSubmissionResult(
                    false,
                    false,
                    draft.getStatus(),
                    draft.getExternalCampaignId(),
                    draft.getExternalAdSetId(),
                    draft.getExternalAdId(),
                    draft.getPlatformPayloadPreview(),
                    "Không thể cập nhật trạng thái trên Meta Ads.",
                    ex.getMessage()
            );
        }
    }

    @Override
    public InsightsSnapshot fetchInsights(CampaignDraft draft) {
        if (draft.isSimulated() || !hasLiveCredentials() || draft.getExternalCampaignId() == null) {
            return new InsightsSnapshot(
                    false, 0, 0, 0, 0,
                    "Chiến dịch đang ở chế độ Mô phỏng, chưa có số liệu thực tế từ Meta."
            );
        }

        String token = appProperties.getMeta().getAccessToken().trim();
        try {
            String resp = restClient.get()
                    .uri(GRAPH_BASE + "/" + draft.getExternalCampaignId()
                            + "/insights?fields=reach,impressions,spend,actions&date_preset=maximum")
                    .header("Authorization", "Bearer " + token)
                    .retrieve()
                    .body(String.class);

            JsonNode root = objectMapper.readTree(resp);
            JsonNode first = root.path("data").path(0);
            if (first.isMissingNode()) {
                return new InsightsSnapshot(true, 0, 0, 0, 0, null);
            }

            long reach = first.path("reach").asLong(0);
            long impressions = first.path("impressions").asLong(0);
            long spend = Math.round(first.path("spend").asDouble(0));
            long results = 0;
            if (first.has("actions") && first.get("actions").isArray()) {
                for (JsonNode act : first.get("actions")) {
                    String type = act.path("action_type").asText("");
                    if (type.contains("messaging") || type.contains("link_click") || type.contains("lead")) {
                        results += act.path("value").asLong(0);
                    }
                }
            }
            return new InsightsSnapshot(true, reach, impressions, spend, results, null);
        } catch (Exception ex) {
            return new InsightsSnapshot(false, 0, 0, 0, 0, ex.getMessage());
        }
    }

    private String postGraphAndGetId(String url, String token, Map<String, Object> body) throws Exception {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        for (Map.Entry<String, Object> entry : body.entrySet()) {
            Object val = entry.getValue();
            if (val == null) continue;
            if (val instanceof Map<?, ?> || val instanceof List<?>) {
                form.add(entry.getKey(), objectMapper.writeValueAsString(val));
            } else {
                form.add(entry.getKey(), String.valueOf(val));
            }
        }
        String resp = restClient.post()
                .uri(url)
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form)
                .retrieve()
                .body(String.class);
        JsonNode node = objectMapper.readTree(resp);
        String id = node.path("id").asText("");
        if (id.isEmpty()) {
            throw new RuntimeException("Meta API không trả về ID: " + resp);
        }
        return id;
    }
}
