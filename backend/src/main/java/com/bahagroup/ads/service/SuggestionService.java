package com.bahagroup.ads.service;

import com.bahagroup.ads.config.AppProperties;
import com.bahagroup.ads.model.SuggestionResult;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class SuggestionService {

    private final AppProperties appProperties;
    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    public SuggestionService(
            AppProperties appProperties,
            RestClient.Builder restClientBuilder,
            ObjectMapper objectMapper
    ) {
        this.appProperties = appProperties;
        this.restClient = restClientBuilder.build();
        this.objectMapper = objectMapper;
    }

    public SuggestionResult generate(
            String productName,
            String productDescription,
            String location,
            String objective
    ) {
        SuggestionResult fallback = buildRuleBased(productName, productDescription, location, objective);
        String geminiKey = appProperties.getGemini().getApiKey();
        if (geminiKey == null || geminiKey.trim().isEmpty()) {
            return fallback;
        }

        try {
            String prompt = """
                    Bạn là trợ lý quảng cáo tiếng Việt cho chủ cửa hàng 45 tuổi chưa biết chạy quảng cáo.
                    Không dùng thuật ngữ khó như CPC, CPM, CTR.
                    Trả về JSON hợp lệ (không markdown) với các trường:
                    campaignName, audienceInterests (mảng 3-4 chuỗi), recommendedAgeMin (số), recommendedAgeMax (số),
                    recommendedGender ("all"|"female"|"male"), recommendedDailyBudget (số VNĐ),
                    adHeadline, adPrimaryText, callToAction, explanationForOwner.
                    Thông tin:
                    - Sản phẩm/dịch vụ: %s
                    - Mô tả: %s
                    - Khu vực: %s
                    - Mục tiêu: %s
                    """.formatted(productName, productDescription, location, objective);

            Map<String, Object> body = Map.of(
                    "contents", List.of(Map.of("parts", List.of(Map.of("text", prompt)))),
                    "generationConfig", Map.of("responseMimeType", "application/json")
            );

            String responseJson = restClient.post()
                    .uri("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent?key=" + geminiKey.trim())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(String.class);

            JsonNode root = objectMapper.readTree(responseJson);
            String rawText = root.path("candidates").path(0).path("content").path("parts").path(0).path("text").asText("");
            if (rawText.isEmpty()) {
                return fallback;
            }
            JsonNode parsed = objectMapper.readTree(rawText);
            List<String> interests = new ArrayList<>();
            if (parsed.has("audienceInterests") && parsed.get("audienceInterests").isArray()) {
                for (JsonNode n : parsed.get("audienceInterests")) {
                    interests.add(n.asText());
                }
            }
            if (interests.isEmpty()) {
                interests = fallback.audienceInterests();
            }

            return new SuggestionResult(
                    "gemini-ai",
                    parsed.path("campaignName").asText(fallback.campaignName()),
                    interests,
                    parsed.path("recommendedAgeMin").asInt(fallback.recommendedAgeMin()),
                    parsed.path("recommendedAgeMax").asInt(fallback.recommendedAgeMax()),
                    parsed.path("recommendedGender").asText(fallback.recommendedGender()),
                    parsed.path("recommendedDailyBudget").asLong(fallback.recommendedDailyBudget()),
                    parsed.path("adHeadline").asText(fallback.adHeadline()),
                    parsed.path("adPrimaryText").asText(fallback.adPrimaryText()),
                    parsed.path("callToAction").asText(fallback.callToAction()),
                    parsed.path("explanationForOwner").asText(fallback.explanationForOwner())
            );
        } catch (Exception ignored) {
            return fallback;
        }
    }

    private SuggestionResult buildRuleBased(
            String productName,
            String productDescription,
            String location,
            String objective
    ) {
        String loc = (location == null || location.trim().isEmpty()) ? "TP.HCM" : location.trim();
        String product = (productName == null || productName.trim().isEmpty()) ? "Dịch vụ của cửa hàng" : productName.trim();
        String desc = productDescription == null ? "" : productDescription.trim();
        String combined = (product + " " + desc).toLowerCase();

        String cta = switch (objective == null ? "messages" : objective) {
            case "sales" -> "Đặt lịch ngay";
            case "traffic" -> "Tìm hiểu thêm";
            default -> "Nhắn tin tư vấn ngay";
        };

        if (combined.matches(".*(sắc đẹp|spa|làm đẹp|da|thẩm mỹ|nail|tóc|salon|chăm sóc).*")) {
            return new SuggestionResult(
                    "rule-based",
                    "Thu hút khách " + product + " tại " + loc,
                    List.of("Chăm sóc da & làm đẹp", "Spa & Thư giãn", "Mỹ phẩm chính hãng", "Quan tâm sức khỏe & ngoại hình"),
                    24,
                    48,
                    "female",
                    200_000L,
                    "Ưu đãi " + product + " tại " + loc + " – Đặt lịch tư vấn 1-1",
                    "Bạn đang tìm dịch vụ " + product.toLowerCase() + " uy tín, nhẹ nhàng và rõ ràng chi phí ngay tại " + loc + "?\n\n"
                            + (desc.isEmpty() ? "Đội ngũ chuyên viên tận tâm, liệu trình phù hợp từng tình trạng da." : desc) + "\n\n"
                            + "Nhấn \"" + cta + "\" để được chuyên viên kiểm tra và giữ suất ưu đãi hôm nay!",
                    cta,
                    "Hệ thống chọn nhóm khách nữ 24–48 tuổi sinh sống tại " + loc + ", quan tâm làm đẹp và chăm sóc da. Ngân sách gợi ý 200.000 đ/ngày phù hợp để có khách nhắn tin hỏi tư vấn đều đặn."
            );
        }

        if (combined.matches(".*(ăn|uống|trà|cà phê|coffee|nhà hàng|quán|bánh|món).*")) {
            return new SuggestionResult(
                    "rule-based",
                    "Quảng bá " + product + " khu vực " + loc,
                    List.of("Ẩm thực & Ăn uống", "Quán ngon gần đây", "Đặt đồ ăn giao tận nơi"),
                    20,
                    45,
                    "all",
                    150_000L,
                    product + " ngon chuẩn vị tại " + loc + " – Ghé ngay hôm nay",
                    "Thưởng thức " + product + " tươi mới mỗi ngày ngay tại " + loc + "!\n\n"
                            + (desc.isEmpty() ? "Nguyên liệu chọn lọc, phục vụ nhanh chóng, giá hợp lý." : desc) + "\n\n"
                            + "Bấm nút bên dưới để xem thực đơn hoặc nhắn tin đặt bàn nhanh.",
                    cta,
                    "Hệ thống gợi ý nhóm khách hàng 20–45 tuổi đang sinh sống và làm việc quanh " + loc + " để tối ưu lượt ghé quán."
            );
        }

        if (combined.matches(".*(quần|áo|váy|giày|túi|thời trang|shop).*")) {
            return new SuggestionResult(
                    "rule-based",
                    "Giới thiệu " + product + " tại " + loc,
                    List.of("Mua sắm trực tuyến", "Thời trang & Phong cách", "Khuyến mãi cửa hàng"),
                    22,
                    45,
                    "all",
                    200_000L,
                    product + " mẫu mới tại " + loc + " – Xem mẫu & nhận tư vấn size",
                    "Cập nhật bộ sưu tập " + product + " mới nhất dành cho khách hàng tại " + loc + ".\n\n"
                            + (desc.isEmpty() ? "Chất liệu thoáng mát, form dáng đẹp, hỗ trợ đổi size dễ dàng." : desc) + "\n\n"
                            + "Nhắn tin ngay để cửa hàng gửi ảnh thật và tư vấn size phù hợp nhất cho bạn!",
                    cta,
                    "Hệ thống chọn người hay mua sắm trực tuyến ở " + loc + ", độ tuổi 22–45, kèm lời mời nhắn tin xem ảnh thật để dễ chốt đơn."
            );
        }

        return new SuggestionResult(
                "rule-based",
                "Quảng cáo " + product + " tại " + loc,
                List.of("Mua sắm & Dịch vụ địa phương", "Tìm kiếm cửa hàng uy tín", "Ưu đãi khách hàng mới"),
                24,
                50,
                "all",
                200_000L,
                product + " uy tín tại " + loc + " – Tư vấn tận tâm",
                "Giới thiệu " + product + " dành cho khách hàng tại khu vực " + loc + ".\n\n"
                        + (desc.isEmpty() ? "Chất lượng đảm bảo, tư vấn rõ ràng trước khi sử dụng dịch vụ." : desc) + "\n\n"
                        + "Nhấn nút bên dưới để liên hệ trực tiếp với cửa hàng và nhận hỗ trợ nhanh nhất!",
                cta,
                "Hệ thống đề xuất nhóm khách hàng trưởng thành (24–50 tuổi) tại " + loc + " với thông điệp rõ ràng, dễ hiểu."
        );
    }
}
