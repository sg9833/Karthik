package com.example.studentcertificates.controller;

import com.example.studentcertificates.dto.CertificateDTO;
import com.example.studentcertificates.model.Role;
import com.example.studentcertificates.model.User;
import com.example.studentcertificates.service.CertificateService;
import com.example.studentcertificates.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = CertificateController.class)
public class CertificateControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CertificateService certificateService;

    @MockBean
    private UserRepository userRepository;

    // JwtUtil is required by the security filter beans that may be created in the WebMvcTest slice
    @org.springframework.boot.test.mock.mockito.MockBean
    private com.example.studentcertificates.security.JwtUtil jwtUtil;

    @org.springframework.boot.test.mock.mockito.MockBean
    private com.example.studentcertificates.security.UserDetailsServiceImpl userDetailsService;

    @Test
    @WithMockUser(username = "student1", roles = {"STUDENT"})
    public void uploadCertificate_student_success() throws Exception {
        User caller = new User(); caller.setId(10L); caller.setUsername("student1"); caller.setRole(Role.STUDENT);
        when(userRepository.findByUsername("student1")).thenReturn(Optional.of(caller));

        MockMultipartFile file = new MockMultipartFile("file", "test.pdf", "application/pdf", "data".getBytes());

    when(certificateService.uploadCertificate(any(), any(), any())).thenReturn(new com.example.studentcertificates.dto.CertificateDTO(1L, 10L, "student1", "T", "D", java.time.LocalDateTime.now(), null, null, null, "cat", java.time.LocalDate.now(), null, null));

    mockMvc.perform(multipart("/api/certificates/upload")
        .file(file)
        .param("studentId", "10")
        .param("title", "T")
        .param("description", "D")
        .param("category", "cat")
        .with(csrf()))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.id").value(1));
    // add CSRF when security filters are enabled in the WebMvcTest slice
    // (some test setups require explicit csrf token)
    }

    @Test
    @WithMockUser(username = "student1", roles = {"STUDENT"})
    public void uploadCertificate_student_forbiddenWhenDifferentStudent() throws Exception {
        User caller = new User(); caller.setId(10L); caller.setUsername("student1"); caller.setRole(Role.STUDENT);
        when(userRepository.findByUsername("student1")).thenReturn(Optional.of(caller));

        MockMultipartFile file = new MockMultipartFile("file", "test.pdf", "application/pdf", "data".getBytes());

    mockMvc.perform(multipart("/api/certificates/upload")
        .file(file)
        .param("studentId", "11")
        .param("title", "T")
        .with(csrf()))
        .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "teacher1", roles = {"TEACHER"})
    public void approveCertificate_teacher_success() throws Exception {
        User teacher = new User(); teacher.setId(99L); teacher.setUsername("teacher1"); teacher.setRole(Role.TEACHER);
        when(userRepository.findByUsername("teacher1")).thenReturn(Optional.of(teacher));

    String body = "{\"certificateId\":200,\"approvalStatus\":\"APPROVED\",\"comments\":\"Good\", \"teacherId\":99 }";
    when(certificateService.approveCertificate(any(), any(), any(), any())).thenReturn(new com.example.studentcertificates.dto.CertificateDTO(200L, 10L, "student", "T", "D", java.time.LocalDateTime.now(), null, null, null, "cat", java.time.LocalDate.now(), null, null));

    mockMvc.perform(put("/api/certificates/approve")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(200));

    }
}
