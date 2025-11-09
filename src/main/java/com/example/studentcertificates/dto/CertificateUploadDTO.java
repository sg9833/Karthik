package com.example.studentcertificates.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CertificateUploadDTO {

    // studentId is optional - will be auto-filled from authenticated user for STUDENT role
    private Long studentId;

    @NotBlank(message = "title is required")
    @Size(max = 255)
    private String title;

    @Size(max = 5000)
    private String description;

    @Size(max = 100)
    private String category;

    // Achievement date (date when achievement happened)
    private LocalDate achievementDate;

    // NOTE: For file uploads use MultipartFile in controller method signature (not here)
}
