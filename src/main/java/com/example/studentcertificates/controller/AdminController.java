package com.example.studentcertificates.controller;

import com.example.studentcertificates.dto.CertificateDTO;
import com.example.studentcertificates.dto.UserDTO;
import com.example.studentcertificates.exception.ResourceNotFoundException;
import com.example.studentcertificates.model.Role;
import com.example.studentcertificates.model.User;
import com.example.studentcertificates.repository.CertificateRepository;
import com.example.studentcertificates.repository.UserRepository;
import com.example.studentcertificates.service.CertificateService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UserRepository userRepository;
    private final CertificateService certificateService;
    private final CertificateRepository certificateRepository;

    @GetMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    public List<UserDTO> listUsers() {
        return userRepository.findAll().stream().map(u -> new UserDTO(u.getId(), u.getUsername(), u.getEmail(), u.getFullName(), u.getRole(), u.getActive())).collect(Collectors.toList());
    }

    @PutMapping("/users/{id}/active")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> setUserActive(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Boolean active = body.get("active") == null ? null : Boolean.valueOf(body.get("active").toString());
        if (active == null) return ResponseEntity.badRequest().body("'active' boolean is required");
        User u = userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));
        u.setActive(active);
        userRepository.save(u);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/users/{id}/role")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> setUserRole(@PathVariable Long id, @RequestBody Map<String, String> body) {
        String role = body.get("role");
        if (role == null) return ResponseEntity.badRequest().body("'role' is required");
        User u = userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));
        try {
            u.setRole(Role.valueOf(role));
        } catch (Exception ex) {
            return ResponseEntity.badRequest().body("Unknown role: " + role);
        }
        userRepository.save(u);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/certificates")
    @PreAuthorize("hasRole('ADMIN')")
    public List<CertificateDTO> listAllCertificates() {
        return certificateService.getAllCertificates();
    }

    @GetMapping("/categories")
    @PreAuthorize("hasRole('ADMIN')")
    public List<String> listCategories() {
        return certificateRepository.findAll().stream().map(c -> c.getCategory() == null ? "Uncategorized" : c.getCategory()).distinct().collect(Collectors.toList());
    }

    @DeleteMapping("/categories/{name}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteCategory(@PathVariable String name) {
        // set certificates with this category to null (or 'Uncategorized')
        List<com.example.studentcertificates.model.Certificate> list = certificateRepository.findAll().stream().filter(c -> {
            String cat = c.getCategory() == null ? "Uncategorized" : c.getCategory();
            return cat.equals(name);
        }).collect(Collectors.toList());
        list.forEach(c -> { c.setCategory(null); });
        certificateRepository.saveAll(list);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/reports/summary")
    @PreAuthorize("hasRole('ADMIN')")
    public Map<String, Object> summaryReport() {
        Map<String, Object> out = new HashMap<>();
        long totalUsers = userRepository.count();
        long totalCertificates = certificateRepository.count();
        long approved = certificateRepository.findAll().stream().filter(c -> c.getApprovalStatus() != null && c.getApprovalStatus().name().equals("APPROVED")).count();
        long pending = certificateRepository.findAll().stream().filter(c -> c.getApprovalStatus() != null && c.getApprovalStatus().name().equals("PENDING")).count();
        long rejected = certificateRepository.findAll().stream().filter(c -> c.getApprovalStatus() != null && c.getApprovalStatus().name().equals("REJECTED")).count();
        out.put("totalUsers", totalUsers);
        out.put("totalCertificates", totalCertificates);
        out.put("approved", approved);
        out.put("pending", pending);
        out.put("rejected", rejected);
        return out;
    }
}
