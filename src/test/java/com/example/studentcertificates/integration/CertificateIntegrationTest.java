package com.example.studentcertificates.integration;

import com.example.studentcertificates.model.Role;
import com.example.studentcertificates.model.User;
import com.example.studentcertificates.repository.CertificateRepository;
import com.example.studentcertificates.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public class CertificateIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CertificateRepository certificateRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private User student;
    private User teacher;

    @BeforeEach
    public void setup() {
        certificateRepository.deleteAll();
        userRepository.deleteAll();

        student = new User();
        student.setUsername("student1");
    student.setEmail("student1@example.com");
    student.setFullName("Student One");
    student.setActive(true);
        student.setRole(Role.STUDENT);
        student.setPassword(passwordEncoder.encode("pw"));
        userRepository.save(student);

        teacher = new User();
        teacher.setUsername("teacher1");
    teacher.setEmail("teacher1@example.com");
    teacher.setFullName("Teacher One");
    teacher.setActive(true);
        teacher.setRole(Role.TEACHER);
        teacher.setPassword(passwordEncoder.encode("pw"));
        userRepository.save(teacher);
    }

    @Test
    public void fullUploadAndApprovalFlow_withAuth_andAuthz() throws Exception {
    // login student
    Map<String,String> auth = Map.of("username","student1","password","pw");
    HttpEntity<Map<String,String>> loginReq = new HttpEntity<>(auth);
    ResponseEntity<Map<String,Object>> loginResp = restTemplate.exchange(
        "/api/auth/login",
        HttpMethod.POST,
        loginReq,
        new ParameterizedTypeReference<>() {}
    );
    assertThat(loginResp.getStatusCode()).isEqualTo(HttpStatus.OK);
    Map<String,Object> body = loginResp.getBody();
    assertThat(body).containsKey("auth");
    Map<String,Object> authSection = (Map<String,Object>) body.get("auth");
    String studentToken = (String) authSection.get("token");
    assertThat(studentToken).isNotBlank();

    // upload certificate (multipart)
    HttpHeaders headers = new HttpHeaders();
    headers.setBearerAuth(studentToken);
    headers.setContentType(MediaType.MULTIPART_FORM_DATA);

    MultiValueMap<String,Object> multipart = new LinkedMultiValueMap<>();
    ByteArrayResource fileResource = new ByteArrayResource("dummy".getBytes()){
        @Override public String getFilename(){ return "test.pdf"; }
    };
    multipart.add("file", fileResource);
    multipart.add("studentId", String.valueOf(student.getId()));
    multipart.add("title", "Integration Cert");
    multipart.add("description", "desc");
    multipart.add("category", "cat");

    HttpEntity<MultiValueMap<String,Object>> uploadReq = new HttpEntity<>(multipart, headers);

    ResponseEntity<Map<String,Object>> uploadResp = restTemplate.exchange(
        "/api/certificates/upload",
        HttpMethod.POST,
        uploadReq,
        new ParameterizedTypeReference<>() {}
    );
    assertThat(uploadResp.getStatusCode()).isEqualTo(HttpStatus.CREATED);
    Map<String,Object> uploaded = uploadResp.getBody();
    assertThat(uploaded).isNotNull();
    Object certIdObj = uploaded.get("id");
    assertThat(certIdObj).isNotNull();
    Long certId = Long.valueOf(String.valueOf(certIdObj));

    // login teacher
    Map<String,String> tLogin = Map.of("username","teacher1","password","pw");
    HttpEntity<Map<String,String>> tLoginReq = new HttpEntity<>(tLogin);
    ResponseEntity<Map<String,Object>> teacherLoginResp = restTemplate.exchange(
        "/api/auth/login",
        HttpMethod.POST,
        tLoginReq,
        new ParameterizedTypeReference<>() {}
    );
    assertThat(teacherLoginResp.getStatusCode()).isEqualTo(HttpStatus.OK);
    String teacherToken = (String) ((Map<String,Object>)teacherLoginResp.getBody().get("auth")).get("token");
    assertThat(teacherToken).isNotBlank();

    // approve certificate as teacher
    HttpHeaders approveHeaders = new HttpHeaders();
    approveHeaders.setBearerAuth(teacherToken);
    approveHeaders.setContentType(MediaType.APPLICATION_JSON);
    Map<String,Object> approveBody = Map.of(
        "certificateId", certId,
        "approvalStatus", "APPROVED",
        "comments", "Good work",
        "teacherId", teacher.getId()
    );
    HttpEntity<Map<String,Object>> approveReq = new HttpEntity<>(approveBody, approveHeaders);
    ResponseEntity<Map<String,Object>> approveResp = restTemplate.exchange(
        "/api/certificates/approve",
        HttpMethod.PUT,
        approveReq,
        new ParameterizedTypeReference<>() {}
    );
    assertThat(approveResp.getStatusCode()).isEqualTo(HttpStatus.OK);
    Map<String,Object> approved = approveResp.getBody();
    assertThat(approved).isNotNull();
    assertThat(approved.get("approvalStatus")).isEqualTo("APPROVED");

    // negative: student trying to approve -> should be forbidden (403)
    HttpHeaders badHeaders = new HttpHeaders();
    // reuse student token
    badHeaders.setBearerAuth(studentToken);
    badHeaders.setContentType(MediaType.APPLICATION_JSON);
    HttpEntity<Map<String,Object>> badReq = new HttpEntity<>(approveBody, badHeaders);
    ResponseEntity<String> badResp = restTemplate.exchange("/api/certificates/approve", HttpMethod.PUT, badReq, String.class);
    assertThat(badResp.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    }
}
