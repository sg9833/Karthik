package com.example.studentcertificates.controller;

import com.example.studentcertificates.dto.AchievementGraphDTO;
import com.example.studentcertificates.dto.CertificateApprovalDTO;
import com.example.studentcertificates.dto.CertificateDTO;
import com.example.studentcertificates.dto.CertificateUploadDTO;
import com.example.studentcertificates.exception.BadRequestException;
import com.example.studentcertificates.exception.ResourceNotFoundException;
import com.example.studentcertificates.model.ApprovalStatus;
import com.example.studentcertificates.model.Certificate;
import com.example.studentcertificates.model.User;
import com.example.studentcertificates.repository.CertificateRepository;
import com.example.studentcertificates.repository.UserRepository;
import com.example.studentcertificates.service.CertificateService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/certificates")
@RequiredArgsConstructor
public class CertificateController {

    private final CertificateService certificateService;
    private final UserRepository userRepository;
    private final CertificateRepository certificateRepository;

    /**
     * Download/view certificate file by certificate ID.
     * Returns the actual file (PDF, image, etc.) stored on disk.
     * Accessible by authenticated TEACHER or STUDENT users.
     */
    @GetMapping("/{certificateId}/file")
    @PreAuthorize("hasRole('TEACHER') or hasRole('STUDENT')")
    public ResponseEntity<Resource> downloadCertificateFile(@PathVariable Long certificateId, Principal principal) {
        try {
            // Get certificate from database
            Certificate certificate = certificateRepository.findById(certificateId)
                    .orElseThrow(() -> new ResourceNotFoundException("Certificate not found with id: " + certificateId));
            
            // Get file path
            String filePath = certificate.getCertificateFilePath();
            if (filePath == null || filePath.isBlank()) {
                return ResponseEntity.notFound().build();
            }
            
            // Load file as Resource
            Path path = Paths.get(filePath).toAbsolutePath().normalize();
            File file = path.toFile();
            
            if (!file.exists()) {
                return ResponseEntity.notFound().build();
            }
            
            Resource resource = new UrlResource(path.toUri());
            
            // Determine content type
            String contentType = Files.probeContentType(path);
            if (contentType == null) {
                contentType = "application/octet-stream";
            }
            
            // Extract filename
            String fileName = file.getName();
            
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + fileName + "\"")
                    .body(resource);
                    
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Upload certificate with metadata and optional file.
     * Accepts multipart/form-data with fields for CertificateUploadDTO and a file under "file".
     */
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('STUDENT') or hasRole('TEACHER')")
    public ResponseEntity<?> uploadCertificate(@Valid @ModelAttribute CertificateUploadDTO dto,
                                               @RequestPart(value = "file", required = false) MultipartFile file,
                                               Principal principal) {
        // If the caller is a STUDENT, ensure they can only upload for themselves
        User caller = userRepository.findByUsername(principal.getName()).orElseThrow(() -> new BadRequestException("Caller not found"));
        if (caller.getRole() != null && caller.getRole().name().equals("STUDENT")) {
            if (dto.getStudentId() == null) {
                // force to caller
                dto.setStudentId(caller.getId());
            } else if (!dto.getStudentId().equals(caller.getId())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Students can only upload certificates for themselves");
            }
        }

        CertificateDTO created = certificateService.uploadCertificate(dto.getStudentId(), dto, file);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/student/{studentId}")
    @PreAuthorize("hasRole('TEACHER') or hasRole('STUDENT')")
    public ResponseEntity<List<CertificateDTO>> getCertificatesForStudent(@PathVariable Long studentId, Principal principal) {
        // Optionally restrict students to see only their own certificates (not implemented strictly here)
        // If needed, enforce caller check similar to upload endpoint.
        List<CertificateDTO> list = certificateService.getAllCertificatesForStudent(studentId);
        return ResponseEntity.ok(list);
    }

    @GetMapping("/pending")
    @PreAuthorize("hasRole('TEACHER')")
    public ResponseEntity<List<CertificateDTO>> getPendingCertificates() {
        List<CertificateDTO> list = certificateService.getPendingCertificates();
        return ResponseEntity.ok(list);
    }

    @GetMapping("/{certificateId}")
    @PreAuthorize("hasRole('TEACHER') or hasRole('STUDENT')")
    public ResponseEntity<CertificateDTO> getCertificateById(@PathVariable Long certificateId, Principal principal) {
        CertificateDTO certificate = certificateService.getCertificateById(certificateId);
        if (certificate == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(certificate);
    }

    @PutMapping("/approve")
    @PreAuthorize("hasRole('TEACHER')")
    public ResponseEntity<?> approveCertificate(@Valid @RequestBody CertificateApprovalDTO approvalDTO, Principal principal) {
        // Use the teacherId from principal when possible to avoid client spoofing
        User caller = userRepository.findByUsername(principal.getName()).orElseThrow(() -> new BadRequestException("Caller not found"));
        if (caller.getRole() == null || !caller.getRole().name().equals("TEACHER")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Only teachers can approve certificates");
        }

        Long teacherId = caller.getId();
        ApprovalStatus status = approvalDTO.getApprovalStatus();
        if (status == null) return ResponseEntity.badRequest().body("approvalStatus is required");

        String comments = approvalDTO.getComments();
        CertificateDTO updated = certificateService.approveCertificate(approvalDTO.getCertificateId(), teacherId, status, comments);
        return ResponseEntity.ok(updated);
    }

    @PostMapping("/{certificateId}/approve")
    @PreAuthorize("hasRole('TEACHER')")
    public ResponseEntity<?> approveCertificateById(@PathVariable Long certificateId, 
                                                    @RequestBody(required = false) java.util.Map<String, Object> body,
                                                    Principal principal) {
        User caller = userRepository.findByUsername(principal.getName()).orElseThrow(() -> new BadRequestException("Caller not found"));
        if (caller.getRole() == null || !caller.getRole().name().equals("TEACHER")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Only teachers can approve certificates");
        }

        Long teacherId = caller.getId();
        String comments = body != null && body.containsKey("comments") ? (String) body.get("comments") : null;
        
        CertificateDTO updated = certificateService.approveCertificate(certificateId, teacherId, ApprovalStatus.APPROVED, comments);
        return ResponseEntity.ok(updated);
    }

    @PostMapping("/{certificateId}/reject")
    @PreAuthorize("hasRole('TEACHER')")
    public ResponseEntity<?> rejectCertificateById(@PathVariable Long certificateId,
                                                   @RequestBody(required = false) java.util.Map<String, Object> body,
                                                   Principal principal) {
        User caller = userRepository.findByUsername(principal.getName()).orElseThrow(() -> new BadRequestException("Caller not found"));
        if (caller.getRole() == null || !caller.getRole().name().equals("TEACHER")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Only teachers can reject certificates");
        }

        Long teacherId = caller.getId();
        String comments = body != null && body.containsKey("reason") ? (String) body.get("reason") : null;
        
        CertificateDTO updated = certificateService.approveCertificate(certificateId, teacherId, ApprovalStatus.REJECTED, comments);
        return ResponseEntity.ok(updated);
    }

    @GetMapping("/graph/{studentId}")
    @PreAuthorize("hasRole('TEACHER') or hasRole('STUDENT')")
    public ResponseEntity<AchievementGraphDTO> getAchievementGraph(@PathVariable Long studentId, Principal principal) {
        AchievementGraphDTO graph = certificateService.getStudentAchievementGraph(studentId);
        return ResponseEntity.ok(graph);
    }
}
