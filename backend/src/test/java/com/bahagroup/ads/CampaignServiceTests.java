package com.bahagroup.ads;

import com.bahagroup.ads.adapter.MetaAdsAdapter;
import com.bahagroup.ads.adapter.PlatformAdapterRegistry;
import com.bahagroup.ads.config.AppProperties;
import com.bahagroup.ads.model.BudgetEstimate;
import com.bahagroup.ads.model.CampaignDraft;
import com.bahagroup.ads.model.PlatformSubmissionResult;
import com.bahagroup.ads.model.ValidationIssue;
import com.bahagroup.ads.service.CampaignValidationService;
import com.bahagroup.ads.service.TelegramService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class CampaignServiceTests {

    private AppProperties defaultProps() {
        AppProperties props = new AppProperties();
        props.setBudgetApprovalThresholdVnd(2_000_000L);
        return props;
    }

    private CampaignDraft beautyDemoDraft() {
        CampaignDraft d = new CampaignDraft();
        d.setId("cmp_test_1");
        d.setPlatform("meta");
        d.setCampaignName("Chăm sóc sắc đẹp TP.HCM");
        d.setProductName("Chăm sóc sắc đẹp");
        d.setProductDescription("Liệu trình chăm sóc da chuyên sâu tại TP.HCM");
        d.setObjective("messages");
        d.setLocation("TP.HCM");
        d.setAgeMin(24);
        d.setAgeMax(48);
        d.setGender("female");
        d.setBudgetType("daily");
        d.setBudgetAmount(200_000L);
        d.setDurationDays(7);
        d.setStartDate("2026-12-30");
        d.setAdHeadline("Ưu đãi Chăm sóc sắc đẹp TP.HCM");
        d.setAdPrimaryText("Nhắn tin ngay để được tư vấn 1-1.");
        d.setCallToAction("Nhắn tin tư vấn ngay");
        d.setStatus("Mô phỏng");
        return d;
    }

    @Test
    void shouldCalculateDailyAndTotalBudgetCorrectly() {
        CampaignValidationService service = new CampaignValidationService(defaultProps());
        CampaignDraft draft = beautyDemoDraft();

        BudgetEstimate estimate = service.calculateBudgetEstimate(draft);
        assertEquals(200_000L, estimate.dailyBudget());
        assertEquals(1_400_000L, estimate.totalBudget());
        assertFalse(estimate.requiresManagerApproval());

        draft.setBudgetType("total");
        draft.setBudgetAmount(14_000_000L);
        draft.setDurationDays(7);
        BudgetEstimate highEst = service.calculateBudgetEstimate(draft);
        assertEquals(2_000_000L, highEst.dailyBudget());
        assertTrue(highEst.requiresManagerApproval());
    }

    @Test
    void shouldReportValidationErrorsForMissingFieldsAndLowBudget() {
        CampaignValidationService service = new CampaignValidationService(defaultProps());
        CampaignDraft invalid = new CampaignDraft();
        invalid.setProductName("");
        invalid.setLocation("");
        invalid.setBudgetAmount(10_000L);
        invalid.setDurationDays(7);

        List<ValidationIssue> issues = service.validate(invalid);
        assertTrue(issues.stream().anyMatch(i -> "error".equals(i.severity()) && "productName".equals(i.field())));
        assertTrue(issues.stream().anyMatch(i -> "error".equals(i.severity()) && "location".equals(i.field())));
        assertTrue(issues.stream().anyMatch(i -> "error".equals(i.severity()) && "budgetAmount".equals(i.field())));
    }

    @Test
    @SuppressWarnings("unchecked")
    void metaAdapterShouldBuildPausedPayloadAndSimulateWhenNoCredentials() {
        AppProperties props = defaultProps();
        CampaignValidationService validationService = new CampaignValidationService(props);
        MetaAdsAdapter adapter = new MetaAdsAdapter(
                props,
                validationService,
                RestClient.builder(),
                new ObjectMapper()
        );

        CampaignDraft draft = beautyDemoDraft();
        PlatformSubmissionResult res = adapter.submitCampaign(draft);

        assertTrue(res.success());
        assertTrue(res.isSimulated());
        assertEquals("Mô phỏng", res.status());

        Map<String, Object> campaignNode = (Map<String, Object>) res.payloadPreview().get("campaign");
        assertEquals("PAUSED", campaignNode.get("status"));
        assertEquals("OUTCOME_ENGAGEMENT", campaignNode.get("objective"));
        assertEquals(false, campaignNode.get("is_adset_budget_sharing_enabled"));
    }

    @Test
    void telegramMessageShouldContainAllRequiredFields() {
        AppProperties props = defaultProps();
        CampaignValidationService validationService = new CampaignValidationService(props);
        MetaAdsAdapter meta = new MetaAdsAdapter(props, validationService, RestClient.builder(), new ObjectMapper());
        PlatformAdapterRegistry registry = new PlatformAdapterRegistry(meta);
        TelegramService tgService = new TelegramService(props, registry, validationService, RestClient.builder(), new ObjectMapper());

        CampaignDraft draft = beautyDemoDraft();
        String msg = tgService.formatCampaignMessage(draft, "CREATED", null);

        assertTrue(msg.contains("Chăm sóc sắc đẹp TP.HCM"));
        assertTrue(msg.contains("Meta Ads"));
        assertTrue(msg.contains("200.000 đ/ngày"));
        assertTrue(msg.contains("7 ngày"));
        assertTrue(msg.contains("Mô phỏng"));
    }
}
