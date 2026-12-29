package com.bahagroup.ads.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public class AppProperties {

    private String dataFile = "data/campaigns.json";
    private String corsAllowedOrigins = "http://localhost:5173,http://127.0.0.1:5173,http://localhost:3000";
    private long budgetApprovalThresholdVnd = 2_000_000L;
    private String jwtSecret = "baha-ads-production-secret-key-please-change-in-env-32bytes";
    private Telegram telegram = new Telegram();
    private Meta meta = new Meta();
    private Gemini gemini = new Gemini();

    public static class Telegram {
        private String botToken = "";
        private String chatId = "";

        public String getBotToken() { return botToken; }
        public void setBotToken(String botToken) { this.botToken = botToken; }
        public String getChatId() { return chatId; }
        public void setChatId(String chatId) { this.chatId = chatId; }
    }

    public static class Meta {
        private String accessToken = "";
        private String adAccountId = "";
        private String pageId = "";

        public String getAccessToken() { return accessToken; }
        public void setAccessToken(String accessToken) { this.accessToken = accessToken; }
        public String getAdAccountId() { return adAccountId; }
        public void setAdAccountId(String adAccountId) { this.adAccountId = adAccountId; }
        public String getPageId() { return pageId; }
        public void setPageId(String pageId) { this.pageId = pageId; }
    }

    public static class Gemini {
        private String apiKey = "";

        public String getApiKey() { return apiKey; }
        public void setApiKey(String apiKey) { this.apiKey = apiKey; }
    }

    public String getDataFile() { return dataFile; }
    public void setDataFile(String dataFile) { this.dataFile = dataFile; }
    public String getCorsAllowedOrigins() { return corsAllowedOrigins; }
    public void setCorsAllowedOrigins(String corsAllowedOrigins) { this.corsAllowedOrigins = corsAllowedOrigins; }
    public long getBudgetApprovalThresholdVnd() { return budgetApprovalThresholdVnd; }
    public void setBudgetApprovalThresholdVnd(long budgetApprovalThresholdVnd) { this.budgetApprovalThresholdVnd = budgetApprovalThresholdVnd; }
    public String getJwtSecret() { return jwtSecret; }
    public void setJwtSecret(String jwtSecret) { this.jwtSecret = jwtSecret; }
    public Telegram getTelegram() { return telegram; }
    public void setTelegram(Telegram telegram) { this.telegram = telegram; }
    public Meta getMeta() { return meta; }
    public void setMeta(Meta meta) { this.meta = meta; }
    public Gemini getGemini() { return gemini; }
    public void setGemini(Gemini gemini) { this.gemini = gemini; }
}
