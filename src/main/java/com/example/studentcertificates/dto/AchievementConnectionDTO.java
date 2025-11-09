package com.example.studentcertificates.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AchievementConnectionDTO {
    private Long id;
    private Long fromCertificateId;
    private Long toCertificateId;
    private String connectionType;
}
