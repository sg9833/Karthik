package com.example.studentcertificates.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "achievement_connections")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AchievementConnection {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "from_certificate_id", nullable = false)
    private Certificate fromCertificate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "to_certificate_id", nullable = false)
    private Certificate toCertificate;

    @Column(name = "connection_type", nullable = false)
    private String connectionType;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        if (createdAt == null) createdAt = LocalDateTime.now();
    }
}
