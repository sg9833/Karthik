package com.example.studentcertificates.dto;

import com.example.studentcertificates.model.ApprovalStatus;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CertificateDTO {
    private Long id;
    private Long studentId;
    private String studentName;
    private String title;
    private String description;
    
    @JsonProperty("uploadDate")
    private LocalDateTime uploadDate;
    
    // Alias for uploadDate to support frontend expecting 'uploadedAt'
    @JsonProperty("uploadedAt")
    public LocalDateTime getUploadedAt() {
        return uploadDate;
    }
    
    @JsonProperty("createdAt")
    public LocalDateTime getCreatedAt() {
        return uploadDate;
    }
    
    private ApprovalStatus approvalStatus;
    private Long approvedBy; // teacher id
    private LocalDateTime approvalDate;
    private String category;
    private LocalDate achievementDate;
    
    // File information
    private String fileName;
    private String fileDownloadUrl;
}
