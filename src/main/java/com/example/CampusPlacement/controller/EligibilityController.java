package com.example.CampusPlacement.controller;

import com.example.CampusPlacement.dto.EligibilityCheckResponse;
import com.example.CampusPlacement.security.SecurityUtils;
import com.example.CampusPlacement.service.EligibilityService;
import com.example.CampusPlacement.service.StudentService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/eligibility")
public class EligibilityController {

    private final EligibilityService eligibilityService;
    private final StudentService studentService;

    public EligibilityController(EligibilityService eligibilityService, StudentService studentService) {
        this.eligibilityService = eligibilityService;
        this.studentService = studentService;
    }

    @GetMapping("/check/{studentId}/{driveId}")
    public ResponseEntity<EligibilityCheckResponse> checkEligibility(
            @PathVariable Long studentId,
            @PathVariable Long driveId,
            Authentication auth) {
        studentService.findAndAuthorize(studentId, auth.getName(), SecurityUtils.isAdmin(auth));
        return ResponseEntity.ok(eligibilityService.checkEligibility(studentId, driveId));
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<EligibilityCheckResponse>> checkAllForStudent(
            @PathVariable Long studentId,
            Authentication auth) {
        studentService.findAndAuthorize(studentId, auth.getName(), SecurityUtils.isAdmin(auth));
        return ResponseEntity.ok(eligibilityService.checkAllDrivesForStudent(studentId));
    }

    @GetMapping("/drive/{driveId}/students")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<EligibilityCheckResponse>> checkAllStudentsForDrive(@PathVariable Long driveId) {
        return ResponseEntity.ok(eligibilityService.checkAllStudentsForDrive(driveId));
    }
}
