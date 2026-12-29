package com.bahagroup.ads.repository;

import com.bahagroup.ads.entity.CampaignEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CampaignRepository extends JpaRepository<CampaignEntity, String> {
    List<CampaignEntity> findByOwnerIdOrderByUpdatedAtDesc(String ownerId);
    List<CampaignEntity> findAllByOrderByUpdatedAtDesc();
}
