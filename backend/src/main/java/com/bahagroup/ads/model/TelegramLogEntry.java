package com.bahagroup.ads.model;

public class TelegramLogEntry {
    private String id;
    private String campaignId;
    private String campaignName;
    private String eventType; // CREATED | APPROVAL_REQUIRED | APPROVED | REJECTED | VALIDATION_WARNING | INTEGRATION_ERROR | TEST
    private boolean success;
    private boolean simulatedFallback;
    private String messageText;
    private Long telegramMessageId;
    private String errorMessage;
    private String createdAt;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getCampaignId() { return campaignId; }
    public void setCampaignId(String campaignId) { this.campaignId = campaignId; }
    public String getCampaignName() { return campaignName; }
    public void setCampaignName(String campaignName) { this.campaignName = campaignName; }
    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }
    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }
    public boolean isSimulatedFallback() { return simulatedFallback; }
    public void setSimulatedFallback(boolean simulatedFallback) { this.simulatedFallback = simulatedFallback; }
    public String getMessageText() { return messageText; }
    public void setMessageText(String messageText) { this.messageText = messageText; }
    public Long getTelegramMessageId() { return telegramMessageId; }
    public void setTelegramMessageId(Long telegramMessageId) { this.telegramMessageId = telegramMessageId; }
    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
