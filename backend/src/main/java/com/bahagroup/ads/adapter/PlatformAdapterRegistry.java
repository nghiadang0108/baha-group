package com.bahagroup.ads.adapter;

import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class PlatformAdapterRegistry {

    private final Map<String, AdPlatformAdapter> registry = new LinkedHashMap<>();

    public PlatformAdapterRegistry(MetaAdsAdapter metaAdsAdapter) {
        registry.put(metaAdsAdapter.getId(), metaAdsAdapter);
        registry.put("zalo", new PlannedPlatformAdapter(
                "zalo",
                "Zalo Ads",
                "Quảng cáo trên Zalo OA & hệ sinh thái Zalo (Kiến trúc mở rộng).",
                "Zalo OAuth 2.0 & Zalo Ads API"
        ));
        registry.put("tiktok", new PlannedPlatformAdapter(
                "tiktok",
                "TikTok Ads",
                "Quảng cáo video ngắn trên TikTok (Kiến trúc mở rộng).",
                "TikTok Marketing API OAuth 2.0"
        ));
        registry.put("google", new PlannedPlatformAdapter(
                "google",
                "Google Ads",
                "Quảng cáo Tìm kiếm & YouTube (Kiến trúc mở rộng).",
                "Google Ads API OAuth 2.0 + Developer Token"
        ));
    }

    public AdPlatformAdapter getAdapter(String platformId) {
        if (platformId == null) {
            return registry.get("meta");
        }
        return registry.getOrDefault(platformId.toLowerCase(), registry.get("meta"));
    }

    public List<Map<String, Object>> listSummaries() {
        return registry.values().stream()
                .map(a -> Map.<String, Object>of(
                        "id", a.getId(),
                        "displayName", a.getDisplayName(),
                        "shortDesc", a.getShortDesc(),
                        "authMethod", a.getAuthMethod(),
                        "isImplemented", a.isImplemented(),
                        "hasLiveCredentials", a.hasLiveCredentials()
                ))
                .toList();
    }
}
