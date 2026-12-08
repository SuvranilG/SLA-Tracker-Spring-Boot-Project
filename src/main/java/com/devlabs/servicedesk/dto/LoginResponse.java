package com.devlabs.servicedesk.dto;

public class LoginResponse {

    private Long id;
    private String username;
    private String displayName;
    private String role;
    private String message;

    public LoginResponse(
            Long id,
            String username,
            String displayName,
            String role,
            String message) {

        this.id = id;
        this.username = username;
        this.displayName = displayName;
        this.role = role;
        this.message = message;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getRole() {
        return role;
    }

    public String getMessage() {
        return message;
    }
}