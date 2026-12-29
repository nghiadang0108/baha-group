package com.bahagroup.ads.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class CampaignDraft {

    public static class MediaAsset {
        private String name;
        private String type; // "image" | "video"
        private String previewUrl;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
        public String getPreviewUrl() { return previewUrl; }
        public void setPreviewUrl(String previewUrl) { this.previewUrl = previewUrl; }
    }

    private String id;
    private String ownerId;
    private String platform = "meta";
    private String campaignName = "";
    private String productName = "";
    private String productDescription = "";
    private MediaAsset media;

    private String objective = "messages";

    private String location = "";
    private int ageMin = 24;
    private int ageMax = 48;
    private String gender = "all";
    private List<String> audienceInterests = new ArrayList<>();

    private String budgetType = "daily";
    private long budgetAmount = 200_000L;
    private int durationDays = 7;
    private String startDate = "";

    private String adHeadline = "";
    private String adPrimaryText = "";
    private String callToAction = "Nhắn tin tư vấn ngay";

    private String status = "Bản nháp";
    private boolean isSimulated = true;
    private boolean requiresApproval = false;
    private String approvalNote;
    private String externalCampaignId;
    private String externalAdSetId;
    private String externalAdId;
    private Map<String, Object> platformPayloadPreview;
    private String lastError;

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
    public MediaAsset getMedia() { return media; }
    public void setMedia(MediaAsset media) { this.media = media; }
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
    public List<String> getAudienceInterests() { return audienceInterests; }
    public void setAudienceInterests(List<String> audienceInterests) {
        this.audienceInterests = audienceInterests != null ? audienceInterests : new ArrayList<>();
    }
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
    public Map<String, Object> getPlatformPayloadPreview() { return platformPayloadPreview; }
    public void setPlatformPayloadPreview(Map<String, Object> platformPayloadPreview) { this.platformPayloadPreview = platformPayloadPreview; }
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
