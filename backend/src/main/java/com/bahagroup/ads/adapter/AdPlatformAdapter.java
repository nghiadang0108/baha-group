package com.bahagroup.ads.adapter;

import com.bahagroup.ads.model.CampaignDraft;
import com.bahagroup.ads.model.PlatformSubmissionResult;

import java.util.Map;

public interface AdPlatformAdapter {
    record InsightsSnapshot(
            boolean success,
            long reach,
            long impressions,
            long spendVnd,
            long results,
            String error
    ) {}

    String getId();
    String getDisplayName();
    String getShortDesc();
    String getAuthMethod();
    boolean isImplemented();
    boolean hasLiveCredentials();
    Map<String, Object> buildPayload(CampaignDraft draft);
    PlatformSubmissionResult submitCampaign(CampaignDraft draft);
    PlatformSubmissionResult toggleCampaignStatus(CampaignDraft draft, boolean activate);
    InsightsSnapshot fetchInsights(CampaignDraft draft);
}
