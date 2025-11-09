package com.example.studentcertificates.repository;

import com.example.studentcertificates.model.AchievementConnection;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AchievementConnectionRepository extends JpaRepository<AchievementConnection, Long> {
    List<AchievementConnection> findByFromCertificateIdOrToCertificateId(Long fromId, Long toId);
}
