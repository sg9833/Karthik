package com.example.studentcertificates.dto;

import com.example.studentcertificates.model.Role;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserDTO {
    private Long id;
    private String username;
    private String email;
    private String fullName;
    private Role role; // STUDENT or TEACHER
    private Boolean active;
}
