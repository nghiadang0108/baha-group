package com.bahagroup.ads.service;

import com.bahagroup.ads.config.AppProperties;
import com.bahagroup.ads.model.BudgetEstimate;
import com.bahagroup.ads.model.CampaignDraft;
import com.bahagroup.ads.model.ValidationIssue;
import org.springframework.stereotype.Service;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class CampaignValidationService {

    public static final long MIN_DAILY_BUDGET_VND = 30_000L;
    private final AppProperties appProperties;

    public CampaignValidationService(AppProperties appProperties) {
        this.appProperties = appProperties;
    }

    public static String formatVnd(long amount) {
        NumberFormat nf = NumberFormat.getInstance(Locale.forLanguageTag("vi-VN"));
        return nf.format(Math.max(0, amount)) + " đ";
    }

    public BudgetEstimate calculateBudgetEstimate(CampaignDraft draft) {
        int days = Math.max(1, draft.getDurationDays());
        long rawAmount = Math.max(0L, draft.getBudgetAmount());

        long dailyBudget = "total".equalsIgnoreCase(draft.getBudgetType())
                ? Math.round((double) rawAmount / days)
                : rawAmount;
        long totalBudget = "total".equalsIgnoreCase(draft.getBudgetType())
                ? rawAmount
                : rawAmount * days;

        double factor = (double) dailyBudget / 100_000.0;
        long reachMin = Math.max(0L, Math.round(factor * 1200));
        long reachMax = Math.max(0L, Math.round(factor * 2500));

        int[] rates;
        String unitLabel;
        switch (draft.getObjective() == null ? "messages" : draft.getObjective()) {
            case "traffic" -> {
                rates = new int[]{15, 32};
                unitLabel = "lượt ghé xem mỗi ngày";
            }
            case "sales" -> {
                rates = new int[]{2, 6};
                unitLabel = "lượt đặt lịch/mua hàng mỗi ngày";
            }
            default -> {
                rates = new int[]{4, 9};
                unitLabel = "lượt nhắn tin/liên hệ mỗi ngày";
            }
        }

        long resMin = Math.max(0L, Math.round(factor * rates[0]));
        long resMax = Math.max(0L, Math.round(factor * rates[1]));
        boolean requiresApproval = dailyBudget >= appProperties.getBudgetApprovalThresholdVnd();

        return new BudgetEstimate(
                dailyBudget,
                totalBudget,
                reachMin,
                reachMax,
                resMin,
                resMax,
                unitLabel,
                requiresApproval
        );
    }

    public List<ValidationIssue> validate(CampaignDraft draft) {
        List<ValidationIssue> issues = new ArrayList<>();

        if (isBlank(draft.getProductName())) {
            issues.add(new ValidationIssue(
                    1, "productName", "error",
                    "Vui lòng nhập tên sản phẩm hoặc dịch vụ bạn muốn quảng cáo."
            ));
        }

        if (isBlank(draft.getProductDescription()) || draft.getProductDescription().trim().length() < 15) {
            issues.add(new ValidationIssue(
                    1, "productDescription", "warning",
                    "Mô tả ngắn nên có ít nhất 15 ký tự để hệ thống gợi ý nội dung hấp dẫn hơn."
            ));
        }

        if (isBlank(draft.getLocation())) {
            issues.add(new ValidationIssue(
                    3, "location", "error",
                    "Vui lòng nhập khu vực bạn muốn hiển thị quảng cáo (ví dụ: TP.HCM)."
            ));
        }

        if (draft.getAgeMin() < 18 || draft.getAgeMax() > 65 || draft.getAgeMin() > draft.getAgeMax()) {
            issues.add(new ValidationIssue(
                    3, "ageRange", "error",
                    "Độ tuổi khách hàng phải từ 18 đến 65 và tuổi nhỏ nhất không được lớn hơn tuổi lớn nhất."
            ));
        }

        BudgetEstimate estimate = calculateBudgetEstimate(draft);
        if (draft.getBudgetAmount() <= 0) {
            issues.add(new ValidationIssue(
                    4, "budgetAmount", "error",
                    "Ngân sách phải lớn hơn 0 đồng."
            ));
        } else if (estimate.dailyBudget() < MIN_DAILY_BUDGET_VND) {
            issues.add(new ValidationIssue(
                    4, "budgetAmount", "error",
                    "Ngân sách mỗi ngày tối thiểu nên từ " + formatVnd(MIN_DAILY_BUDGET_VND) + " để quảng cáo có thể phân phối."
            ));
        }

        if (estimate.requiresManagerApproval()) {
            issues.add(new ValidationIssue(
                    4, "budgetAmount", "warning",
                    "Ngân sách từ " + formatVnd(appProperties.getBudgetApprovalThresholdVnd())
                            + "/ngày trở lên sẽ chuyển trạng thái \"Chờ phê duyệt\" trước khi gửi nền tảng."
            ));
        }

        if (draft.getDurationDays() < 1 || draft.getDurationDays() > 90) {
            issues.add(new ValidationIssue(
                    4, "durationDays", "error",
                    "Số ngày chạy dự kiến nên từ 1 đến 90 ngày."
            ));
        }

        if (isBlank(draft.getStartDate())) {
            issues.add(new ValidationIssue(
                    4, "startDate", "error",
                    "Vui lòng chọn ngày bắt đầu dự kiến."
            ));
        }

        if (isBlank(draft.getAdHeadline())) {
            issues.add(new ValidationIssue(
                    5, "adHeadline", "error",
                    "Vui lòng nhập tiêu đề cho mẫu quảng cáo."
            ));
        }

        if (isBlank(draft.getAdPrimaryText())) {
            issues.add(new ValidationIssue(
                    5, "adPrimaryText", "error",
                    "Vui lòng nhập nội dung chính cho mẫu quảng cáo."
            ));
        }

        return issues;
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
