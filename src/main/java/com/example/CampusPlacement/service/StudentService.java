package com.example.CampusPlacement.service;

import com.example.CampusPlacement.dto.*;
import com.example.CampusPlacement.entity.*;
import com.example.CampusPlacement.exception.BadRequestException;
import com.example.CampusPlacement.exception.ConflictException;
import com.example.CampusPlacement.exception.ResourceNotFoundException;
import com.example.CampusPlacement.repository.ApplicationRepository;
import com.example.CampusPlacement.repository.NotificationRepository;
import com.example.CampusPlacement.repository.StudentRepository;
import com.example.CampusPlacement.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;

@Service
public class StudentService {

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("pdf", "doc", "docx");
    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "application/pdf",
            "application/msword",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
    );
    private static final long MAX_FILE_SIZE = 5L * 1024 * 1024; // 5MB

    private final StudentRepository studentRepository;
    private final UserRepository userRepository;
    private final ApplicationRepository applicationRepository;
    private final NotificationRepository notificationRepository;
    private final EligibilityService eligibilityService;
    private final DtoMapper mapper;
    private final Path uploadRoot;

    public StudentService(StudentRepository studentRepository,
                          UserRepository userRepository,
                          ApplicationRepository applicationRepository,
                          NotificationRepository notificationRepository,
                          EligibilityService eligibilityService,
                          DtoMapper mapper,
                          @Value("${app.upload.dir:./uploads/resumes}") String uploadDir) {
        this.studentRepository = studentRepository;
        this.userRepository = userRepository;
        this.applicationRepository = applicationRepository;
        this.notificationRepository = notificationRepository;
        this.eligibilityService = eligibilityService;
        this.mapper = mapper;
        this.uploadRoot = Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    @Transactional(readOnly = true)
    public List<StudentDto> getAllStudents(String branch, String search) {
        List<Student> students = studentRepository.findAll();
        return students.stream()
                .filter(s -> branch == null || branch.isBlank() || "ALL".equalsIgnoreCase(branch)
                        || s.getBranch().equalsIgnoreCase(branch.trim()))
                .filter(s -> {
                    if (search == null || search.isBlank()) return true;
                    String q = search.trim().toLowerCase();
                    return s.getName().toLowerCase().contains(q)
                            || s.getRollNumber().toLowerCase().contains(q)
                            || s.getEmail().toLowerCase().contains(q)
                            || (s.getSkills() != null && s.getSkills().toLowerCase().contains(q));
                })
                .sorted(Comparator.comparing(Student::getName))
                .map(mapper::toStudentDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public StudentDto getStudentById(Long id, String currentEmail, boolean isAdmin) {
        Student student = findAndAuthorize(id, currentEmail, isAdmin);
        return mapper.toStudentDto(student);
    }

    @Transactional
    public StudentDto updateStudent(Long id, StudentDto dto, String currentEmail, boolean isAdmin) {
        Student student = findAndAuthorize(id, currentEmail, isAdmin);

        String normalizedRoll = dto.getRollNumber().trim().toUpperCase();
        if (!student.getRollNumber().equalsIgnoreCase(normalizedRoll)
                && studentRepository.existsByRollNumberIgnoreCase(normalizedRoll)) {
            throw new ConflictException("Roll number " + normalizedRoll + " is already assigned to another student.");
        }

        String normalizedEmail = dto.getEmail().trim().toLowerCase();
        if (!student.getEmail().equalsIgnoreCase(normalizedEmail)
                && (userRepository.existsByEmailIgnoreCase(normalizedEmail)
                || studentRepository.existsByEmailIgnoreCase(normalizedEmail))) {
            throw new ConflictException("Email " + normalizedEmail + " is already in use.");
        }

        student.setName(dto.getName().trim());
        student.setRollNumber(normalizedRoll);
        student.setEmail(normalizedEmail);
        student.setPhone(dto.getPhone().trim());
        student.setBranch(dto.getBranch().trim().toUpperCase());
        student.setCgpa(dto.getCgpa());
        student.setBacklogs(dto.getBacklogs());
        student.setGraduationYear(dto.getGraduationYear());
        student.setSkills(dto.getSkills() != null ? dto.getSkills().trim() : "");

        User user = student.getUser();
        user.setEmail(normalizedEmail);
        userRepository.save(user);

        return mapper.toStudentDto(studentRepository.save(student));
    }

    @Transactional
    public void deleteStudent(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + id));
        deleteResumeFileQuietly(student.getResumePath());
        User user = student.getUser();
        studentRepository.delete(student);
        userRepository.delete(user);
    }

    @Transactional
    public StudentDto uploadResume(Long id, MultipartFile file, String currentEmail, boolean isAdmin) {
        Student student = findAndAuthorize(id, currentEmail, isAdmin);

        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Please select a resume file to upload.");
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new BadRequestException("Resume file size must not exceed 5MB.");
        }

        String originalName = file.getOriginalFilename() != null
                ? Paths.get(file.getOriginalFilename()).getFileName().toString()
                : "resume.pdf";
        String ext = getExtension(originalName);
        if (!ALLOWED_EXTENSIONS.contains(ext)) {
            throw new BadRequestException("Only PDF, DOC, and DOCX resume files are allowed.");
        }

        String contentType = file.getContentType();
        if (contentType != null && !ALLOWED_CONTENT_TYPES.contains(contentType.toLowerCase())
                && !"application/octet-stream".equalsIgnoreCase(contentType)) {
            throw new BadRequestException("Unsupported resume file type: " + contentType);
        }

        try {
            Files.createDirectories(uploadRoot);
            String storedFileName = "student_" + student.getId() + "_" + UUID.randomUUID() + "." + ext;
            Path targetPath = uploadRoot.resolve(storedFileName).normalize();
            if (!targetPath.startsWith(uploadRoot)) {
                throw new BadRequestException("Invalid resume file path.");
            }
            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);

            deleteResumeFileQuietly(student.getResumePath());
            student.setResumePath(storedFileName);
            student.setResumeOriginalName(originalName);
            return mapper.toStudentDto(studentRepository.save(student));
        } catch (IOException e) {
            throw new BadRequestException("Failed to store resume file: " + e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public ResumeDownload downloadResume(Long id, String currentEmail, boolean isAdmin) {
        Student student = findAndAuthorize(id, currentEmail, isAdmin);
        if (student.getResumePath() == null || student.getResumePath().isBlank()) {
            throw new ResourceNotFoundException("No resume uploaded for this student.");
        }

        try {
            Path filePath = uploadRoot.resolve(student.getResumePath()).normalize();
            if (!filePath.startsWith(uploadRoot) || !Files.exists(filePath)) {
                throw new ResourceNotFoundException("Resume file not found on server.");
            }
            Resource resource = new UrlResource(filePath.toUri());
            String filename = student.getResumeOriginalName() != null
                    ? student.getResumeOriginalName()
                    : student.getResumePath();
            String contentType = Files.probeContentType(filePath);
            return new ResumeDownload(resource, filename, contentType != null ? contentType : "application/pdf");
        } catch (IOException e) {
            throw new ResourceNotFoundException("Could not read resume file.");
        }
    }

    @Transactional(readOnly = true)
    public StudentDashboardDto getStudentDashboard(Long studentId, String currentEmail, boolean isAdmin) {
        Student student = findAndAuthorize(studentId, currentEmail, isAdmin);
        List<EligibilityCheckResponse> allChecks = eligibilityService.checkAllDrivesForStudent(studentId);
        List<ApplicationDto> applications = applicationRepository.findByStudentIdOrderByAppliedAtDesc(studentId)
                .stream().map(mapper::toApplicationDto).toList();
        List<NotificationDto> notifications = notificationRepository
                .findVisibleForUser(student.getUser().getId(), Role.STUDENT.name())
                .stream().limit(6).map(mapper::toNotificationDto).toList();

        long eligibleCount = allChecks.stream().filter(EligibilityCheckResponse::isEligible).count();
        long nonEligibleCount = allChecks.size() - eligibleCount;
        long shortlistedPlus = applications.stream()
                .filter(a -> Set.of("SHORTLISTED", "ASSESSMENT", "INTERVIEW", "SELECTED").contains(a.getStatus()))
                .count();
        long selectedCount = applications.stream()
                .filter(a -> "SELECTED".equals(a.getStatus()))
                .count();

        List<EligibilityCheckResponse> upcoming = allChecks.stream()
                .filter(c -> "UPCOMING".equals(c.getDriveStatus()) || "ONGOING".equals(c.getDriveStatus()))
                .limit(6)
                .toList();

        StudentDashboardDto dashboard = new StudentDashboardDto();
        dashboard.setStudent(mapper.toStudentDto(student));
        dashboard.setTotalDrives(allChecks.size());
        dashboard.setEligibleDrives(eligibleCount);
        dashboard.setNonEligibleDrives(nonEligibleCount);
        dashboard.setAppliedCount(applications.size());
        dashboard.setShortlistedOrFurtherCount(shortlistedPlus);
        dashboard.setSelectedCount(selectedCount);
        dashboard.setUpcomingDrives(upcoming);
        dashboard.setRecentApplications(applications.stream().limit(5).toList());
        dashboard.setRecentNotifications(notifications);
        return dashboard;
    }

    public Student findAndAuthorize(Long studentId, String currentEmail, boolean isAdmin) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + studentId));
        if (!isAdmin && !student.getUser().getEmail().equalsIgnoreCase(currentEmail)) {
            throw new AccessDeniedException("You can only access your own student profile.");
        }
        return student;
    }

    private String getExtension(String filename) {
        int idx = filename.lastIndexOf('.');
        if (idx < 0 || idx == filename.length() - 1) return "";
        return filename.substring(idx + 1).toLowerCase(Locale.ROOT);
    }

    private void deleteResumeFileQuietly(String resumePath) {
        if (resumePath == null || resumePath.isBlank()) return;
        try {
            Path oldPath = uploadRoot.resolve(resumePath).normalize();
            if (oldPath.startsWith(uploadRoot)) {
                Files.deleteIfExists(oldPath);
            }
        } catch (IOException ignored) {
        }
    }

    public record ResumeDownload(Resource resource, String filename, String contentType) {}
}
