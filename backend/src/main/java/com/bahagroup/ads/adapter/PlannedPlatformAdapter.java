package com.bahagroup.ads.adapter;

import com.bahagroup.ads.model.CampaignDraft;
import com.bahagroup.ads.model.PlatformSubmissionResult;

import java.util.LinkedHashMap;
import java.util.Map;

public class PlannedPlatformAdapter implements AdPlatformAdapter {

    private final String id;
    private final String displayName;
    private final String shortDesc;
    private final String authMethod;

    public PlannedPlatformAdapter(String id, String displayName, String shortDesc, String authMethod) {
        this.id = id;
        this.displayName = displayName;
        this.shortDesc = shortDesc;
        this.authMethod = authMethod;
    }

    @Override public String getId() { return id; }
    @Override public String getDisplayName() { return displayName; }
    @Override public String getShortDesc() { return shortDesc; }
    @Override public String getAuthMethod() { return authMethod; }
    @Override public boolean isImplemented() { return false; }
    @Override public boolean hasLiveCredentials() { return false; }

    @Override
    public Map<String, Object> buildPayload(CampaignDraft draft) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("platform", id);
        map.put("note", "Adapter mở rộng theo cùng interface AdPlatformAdapter (không cần viết lại hệ thống).");
        map.put("campaignName", draft.getCampaignName());
        map.put("budgetAmount", draft.getBudgetAmount());
        map.put("durationDays", draft.getDurationDays());
        return map;
    }

    @Override
    public PlatformSubmissionResult submitCampaign(CampaignDraft draft) {
        return new PlatformSubmissionResult(
                true,
                true,
                "Mô phỏng",
                "SIM_" + id.toUpperCase() + "_" + System.currentTimeMillis(),
                null,
                null,
                buildPayload(draft),
                displayName + " đang chạy qua Adapter mở rộng mô phỏng.",
                null
        );
    }

    @Override
    public PlatformSubmissionResult toggleCampaignStatus(CampaignDraft draft, boolean activate) {
        return new PlatformSubmissionResult(
                false,
                true,
                draft.getStatus(),
                draft.getExternalCampaignId(),
                draft.getExternalAdSetId(),
                draft.getExternalAdId(),
                draft.getPlatformPayloadPreview(),
                "Nền tảng chưa gắn API thật.",
                "Chưa có kết nối API thật cho " + displayName
        );
    }

    @Override
    public InsightsSnapshot fetchInsights(CampaignDraft draft) {
        return new InsightsSnapshot(false, 0, 0, 0, 0, "Chưa có kết nối API thật cho " + displayName);
    }
}
