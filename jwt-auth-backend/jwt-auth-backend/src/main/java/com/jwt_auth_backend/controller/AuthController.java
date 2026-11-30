
package com.jwt_auth_backend.controller;

import com.jwt_auth_backend.dto.RegisterRequest;
import com.jwt_auth_backend.dto.LoginRequest;
import com.jwt_auth_backend.dto.AuthResponse;
import com.jwt_auth_backend.service.AuthService;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:4200")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // REGISTER
    @PostMapping("/register")
    public String register(
            @RequestBody RegisterRequest request,
            HttpServletRequest httpRequest) {

        String ipAddress = httpRequest.getRemoteAddr();

        return authService.register(request, ipAddress);
    }

    // LOGIN
    @PostMapping("/login")
    public AuthResponse login(
            @RequestBody LoginRequest request,
            HttpServletRequest httpRequest) {

        String ipAddress = httpRequest.getRemoteAddr();

        return authService.login(request, ipAddress);
    }
}
