package com.bahagroup.ads.model;

public record BudgetEstimate(
        long dailyBudget,
        long totalBudget,
        long estimatedDailyReachMin,
        long estimatedDailyReachMax,
        long estimatedDailyResultsMin,
        long estimatedDailyResultsMax,
        String resultUnitLabel,
        boolean requiresManagerApproval
) {}
