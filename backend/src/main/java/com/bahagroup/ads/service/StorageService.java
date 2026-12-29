package com.bahagroup.ads.service;

import com.bahagroup.ads.entity.CampaignEntity;
import com.bahagroup.ads.entity.TelegramLogEntity;
import com.bahagroup.ads.model.CampaignDraft;
import com.bahagroup.ads.model.TelegramLogEntry;
import com.bahagroup.ads.repository.CampaignRepository;
import com.bahagroup.ads.repository.TelegramLogRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class StorageService {

    private final CampaignRepository campaignRepository;
    private final TelegramLogRepository telegramLogRepository;
    private final ObjectMapper objectMapper;

    public StorageService(
            CampaignRepository campaignRepository,
            TelegramLogRepository telegramLogRepository,
            ObjectMapper objectMapper
    ) {
        this.campaignRepository = campaignRepository;
        this.telegramLogRepository = telegramLogRepository;
        this.objectMapper = objectMapper;
    }

    public List<CampaignDraft> listCampaigns(String ownerId, boolean isAdmin) {
        List<CampaignEntity> entities = isAdmin
                ? campaignRepository.findAllByOrderByUpdatedAtDesc()
                : campaignRepository.findByOwnerIdOrderByUpdatedAtDesc(ownerId);
        return entities.stream().map(this::toDraft).toList();
    }

    public Optional<CampaignDraft> findById(String id) {
        return campaignRepository.findById(id).map(this::toDraft);
    }

    public CampaignDraft upsertCampaign(CampaignDraft draft) {
        CampaignEntity entity = toEntity(draft);
        campaignRepository.save(entity);
        return draft;
    }

    public boolean deleteCampaign(String id) {
        if (!campaignRepository.existsById(id)) {
            return false;
        }
        campaignRepository.deleteById(id);
        return true;
    }

    public List<TelegramLogEntry> listTelegramLogs(String ownerId, boolean isAdmin) {
        List<TelegramLogEntity> entities = isAdmin
                ? telegramLogRepository.findTop50ByOrderByCreatedAtDesc()
                : telegramLogRepository.findTop50ByOwnerIdOrderByCreatedAtDesc(ownerId);
        return entities.stream().map(this::toLogEntry).toList();
    }

    public void appendTelegramLog(TelegramLogEntry entry, String ownerId) {
        TelegramLogEntity entity = new TelegramLogEntity();
        entity.setId(entry.getId());
        entity.setOwnerId(ownerId);
        entity.setCampaignId(entry.getCampaignId());
        entity.setCampaignName(entry.getCampaignName());
        entity.setEventType(entry.getEventType());
        entity.setSuccess(entry.isSuccess());
        entity.setSimulatedFallback(entry.isSimulatedFallback());
        entity.setMessageText(entry.getMessageText());
        entity.setTelegramMessageId(entry.getTelegramMessageId());
        entity.setErrorMessage(entry.getErrorMessage());
        entity.setCreatedAt(entry.getCreatedAt());
        telegramLogRepository.save(entity);
    }

    private CampaignDraft toDraft(CampaignEntity e) {
        CampaignDraft d = new CampaignDraft();
        d.setId(e.getId());
        d.setOwnerId(e.getOwnerId());
        d.setPlatform(e.getPlatform());
        d.setCampaignName(e.getCampaignName());
        d.setProductName(e.getProductName());
        d.setProductDescription(e.getProductDescription());
        if (e.getMediaName() != null && e.getMediaPreviewUrl() != null) {
            CampaignDraft.MediaAsset asset = new CampaignDraft.MediaAsset();
            asset.setName(e.getMediaName());
            asset.setType(e.getMediaType());
            asset.setPreviewUrl(e.getMediaPreviewUrl());
            d.setMedia(asset);
        }
        d.setObjective(e.getObjective());
        d.setLocation(e.getLocation());
        d.setAgeMin(e.getAgeMin());
        d.setAgeMax(e.getAgeMax());
        d.setGender(e.getGender());
        if (e.getAudienceInterestsJson() != null) {
            try {
                d.setAudienceInterests(objectMapper.readValue(e.getAudienceInterestsJson(), new TypeReference<>() {}));
            } catch (Exception ignored) {}
        }
        d.setBudgetType(e.getBudgetType());
        d.setBudgetAmount(e.getBudgetAmount());
        d.setDurationDays(e.getDurationDays());
        d.setStartDate(e.getStartDate());
        d.setAdHeadline(e.getAdHeadline());
        d.setAdPrimaryText(e.getAdPrimaryText());
        d.setCallToAction(e.getCallToAction());
        d.setStatus(e.getStatus());
        d.setSimulated(e.isSimulated());
        d.setRequiresApproval(e.isRequiresApproval());
        d.setApprovalNote(e.getApprovalNote());
        d.setExternalCampaignId(e.getExternalCampaignId());
        d.setExternalAdSetId(e.getExternalAdSetId());
        d.setExternalAdId(e.getExternalAdId());
        if (e.getPlatformPayloadJson() != null) {
            try {
                d.setPlatformPayloadPreview(objectMapper.readValue(e.getPlatformPayloadJson(), new TypeReference<Map<String, Object>>() {}));
            } catch (Exception ignored) {}
        }
        d.setLastError(e.getLastError());
        d.setInsightsReach(e.getInsightsReach());
        d.setInsightsImpressions(e.getInsightsImpressions());
        d.setInsightsSpendVnd(e.getInsightsSpendVnd());
        d.setInsightsResults(e.getInsightsResults());
        d.setInsightsUpdatedAt(e.getInsightsUpdatedAt());
        d.setCreatedAt(e.getCreatedAt());
        d.setUpdatedAt(e.getUpdatedAt());
        return d;
    }

    private CampaignEntity toEntity(CampaignDraft d) {
        CampaignEntity e = new CampaignEntity();
        e.setId(d.getId());
        e.setOwnerId(d.getOwnerId() == null ? "usr_owner_1" : d.getOwnerId());
        e.setPlatform(d.getPlatform());
        e.setCampaignName(d.getCampaignName());
        e.setProductName(d.getProductName());
        e.setProductDescription(d.getProductDescription());
        if (d.getMedia() != null) {
            e.setMediaName(d.getMedia().getName());
            e.setMediaType(d.getMedia().getType());
            e.setMediaPreviewUrl(d.getMedia().getPreviewUrl());
        }
        e.setObjective(d.getObjective());
        e.setLocation(d.getLocation());
        e.setAgeMin(d.getAgeMin());
        e.setAgeMax(d.getAgeMax());
        e.setGender(d.getGender());
        try {
            e.setAudienceInterestsJson(objectMapper.writeValueAsString(d.getAudienceInterests()));
        } catch (Exception ignored) {}
        e.setBudgetType(d.getBudgetType());
        e.setBudgetAmount(d.getBudgetAmount());
        e.setDurationDays(d.getDurationDays());
        e.setStartDate(d.getStartDate());
        e.setAdHeadline(d.getAdHeadline());
        e.setAdPrimaryText(d.getAdPrimaryText());
        e.setCallToAction(d.getCallToAction());
        e.setStatus(d.getStatus());
        e.setSimulated(d.isSimulated());
        e.setRequiresApproval(d.isRequiresApproval());
        e.setApprovalNote(d.getApprovalNote());
        e.setExternalCampaignId(d.getExternalCampaignId());
        e.setExternalAdSetId(d.getExternalAdSetId());
        e.setExternalAdId(d.getExternalAdId());
        if (d.getPlatformPayloadPreview() != null) {
            try {
                e.setPlatformPayloadJson(objectMapper.writeValueAsString(d.getPlatformPayloadPreview()));
            } catch (Exception ignored) {}
        }
        e.setLastError(d.getLastError());
        e.setInsightsReach(d.getInsightsReach());
        e.setInsightsImpressions(d.getInsightsImpressions());
        e.setInsightsSpendVnd(d.getInsightsSpendVnd());
        e.setInsightsResults(d.getInsightsResults());
        e.setInsightsUpdatedAt(d.getInsightsUpdatedAt());
        e.setCreatedAt(d.getCreatedAt());
        e.setUpdatedAt(d.getUpdatedAt());
        return e;
    }

    private TelegramLogEntry toLogEntry(TelegramLogEntity e) {
        TelegramLogEntry log = new TelegramLogEntry();
        log.setId(e.getId());
        log.setCampaignId(e.getCampaignId());
        log.setCampaignName(e.getCampaignName());
        log.setEventType(e.getEventType());
        log.setSuccess(e.isSuccess());
        log.setSimulatedFallback(e.isSimulatedFallback());
        log.setMessageText(e.getMessageText());
        log.setTelegramMessageId(e.getTelegramMessageId());
        log.setErrorMessage(e.getErrorMessage());
        log.setCreatedAt(e.getCreatedAt());
        return log;
    }
}
