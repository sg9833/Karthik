package com.example.studentcertificates.controller;

import com.example.studentcertificates.dto.AuthRequest;
import com.example.studentcertificates.model.Role;
import com.example.studentcertificates.model.User;
import com.example.studentcertificates.repository.UserRepository;
import com.example.studentcertificates.security.JwtUtil;
import com.example.studentcertificates.security.UserDetailsServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = AuthController.class)
@org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc(addFilters = false)
public class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AuthenticationManager authenticationManager;

    @MockBean
    private JwtUtil jwtUtil;

    @org.springframework.boot.test.mock.mockito.MockBean
    private org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;

    @MockBean
    private UserRepository userRepository;

    @MockBean
    private UserDetailsServiceImpl userDetailsService;

    @Test
    public void login_success_returnsTokenAndUser() throws Exception {
        AuthRequest req = new AuthRequest();
        req.setUsername("alice");
        req.setPassword("pw");

        org.springframework.security.core.userdetails.User principal = new org.springframework.security.core.userdetails.User("alice","pw", List.of(new SimpleGrantedAuthority("ROLE_STUDENT")));
        Authentication auth = new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());
        when(authenticationManager.authenticate(any())).thenReturn(auth);
        when(jwtUtil.generateToken(principal)).thenReturn("fake-jwt");

        User user = new User(); user.setId(5L); user.setUsername("alice"); user.setRole(Role.STUDENT);
        when(userRepository.findByUsername("alice")).thenReturn(Optional.of(user));

        mockMvc.perform(post("/api/auth/login")
        .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.auth.token").value("fake-jwt"))
                .andExpect(jsonPath("$.user.username").value("alice"));
    }
}
