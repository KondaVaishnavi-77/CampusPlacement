package com.example.CampusPlacement.dto;

import jakarta.validation.constraints.NotNull;

public class ApplicationRequest {

    private Long studentId;

    @NotNull(message = "Drive ID is required")
    private Long driveId;

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public Long getDriveId() { return driveId; }
    public void setDriveId(Long driveId) { this.driveId = driveId; }
}
