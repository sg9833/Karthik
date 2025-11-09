package com.example.studentcertificates.dto;

import com.example.studentcertificates.model.ApprovalStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CertificateApprovalDTO {

    @NotNull(message = "certificateId is required")
    private Long certificateId;

    @NotNull(message = "approvalStatus is required")
    private ApprovalStatus approvalStatus;

    @NotNull(message = "teacherId is required")
    private Long teacherId;

    @Size(max = 2000)
    private String comments;
}
