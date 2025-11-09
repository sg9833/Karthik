package com.example.studentcertificates.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "certificates")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Certificate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    @JsonIgnore
    private User student;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "certificate_file_path")
    private String certificateFilePath;

    @Column(name = "upload_date", nullable = false)
    private LocalDateTime uploadDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "approval_status", nullable = false)
    private ApprovalStatus approvalStatus = ApprovalStatus.PENDING;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approved_by")
    @JsonIgnore
    private User approvedBy;

    @Column(name = "approval_date")
    private LocalDateTime approvalDate;

    private String category;

    @Column(name = "achievement_date")
    private LocalDate achievementDate;

    // Outgoing connections where this certificate is the source
    @OneToMany(mappedBy = "fromCertificate", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<AchievementConnection> outgoingConnections = new ArrayList<>();

    // Incoming connections where this certificate is the target
    @OneToMany(mappedBy = "toCertificate")
    @JsonIgnore
    private List<AchievementConnection> incomingConnections = new ArrayList<>();

    @PrePersist
    public void prePersist() {
        if (uploadDate == null) uploadDate = LocalDateTime.now();
        if (approvalStatus == null) approvalStatus = ApprovalStatus.PENDING;
    }
}
