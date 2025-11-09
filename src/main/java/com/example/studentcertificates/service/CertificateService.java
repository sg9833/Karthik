package com.example.studentcertificates.service;

import com.example.studentcertificates.dto.AchievementConnectionDTO;
import com.example.studentcertificates.dto.AchievementGraphDTO;
import com.example.studentcertificates.dto.CertificateDTO;
import com.example.studentcertificates.dto.CertificateUploadDTO;
import com.example.studentcertificates.exception.BadRequestException;
import com.example.studentcertificates.exception.ResourceNotFoundException;
import com.example.studentcertificates.model.AchievementConnection;
import com.example.studentcertificates.model.ApprovalStatus;
import com.example.studentcertificates.model.Certificate;
import com.example.studentcertificates.model.User;
import com.example.studentcertificates.repository.AchievementConnectionRepository;
import com.example.studentcertificates.repository.CertificateRepository;
import com.example.studentcertificates.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CertificateService {

    private final CertificateRepository certificateRepository;
    private final UserRepository userRepository;
    private final AchievementConnectionRepository connectionRepository;
    private final com.example.studentcertificates.service.NotificationService notificationService;

    @Value("${file.upload-dir:uploads}")
    private String uploadDir;

    /**
     * Upload a certificate (saves file to disk and certificate record to DB)
     */
    @Transactional
    public CertificateDTO uploadCertificate(Long userId, CertificateUploadDTO dto, MultipartFile multipartFile) {
        User student = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + userId));

        if (student.getRole() == null || !student.getRole().name().equals("STUDENT")) {
            throw new BadRequestException("User is not a student");
        }

        // validate DTO fields (basic checks)
        if (dto.getTitle() == null || dto.getTitle().isBlank()) {
            throw new BadRequestException("Certificate title is required");
        }

        // Ensure upload directory exists
        try {
            Path uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
            Files.createDirectories(uploadPath);

            String storedFilePath = null;
            if (multipartFile != null && !multipartFile.isEmpty()) {
                String original = Objects.requireNonNull(multipartFile.getOriginalFilename());
                String ext = "";
                int idx = original.lastIndexOf('.');
                if (idx > 0) ext = original.substring(idx);
                String filename = UUID.randomUUID().toString() + ext;
                Path target = uploadPath.resolve(filename);
                multipartFile.transferTo(target.toFile());
                storedFilePath = uploadPath.resolve(filename).toString();
            }

            Certificate cert = new Certificate();
            cert.setStudent(student);
            cert.setTitle(dto.getTitle());
            cert.setDescription(dto.getDescription());
            cert.setCertificateFilePath(storedFilePath);
            cert.setUploadDate(LocalDateTime.now());
            cert.setApprovalStatus(ApprovalStatus.PENDING);
            cert.setCategory(dto.getCategory());
            cert.setAchievementDate(dto.getAchievementDate());

            cert = certificateRepository.save(cert);

            return mapToDto(cert);

        } catch (IOException e) {
            throw new RuntimeException("Failed to store file", e);
        }
    }

    public List<CertificateDTO> getAllCertificatesForStudent(Long studentId) {
        // validate student exists
        userRepository.findById(studentId).orElseThrow(() -> new ResourceNotFoundException("Student not found: " + studentId));
        List<Certificate> list = certificateRepository.findByStudentId(studentId);
        return list.stream().map(this::mapToDto).collect(Collectors.toList());
    }

    public List<CertificateDTO> getPendingCertificates() {
        List<Certificate> list = certificateRepository.findByApprovalStatus(ApprovalStatus.PENDING);
        return list.stream().map(this::mapToDto).collect(Collectors.toList());
    }

    public CertificateDTO getCertificateById(Long certificateId) {
        Certificate cert = certificateRepository.findById(certificateId)
                .orElseThrow(() -> new ResourceNotFoundException("Certificate not found: " + certificateId));
        return mapToDto(cert);
    }

    @Transactional
    public CertificateDTO approveCertificate(Long certificateId, Long teacherId, ApprovalStatus status, String comments) {
        if (status == ApprovalStatus.PENDING) {
            throw new BadRequestException("Cannot set status back to PENDING via approval endpoint");
        }

        User teacher = userRepository.findById(teacherId).orElseThrow(() -> new ResourceNotFoundException("Teacher not found: " + teacherId));
        if (teacher.getRole() == null || !teacher.getRole().name().equals("TEACHER")) {
            throw new BadRequestException("User is not a teacher");
        }

        Certificate cert = certificateRepository.findById(certificateId).orElseThrow(() -> new ResourceNotFoundException("Certificate not found: " + certificateId));

        cert.setApprovalStatus(status);
        cert.setApprovedBy(teacher);
        cert.setApprovalDate(LocalDateTime.now());

        cert = certificateRepository.save(cert);

        // create notification for the student
        try {
            Long studentId = cert.getStudent() != null ? cert.getStudent().getId() : null;
            if (studentId != null) {
                String teacherName = teacher.getFullName() != null ? teacher.getFullName() : teacher.getUsername();
                String msg = String.format("Your certificate '%s' was %s by %s.%s", cert.getTitle(), status.name(), teacherName, (comments != null && !comments.isBlank()) ? " Comment: " + comments : "");
                notificationService.createNotification(studentId, msg, "CERTIFICATE_STATUS");
            }
        } catch (Exception ignored) {}

        return mapToDto(cert);
    }

    /**
     * Build an achievement graph for a student: certificates + connections where either endpoint is one of student's certificates
     */
    public AchievementGraphDTO getStudentAchievementGraph(Long studentId) {
        userRepository.findById(studentId).orElseThrow(() -> new ResourceNotFoundException("Student not found: " + studentId));

        List<Certificate> certs = certificateRepository.findByStudentId(studentId);
        List<Long> certIds = certs.stream().map(Certificate::getId).filter(Objects::nonNull).collect(Collectors.toList());

        // collect certificates DTOs
        List<CertificateDTO> certDtos = certs.stream().map(this::mapToDto).collect(Collectors.toList());

        // find connections where from or to is in certIds. Using repo.findAll() then filtering to avoid adding new repo methods here.
        List<AchievementConnection> allConns = connectionRepository.findAll();
        List<AchievementConnectionDTO> connDtos = allConns.stream()
                .filter(c -> certIds.contains(c.getFromCertificate().getId()) || certIds.contains(c.getToCertificate().getId()))
                .map(this::mapToConnectionDto)
                .collect(Collectors.toList());

        return new AchievementGraphDTO(certDtos, connDtos);
    }

    public List<CertificateDTO> getAllCertificates() {
        List<com.example.studentcertificates.model.Certificate> list = certificateRepository.findAll();
        return list.stream().map(this::mapToDto).collect(java.util.stream.Collectors.toList());
    }

    /* ----------------- helpers ------------------ */
    private CertificateDTO mapToDto(Certificate c) {
        Long approvedById = c.getApprovedBy() != null ? c.getApprovedBy().getId() : null;
        String studentName = c.getStudent() != null ? (c.getStudent().getFullName() != null ? c.getStudent().getFullName() : c.getStudent().getUsername()) : null;
        
        // Extract filename and create proper download URL
        String fileName = null;
        String fileDownloadUrl = null;
        if (c.getCertificateFilePath() != null && !c.getCertificateFilePath().isBlank()) {
            // Extract just the filename from the full path
            String fullPath = c.getCertificateFilePath();
            int lastSlash = Math.max(fullPath.lastIndexOf('/'), fullPath.lastIndexOf('\\'));
            fileName = lastSlash >= 0 ? fullPath.substring(lastSlash + 1) : fullPath;
            
            // Create proper API URL for file download
            if (c.getId() != null) {
                fileDownloadUrl = "/api/certificates/" + c.getId() + "/file";
            }
        }
        
        CertificateDTO dto = new CertificateDTO(
                c.getId(),
                c.getStudent() != null ? c.getStudent().getId() : null,
                studentName,
                c.getTitle(),
                c.getDescription(),
                c.getUploadDate(),
                c.getApprovalStatus(),
                approvedById,
                c.getApprovalDate(),
                c.getCategory(),
                c.getAchievementDate(),
                fileName,
                fileDownloadUrl
        );
        
        return dto;
    }

    private AchievementConnectionDTO mapToConnectionDto(AchievementConnection ac) {
        return new AchievementConnectionDTO(ac.getId(), ac.getFromCertificate().getId(), ac.getToCertificate().getId(), ac.getConnectionType());
    }
}
