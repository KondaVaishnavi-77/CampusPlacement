package com.example.CampusPlacement.dto;

public class AuthResponse {
    private String token;
    private String role;
    private Long userId;
    private Long studentId;
    private Long adminId;
    private String name;
    private String email;
    private String message;

    public AuthResponse() {}

    public AuthResponse(String token, String role, Long userId, Long studentId, Long adminId, String name, String email, String message) {
        this.token = token;
        this.role = role;
        this.userId = userId;
        this.studentId = studentId;
        this.adminId = adminId;
        this.name = name;
        this.email = email;
        this.message = message;
    }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public Long getAdminId() { return adminId; }
    public void setAdminId(Long adminId) { this.adminId = adminId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
