package com.bahagroup.ads.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "campaigns")
public class CampaignEntity {

    @Id
    private String id;

    @Column(nullable = false)
    private String ownerId;

    @Column(nullable = false)
    private String platform;

    @Column(nullable = false)
    private String campaignName;

    @Column(nullable = false)
    private String productName;

    @Column(columnDefinition = "TEXT")
    private String productDescription;

    private String mediaName;
    private String mediaType;

    @Column(columnDefinition = "TEXT")
    private String mediaPreviewUrl;

    private String objective;
    private String location;
    private int ageMin;
    private int ageMax;
    private String gender;

    @Column(columnDefinition = "TEXT")
    private String audienceInterestsJson;

    private String budgetType;
    private long budgetAmount;
    private int durationDays;
    private String startDate;

    @Column(columnDefinition = "TEXT")
    private String adHeadline;

    @Column(columnDefinition = "TEXT")
    private String adPrimaryText;

    private String callToAction;

    @Column(nullable = false)
    private String status;

    private boolean isSimulated;
    private boolean requiresApproval;
    private String approvalNote;
    private String externalCampaignId;
    private String externalAdSetId;
    private String externalAdId;

    @Column(columnDefinition = "TEXT")
    private String platformPayloadJson;

    @Column(columnDefinition = "TEXT")
    private String lastError;

    // Số liệu thực tế đồng bộ từ nền tảng (nếu chạy thật)
    private Long insightsReach;
    private Long insightsImpressions;
    private Long insightsSpendVnd;
    private Long insightsResults;
    private String insightsUpdatedAt;

    private String createdAt;
    private String updatedAt;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getOwnerId() { return ownerId; }
    public void setOwnerId(String ownerId) { this.ownerId = ownerId; }
    public String getPlatform() { return platform; }
    public void setPlatform(String platform) { this.platform = platform; }
    public String getCampaignName() { return campaignName; }
    public void setCampaignName(String campaignName) { this.campaignName = campaignName; }
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public String getProductDescription() { return productDescription; }
    public void setProductDescription(String productDescription) { this.productDescription = productDescription; }
    public String getMediaName() { return mediaName; }
    public void setMediaName(String mediaName) { this.mediaName = mediaName; }
    public String getMediaType() { return mediaType; }
    public void setMediaType(String mediaType) { this.mediaType = mediaType; }
    public String getMediaPreviewUrl() { return mediaPreviewUrl; }
    public void setMediaPreviewUrl(String mediaPreviewUrl) { this.mediaPreviewUrl = mediaPreviewUrl; }
    public String getObjective() { return objective; }
    public void setObjective(String objective) { this.objective = objective; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public int getAgeMin() { return ageMin; }
    public void setAgeMin(int ageMin) { this.ageMin = ageMin; }
    public int getAgeMax() { return ageMax; }
    public void setAgeMax(int ageMax) { this.ageMax = ageMax; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public String getAudienceInterestsJson() { return audienceInterestsJson; }
    public void setAudienceInterestsJson(String audienceInterestsJson) { this.audienceInterestsJson = audienceInterestsJson; }
    public String getBudgetType() { return budgetType; }
    public void setBudgetType(String budgetType) { this.budgetType = budgetType; }
    public long getBudgetAmount() { return budgetAmount; }
    public void setBudgetAmount(long budgetAmount) { this.budgetAmount = budgetAmount; }
    public int getDurationDays() { return durationDays; }
    public void setDurationDays(int durationDays) { this.durationDays = durationDays; }
    public String getStartDate() { return startDate; }
    public void setStartDate(String startDate) { this.startDate = startDate; }
    public String getAdHeadline() { return adHeadline; }
    public void setAdHeadline(String adHeadline) { this.adHeadline = adHeadline; }
    public String getAdPrimaryText() { return adPrimaryText; }
    public void setAdPrimaryText(String adPrimaryText) { this.adPrimaryText = adPrimaryText; }
    public String getCallToAction() { return callToAction; }
    public void setCallToAction(String callToAction) { this.callToAction = callToAction; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public boolean isSimulated() { return isSimulated; }
    public void setSimulated(boolean simulated) { isSimulated = simulated; }
    public boolean isRequiresApproval() { return requiresApproval; }
    public void setRequiresApproval(boolean requiresApproval) { this.requiresApproval = requiresApproval; }
    public String getApprovalNote() { return approvalNote; }
    public void setApprovalNote(String approvalNote) { this.approvalNote = approvalNote; }
    public String getExternalCampaignId() { return externalCampaignId; }
    public void setExternalCampaignId(String externalCampaignId) { this.externalCampaignId = externalCampaignId; }
    public String getExternalAdSetId() { return externalAdSetId; }
    public void setExternalAdSetId(String externalAdSetId) { this.externalAdSetId = externalAdSetId; }
    public String getExternalAdId() { return externalAdId; }
    public void setExternalAdId(String externalAdId) { this.externalAdId = externalAdId; }
    public String getPlatformPayloadJson() { return platformPayloadJson; }
    public void setPlatformPayloadJson(String platformPayloadJson) { this.platformPayloadJson = platformPayloadJson; }
    public String getLastError() { return lastError; }
    public void setLastError(String lastError) { this.lastError = lastError; }
    public Long getInsightsReach() { return insightsReach; }
    public void setInsightsReach(Long insightsReach) { this.insightsReach = insightsReach; }
    public Long getInsightsImpressions() { return insightsImpressions; }
    public void setInsightsImpressions(Long insightsImpressions) { this.insightsImpressions = insightsImpressions; }
    public Long getInsightsSpendVnd() { return insightsSpendVnd; }
    public void setInsightsSpendVnd(Long insightsSpendVnd) { this.insightsSpendVnd = insightsSpendVnd; }
    public Long getInsightsResults() { return insightsResults; }
    public void setInsightsResults(Long insightsResults) { this.insightsResults = insightsResults; }
    public String getInsightsUpdatedAt() { return insightsUpdatedAt; }
    public void setInsightsUpdatedAt(String insightsUpdatedAt) { this.insightsUpdatedAt = insightsUpdatedAt; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
    public String getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }
}
