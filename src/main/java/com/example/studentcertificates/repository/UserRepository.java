package com.example.studentcertificates.repository;

import com.example.studentcertificates.model.Role;
import com.example.studentcertificates.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    List<User> findByRole(Role role);
    boolean existsByEmail(String email);
}
