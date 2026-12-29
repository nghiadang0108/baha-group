package com.bahagroup.ads.model;

import java.util.List;

public record SuggestionResult(
        String source,
        String campaignName,
        List<String> audienceInterests,
        int recommendedAgeMin,
        int recommendedAgeMax,
        String recommendedGender,
        long recommendedDailyBudget,
        String adHeadline,
        String adPrimaryText,
        String callToAction,
        String explanationForOwner
) {}
