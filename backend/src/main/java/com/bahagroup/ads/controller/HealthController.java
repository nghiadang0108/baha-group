package com.bahagroup.ads.controller;

import com.bahagroup.ads.adapter.PlatformAdapterRegistry;
import com.bahagroup.ads.config.AppProperties;
import com.bahagroup.ads.service.TelegramService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/health")
public class HealthController {

    private final AppProperties appProperties;
    private final TelegramService telegramService;
    private final PlatformAdapterRegistry adapterRegistry;

    public HealthController(
            AppProperties appProperties,
            TelegramService telegramService,
            PlatformAdapterRegistry adapterRegistry
    ) {
        this.appProperties = appProperties;
        this.telegramService = telegramService;
        this.adapterRegistry = adapterRegistry;
    }

    @GetMapping
    public Map<String, Object> health() {
        String geminiKey = appProperties.getGemini().getApiKey();
        return Map.of(
                "ok", true,
                "backend", "Spring Boot 3.4 (Java 21)",
                "telegramConfigured", telegramService.isConfigured(),
                "geminiConfigured", geminiKey != null && !geminiKey.trim().isEmpty(),
                "approvalThresholdVnd", appProperties.getBudgetApprovalThresholdVnd(),
                "platforms", adapterRegistry.listSummaries()
        );
    }
}
