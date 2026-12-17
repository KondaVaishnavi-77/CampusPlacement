package com.example.CampusPlacement.controller;

import com.example.CampusPlacement.dto.ApplicationDto;
import com.example.CampusPlacement.dto.ApplicationRequest;
import com.example.CampusPlacement.dto.ApplicationStatusUpdateRequest;
import com.example.CampusPlacement.security.SecurityUtils;
import com.example.CampusPlacement.service.ApplicationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/applications")
public class ApplicationController {

    private final ApplicationService applicationService;

    public ApplicationController(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    @PostMapping
    public ResponseEntity<ApplicationDto> apply(
            @Valid @RequestBody ApplicationRequest request,
            Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(applicationService.applyForDrive(request, auth.getName(), SecurityUtils.isAdmin(auth)));
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<ApplicationDto>> getStudentApplications(
            @PathVariable Long studentId,
            Authentication auth) {
        return ResponseEntity.ok(
                applicationService.getStudentApplications(studentId, auth.getName(), SecurityUtils.isAdmin(auth)));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<ApplicationDto>> getAllApplications(
            @RequestParam(required = false) Long driveId,
            @RequestParam(required = false) String status) {
        return ResponseEntity.ok(applicationService.getAllApplications(driveId, status));
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApplicationDto> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody ApplicationStatusUpdateRequest request) {
        return ResponseEntity.ok(applicationService.updateApplicationStatus(id, request));
    }
}
