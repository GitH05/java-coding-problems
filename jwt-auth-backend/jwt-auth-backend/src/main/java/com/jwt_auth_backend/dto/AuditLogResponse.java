package com.jwt_auth_backend.dto;

import java.time.LocalDateTime;

public class AuditLogResponse {

    private Long id;
    private Long userId;
    private String name;
    private String email;
    private String action;
    private String ipAddress;
    private LocalDateTime eventTime;

    public AuditLogResponse(
            Long id,
            Long userId,
            String name,
            String email,
            String action,
            String ipAddress,
            LocalDateTime eventTime
    ) {
        this.id = id;
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.action = action;
        this.ipAddress = ipAddress;
        this.eventTime = eventTime;
    }

    public Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getAction() {
        return action;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public LocalDateTime getEventTime() {
        return eventTime;
    }
}