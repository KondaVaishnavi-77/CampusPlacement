package com.example.CampusPlacement.controller;

import com.example.CampusPlacement.dto.StudentDashboardDto;
import com.example.CampusPlacement.dto.StudentDto;
import com.example.CampusPlacement.security.SecurityUtils;
import com.example.CampusPlacement.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<StudentDto>> getAllStudents(
            @RequestParam(required = false) String branch,
            @RequestParam(required = false) String search) {
        return ResponseEntity.ok(studentService.getAllStudents(branch, search));
    }

    @GetMapping("/{id}")
    public ResponseEntity<StudentDto> getStudentById(@PathVariable Long id, Authentication auth) {
        return ResponseEntity.ok(studentService.getStudentById(id, auth.getName(), SecurityUtils.isAdmin(auth)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<StudentDto> updateStudent(
            @PathVariable Long id,
            @Valid @RequestBody StudentDto dto,
            Authentication auth) {
        return ResponseEntity.ok(studentService.updateStudent(id, dto, auth.getName(), SecurityUtils.isAdmin(auth)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, String>> deleteStudent(@PathVariable Long id) {
        studentService.deleteStudent(id);
        return ResponseEntity.ok(Map.of("message", "Student deleted successfully"));
    }

    @PostMapping(value = "/{id}/resume", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<StudentDto> uploadResume(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file,
            Authentication auth) {
        return ResponseEntity.ok(studentService.uploadResume(id, file, auth.getName(), SecurityUtils.isAdmin(auth)));
    }

    @GetMapping("/{id}/resume")
    public ResponseEntity<Resource> downloadResume(@PathVariable Long id, Authentication auth) {
        StudentService.ResumeDownload download =
                studentService.downloadResume(id, auth.getName(), SecurityUtils.isAdmin(auth));

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(download.contentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + download.filename().replace("\"", "") + "\"")
                .body(download.resource());
    }

    @GetMapping("/{id}/dashboard")
    public ResponseEntity<StudentDashboardDto> getDashboard(@PathVariable Long id, Authentication auth) {
        return ResponseEntity.ok(studentService.getStudentDashboard(id, auth.getName(), SecurityUtils.isAdmin(auth)));
    }
}
