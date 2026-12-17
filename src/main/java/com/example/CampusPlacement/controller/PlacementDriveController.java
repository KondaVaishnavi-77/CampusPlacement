package com.example.CampusPlacement.controller;

import com.example.CampusPlacement.dto.DriveDto;
import com.example.CampusPlacement.service.PlacementDriveService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/drives")
public class PlacementDriveController {

    private final PlacementDriveService driveService;

    public PlacementDriveController(PlacementDriveService driveService) {
        this.driveService = driveService;
    }

    @GetMapping
    public ResponseEntity<List<DriveDto>> getAllDrives(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long companyId) {
        return ResponseEntity.ok(driveService.getAllDrives(status, companyId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<DriveDto> getDriveById(@PathVariable Long id) {
        return ResponseEntity.ok(driveService.getDriveById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<DriveDto> createDrive(@Valid @RequestBody DriveDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(driveService.createDrive(dto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<DriveDto> updateDrive(@PathVariable Long id, @Valid @RequestBody DriveDto dto) {
        return ResponseEntity.ok(driveService.updateDrive(id, dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, String>> deleteDrive(@PathVariable Long id) {
        driveService.deleteDrive(id);
        return ResponseEntity.ok(Map.of("message", "Placement drive deleted successfully"));
    }
}
