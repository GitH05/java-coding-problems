
package com.jwt_auth_backend.service;

import com.jwt_auth_backend.dto.RegisterRequest;
import com.jwt_auth_backend.dto.LoginRequest;
import com.jwt_auth_backend.dto.AuthResponse;
import com.jwt_auth_backend.entity.User;
import com.jwt_auth_backend.entity.AuditLog;
import com.jwt_auth_backend.repository.UserRepository;
import com.jwt_auth_backend.repository.AuditLogRepository;
import com.jwt_auth_backend.security.JwtService;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final AuditLogRepository auditLogRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            AuditLogRepository auditLogRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {

        this.userRepository = userRepository;
        this.auditLogRepository = auditLogRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    // REGISTER USER
    public String register(RegisterRequest request, String ipAddress) {

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole("USER");

        User savedUser = userRepository.save(user);

        AuditLog auditLog = new AuditLog();
        auditLog.setUserId(savedUser.getId());
        auditLog.setName(savedUser.getName());
        auditLog.setEmail(savedUser.getEmail());
        auditLog.setAction("REGISTER");
        auditLog.setIpAddress(ipAddress);

        auditLogRepository.save(auditLog);

        return "User registered successfully";
    }

    // LOGIN USER - SUCCESS AND FAILURE AUDITING
    public AuthResponse login(LoginRequest request, String ipAddress) {

        User user = userRepository.findByEmail(request.getEmail())
                .orElse(null);

        // USER DOES NOT EXIST
        if (user == null) {

            AuditLog auditLog = new AuditLog();
            auditLog.setEmail(request.getEmail());
            auditLog.setAction("LOGIN_FAILED");
            auditLog.setIpAddress(ipAddress);

            auditLogRepository.save(auditLog);

            throw new RuntimeException("Invalid email or password");
        }

        // CHECK PASSWORD
        boolean passwordMatches = passwordEncoder.matches(
                request.getPassword(),
                user.getPassword()
        );

        // WRONG PASSWORD
        if (!passwordMatches) {

            AuditLog auditLog = new AuditLog();
            auditLog.setUserId(user.getId());
            auditLog.setName(user.getName());
            auditLog.setEmail(user.getEmail());
            auditLog.setAction("LOGIN_FAILED");
            auditLog.setIpAddress(ipAddress);

            auditLogRepository.save(auditLog);

            throw new RuntimeException("Invalid email or password");
        }

        // SUCCESSFUL LOGIN
        String token = jwtService.generateToken(user.getEmail());

        AuditLog auditLog = new AuditLog();
        auditLog.setUserId(user.getId());
        auditLog.setName(user.getName());
        auditLog.setEmail(user.getEmail());
        auditLog.setAction("LOGIN");
        auditLog.setIpAddress(ipAddress);

        auditLogRepository.save(auditLog);

        return new AuthResponse(token);
    }
}
