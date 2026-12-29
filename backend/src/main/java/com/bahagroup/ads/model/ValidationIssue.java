package com.bahagroup.ads.model;

public record ValidationIssue(
        int step,
        String field,
        String severity, // "error" | "warning"
        String message
) {}
