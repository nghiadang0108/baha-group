package com.bahagroup.ads.model;

import java.util.Map;

public record PlatformSubmissionResult(
        boolean success,
        boolean isSimulated,
        String status,
        String externalCampaignId,
        String externalAdSetId,
        String externalAdId,
        Map<String, Object> payloadPreview,
        String message,
        String error
) {}
