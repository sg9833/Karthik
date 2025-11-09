package com.example.studentcertificates.repository;

import com.example.studentcertificates.model.ApprovalStatus;
import com.example.studentcertificates.model.Certificate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CertificateRepository extends JpaRepository<Certificate, Long> {
    List<Certificate> findByStudentId(Long studentId);
    List<Certificate> findByApprovalStatus(ApprovalStatus status);
    List<Certificate> findByStudentIdOrderByAchievementDateAsc(Long studentId);
}
