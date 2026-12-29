package com.bahagroup.ads.repository;

import com.bahagroup.ads.entity.TelegramLogEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TelegramLogRepository extends JpaRepository<TelegramLogEntity, String> {
    List<TelegramLogEntity> findTop50ByOwnerIdOrderByCreatedAtDesc(String ownerId);
    List<TelegramLogEntity> findTop50ByOrderByCreatedAtDesc();
}
