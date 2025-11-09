package com.example.studentcertificates.controller;

import com.example.studentcertificates.model.Notification;
import com.example.studentcertificates.repository.UserRepository;
import com.example.studentcertificates.service.NotificationService;
import com.example.studentcertificates.exception.BadRequestException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;
    private final UserRepository userRepository;

    @GetMapping("/unread")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<Object>> getUnread(Principal principal) {
        var user = userRepository.findByUsername(principal.getName()).orElseThrow(() -> new BadRequestException("User not found"));
        List<Notification> list = notificationService.getUnreadForUser(user.getId());
        List<Object> dto = list.stream().map(n -> {
            return java.util.Map.of("id", n.getId(), "message", n.getMessage(), "type", n.getType(), "createdAt", n.getCreatedAt(), "isRead", n.isRead());
        }).collect(Collectors.toList());
        return ResponseEntity.ok(dto);
    }

    @GetMapping("")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<Object>> getAll(Principal principal) {
        var user = userRepository.findByUsername(principal.getName()).orElseThrow(() -> new BadRequestException("User not found"));
        List<Notification> list = notificationService.getAllForUser(user.getId());
        List<Object> dto = list.stream().map(n -> java.util.Map.of("id", n.getId(), "message", n.getMessage(), "type", n.getType(), "createdAt", n.getCreatedAt(), "isRead", n.isRead())).collect(Collectors.toList());
        return ResponseEntity.ok(dto);
    }

    @PostMapping("/{id}/read")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> markRead(@PathVariable Long id, Principal principal) {
        var user = userRepository.findByUsername(principal.getName()).orElseThrow(() -> new BadRequestException("User not found"));
        notificationService.markAsRead(id, user.getId());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/markall")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> markAll(Principal principal) {
        var user = userRepository.findByUsername(principal.getName()).orElseThrow(() -> new BadRequestException("User not found"));
        notificationService.markAllAsRead(user.getId());
        return ResponseEntity.ok().build();
    }
}
