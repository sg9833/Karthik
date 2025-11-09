package com.example.studentcertificates.controller;

import com.example.studentcertificates.dto.AuthRequest;
import com.example.studentcertificates.dto.AuthResponse;
import com.example.studentcertificates.dto.RegisterRequest;
import com.example.studentcertificates.dto.UserDTO;
import com.example.studentcertificates.model.Role;
import com.example.studentcertificates.model.User;
import com.example.studentcertificates.repository.UserRepository;
import com.example.studentcertificates.security.JwtUtil;
import com.example.studentcertificates.security.UserDetailsServiceImpl;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserDetailsServiceImpl userDetailsService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody AuthRequest request) {
        try {
            Authentication auth = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
            );

            org.springframework.security.core.userdetails.User principal = (org.springframework.security.core.userdetails.User) auth.getPrincipal();
            String token = jwtUtil.generateToken(principal);

            // Load full user to return details
            User user = userRepository.findByUsername(principal.getUsername()).orElse(null);
            UserDTO userDTO = mapToDto(user);

            return ResponseEntity.ok(new LoginResponse(userDTO, new AuthResponse(token, jwtUtil.getJwtExpirationMs())));
        } catch (AuthenticationException ex) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid credentials");
        }
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request) {
        // simple uniqueness checks
        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Username already taken");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Email already registered");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setFullName(request.getFullName());
        // Use role from request if provided, otherwise default to STUDENT
        user.setRole(request.getRole() != null ? request.getRole() : Role.STUDENT);

        user = userRepository.save(user);

        // Build UserDetails to generate token
        org.springframework.security.core.userdetails.User userDetails = (org.springframework.security.core.userdetails.User)
                userDetailsService.loadUserByUsername(user.getUsername());

        String token = jwtUtil.generateToken(userDetails);

        UserDTO userDTO = mapToDto(user);

        URI location = URI.create("/api/users/" + user.getId());
        return ResponseEntity.created(location).body(new LoginResponse(userDTO, new AuthResponse(token, jwtUtil.getJwtExpirationMs())));
    }

    @GetMapping("/me")
    public ResponseEntity<?> me() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String username;
        if (principal instanceof org.springframework.security.core.userdetails.User) {
            username = ((org.springframework.security.core.userdetails.User) principal).getUsername();
        } else if (principal instanceof String) {
            username = (String) principal;
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Unknown principal");
        }

        User user = userRepository.findByUsername(username).orElse(null);
        if (user == null) return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found");
        return ResponseEntity.ok(mapToDto(user));
    }

    private UserDTO mapToDto(User user) {
        if (user == null) return null;
    return new UserDTO(user.getId(), user.getUsername(), user.getEmail(), user.getFullName(), user.getRole(), user.getActive());
    }

    // small wrapper to return both user details and token in a single body
    record LoginResponse(UserDTO user, AuthResponse auth) {}
}
