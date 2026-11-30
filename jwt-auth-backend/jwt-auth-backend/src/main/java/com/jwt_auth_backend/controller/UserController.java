
package com.jwt_auth_backend.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @GetMapping("/profile")
    public Map<String, String> getProfile(
            Authentication authentication) {

        Map<String, String> response = new HashMap<>();

        response.put("message", "Welcome! You are authenticated.");
        response.put("email", authentication.getName());

        return response;
    }
}
