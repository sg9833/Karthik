package com.example.studentcertificates.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AchievementGraphDTO {
    private List<CertificateDTO> certificates;
    private List<AchievementConnectionDTO> connections;
}
