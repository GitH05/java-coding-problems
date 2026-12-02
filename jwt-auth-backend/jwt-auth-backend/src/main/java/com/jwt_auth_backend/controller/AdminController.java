package com.jwt_auth_backend.controller;

import com.jwt_auth_backend.dto.AdminUserResponse;
import com.jwt_auth_backend.dto.AuditLogResponse;
import com.jwt_auth_backend.entity.User;
import com.jwt_auth_backend.entity.AuditLog;
import com.jwt_auth_backend.repository.UserRepository;
import com.jwt_auth_backend.repository.AuditLogRepository;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final UserRepository userRepository;
    private final AuditLogRepository auditLogRepository;

    public AdminController(
            UserRepository userRepository,
            AuditLogRepository auditLogRepository
    ) {
        this.userRepository = userRepository;
        this.auditLogRepository = auditLogRepository;
    }

    @GetMapping("/users")
    public List<AdminUserResponse> getAllUsers() {

        return userRepository.findAll()
                .stream()
                .map(user -> new AdminUserResponse(
                        user.getId(),
                        user.getName(),
                        user.getEmail(),
                        user.getRole(),
                        user.getCreatedAt()
                ))
                .toList();
    }

    @GetMapping("/audit-logs")
    public List<AuditLogResponse> getAllAuditLogs() {

        return auditLogRepository.findAllByOrderByEventTimeDesc()
                .stream()
                .map(log -> new AuditLogResponse(
                        log.getId(),
                        log.getUserId(),
                        log.getName(),
                        log.getEmail(),
                        log.getAction(),
                        log.getIpAddress(),
                        log.getEventTime()
                ))
                .toList();
    }
}