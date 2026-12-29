package com.bahagroup.ads.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "telegram_logs")
public class TelegramLogEntity {

    @Id
    private String id;

    private String ownerId;
    private String campaignId;
    private String campaignName;
    private String eventType;
    private boolean success;
    private boolean simulatedFallback;

    @Column(columnDefinition = "TEXT")
    private String messageText;

    private Long telegramMessageId;

    @Column(columnDefinition = "TEXT")
    private String errorMessage;

    private String createdAt;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getOwnerId() { return ownerId; }
    public void setOwnerId(String ownerId) { this.ownerId = ownerId; }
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
