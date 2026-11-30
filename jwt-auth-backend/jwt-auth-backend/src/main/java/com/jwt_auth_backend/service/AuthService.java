
package com.jwt_auth_backend.service;

import com.jwt_auth_backend.dto.RegisterRequest;
import com.jwt_auth_backend.dto.LoginRequest;
import com.jwt_auth_backend.dto.AuthResponse;
import com.jwt_auth_backend.entity.User;
import com.jwt_auth_backend.entity.AuditLog;
import com.jwt_auth_backend.repository.UserRepository;
import com.jwt_auth_backend.repository.AuditLogRepository;
import com.jwt_auth_backend.security.JwtService;

import jakarta.servlet.http.HttpServletRequest;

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
    public String register(
            RegisterRequest request,
            HttpServletRequest httpRequest) {

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        User user = new User();

        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        User savedUser = userRepository.save(user);

        // Save registration audit
        AuditLog auditLog = new AuditLog();

        auditLog.setUserId(savedUser.getId());
        auditLog.setName(savedUser.getName());
        auditLog.setEmail(savedUser.getEmail());
        auditLog.setAction("REGISTER");
        auditLog.setIpAddress(httpRequest.getRemoteAddr());

        auditLogRepository.save(auditLog);

        return "User registered successfully";
    }

    // LOGIN USER
    public AuthResponse login(
            LoginRequest request,
            HttpServletRequest httpRequest) {

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() ->
                        new RuntimeException("Invalid email or password"));

        boolean passwordMatches = passwordEncoder.matches(
                request.getPassword(),
                user.getPassword()
        );

        if (!passwordMatches) {
            throw new RuntimeException("Invalid email or password");
        }

        // Generate JWT token
        String token = jwtService.generateToken(user.getEmail());

        // Save login audit
        AuditLog auditLog = new AuditLog();

        auditLog.setUserId(user.getId());
        auditLog.setName(user.getName());
        auditLog.setEmail(user.getEmail());
        auditLog.setAction("LOGIN");
        auditLog.setIpAddress(httpRequest.getRemoteAddr());

        auditLogRepository.save(auditLog);

        return new AuthResponse(token);
    }
}
