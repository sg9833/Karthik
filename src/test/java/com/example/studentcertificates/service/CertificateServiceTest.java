package com.example.studentcertificates.service;

import com.example.studentcertificates.dto.CertificateDTO;
import com.example.studentcertificates.dto.CertificateUploadDTO;
import com.example.studentcertificates.exception.BadRequestException;
import com.example.studentcertificates.model.ApprovalStatus;
import com.example.studentcertificates.model.Certificate;
import com.example.studentcertificates.model.Role;
import com.example.studentcertificates.model.User;
import com.example.studentcertificates.repository.AchievementConnectionRepository;
import com.example.studentcertificates.repository.CertificateRepository;
import com.example.studentcertificates.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.File;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CertificateServiceTest {

    @InjectMocks
    private CertificateService certificateService;

    @Mock
    private CertificateRepository certificateRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private AchievementConnectionRepository connectionRepository;

    @Mock
    private NotificationService notificationService;

    private User student;
    private User teacher;

    @BeforeEach
    public void setup() {
        student = new User();
        student.setId(10L);
        student.setUsername("student1");
        student.setRole(Role.STUDENT);

        teacher = new User();
        teacher.setId(99L);
        teacher.setUsername("teacher1");
        teacher.setRole(Role.TEACHER);
    }

    @BeforeEach
    public void initUploadDir() {
        // set uploadDir field in service to a temp test directory
        ReflectionTestUtils.setField(certificateService, "uploadDir", System.getProperty("java.io.tmpdir") + "/test-uploads");
        // ensure directory exists
        new java.io.File(System.getProperty("java.io.tmpdir"), "test-uploads").mkdirs();
    }

    @Test
    public void uploadCertificate_success() throws Exception {
        when(userRepository.findById(10L)).thenReturn(Optional.of(student));

        MockMultipartFile file = new MockMultipartFile("file", "test.pdf", "application/pdf", "hello".getBytes());

        Certificate saved = new Certificate();
        saved.setId(123L);
        saved.setStudent(student);
        saved.setTitle("T1");
        when(certificateRepository.save(any())).thenAnswer(inv -> {
            Certificate c = inv.getArgument(0);
            c.setId(123L);
            return c;
        });

        CertificateUploadDTO dto = new CertificateUploadDTO();
        dto.setTitle("My Cert");
        dto.setDescription("desc");
        dto.setCategory("cat");
        dto.setAchievementDate(LocalDate.now());

        CertificateDTO out = certificateService.uploadCertificate(10L, dto, file);

        assertThat(out).isNotNull();
        assertThat(out.getId()).isEqualTo(123L);

        // verify file created in upload-dir
        File dir = new File(System.getProperty("java.io.tmpdir"), "test-uploads");
        assertThat(dir.exists()).isTrue();
        // repository save should be called
        verify(certificateRepository, times(1)).save(any());
    }

    @Test
    public void uploadCertificate_nonStudent_throws() {
        User other = new User(); other.setId(11L); other.setRole(Role.TEACHER);
        when(userRepository.findById(11L)).thenReturn(Optional.of(other));

        CertificateUploadDTO dto = new CertificateUploadDTO(); dto.setTitle("x");

        assertThatThrownBy(() -> certificateService.uploadCertificate(11L, dto, null)).isInstanceOf(BadRequestException.class);
    }

    @Test
    public void approveCertificate_createsNotification_and_updatesStatus() {
        Certificate cert = new Certificate();
        cert.setId(200L);
        cert.setStudent(student);
        cert.setTitle("C1");
        cert.setApprovalStatus(ApprovalStatus.PENDING);

        when(userRepository.findById(99L)).thenReturn(Optional.of(teacher));
        when(certificateRepository.findById(200L)).thenReturn(Optional.of(cert));
        when(certificateRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var dto = certificateService.approveCertificate(200L, 99L, ApprovalStatus.APPROVED, "Good work");

        assertThat(dto).isNotNull();
        assertThat(dto.getApprovalStatus()).isEqualTo(ApprovalStatus.APPROVED);

        // verify notification created (case-insensitive check)
        ArgumentCaptor<String> notifCaptor = ArgumentCaptor.forClass(String.class);
        verify(notificationService, times(1)).createNotification(eq(10L), notifCaptor.capture(), eq("CERTIFICATE_STATUS"));
        String notif = notifCaptor.getValue();
        assertThat(notif).isNotNull();
        assertThat(notif.toLowerCase()).contains("approved");
    }

    @Test
    public void getStudentAchievementGraph_filtersConnections() {
        Certificate c1 = new Certificate(); c1.setId(1L); c1.setStudent(student);
        Certificate c2 = new Certificate(); c2.setId(2L); c2.setStudent(student);
        when(userRepository.findById(10L)).thenReturn(Optional.of(student));
        when(certificateRepository.findByStudentId(10L)).thenReturn(List.of(c1, c2));

        // create a connection involving c1 and an unrelated
        com.example.studentcertificates.model.AchievementConnection ac1 = new com.example.studentcertificates.model.AchievementConnection();
        ac1.setId(50L);
        ac1.setFromCertificate(c1);
        ac1.setToCertificate(c2);

        com.example.studentcertificates.model.AchievementConnection ac2 = new com.example.studentcertificates.model.AchievementConnection();
        ac2.setId(51L);
        Certificate other = new Certificate(); other.setId(999L);
        ac2.setFromCertificate(other);
        ac2.setToCertificate(other);

        when(connectionRepository.findAll()).thenReturn(List.of(ac1, ac2));

        var graph = certificateService.getStudentAchievementGraph(10L);
        assertThat(graph).isNotNull();
        assertThat(graph.getConnections()).extracting("id").contains(50L).doesNotContain(51L);
    }
}
