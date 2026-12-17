package com.example.CampusPlacement.service;

import com.example.CampusPlacement.dto.ApplicationDto;
import com.example.CampusPlacement.dto.ApplicationRequest;
import com.example.CampusPlacement.dto.ApplicationStatusUpdateRequest;
import com.example.CampusPlacement.dto.EligibilityCheckResponse;
import com.example.CampusPlacement.entity.*;
import com.example.CampusPlacement.exception.BadRequestException;
import com.example.CampusPlacement.exception.ConflictException;
import com.example.CampusPlacement.exception.ResourceNotFoundException;
import com.example.CampusPlacement.repository.ApplicationRepository;
import com.example.CampusPlacement.repository.NotificationRepository;
import com.example.CampusPlacement.repository.PlacementDriveRepository;
import com.example.CampusPlacement.repository.StudentRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final StudentRepository studentRepository;
    private final PlacementDriveRepository driveRepository;
    private final NotificationRepository notificationRepository;
    private final EligibilityService eligibilityService;
    private final DtoMapper mapper;

    public ApplicationService(ApplicationRepository applicationRepository,
                              StudentRepository studentRepository,
                              PlacementDriveRepository driveRepository,
                              NotificationRepository notificationRepository,
                              EligibilityService eligibilityService,
                              DtoMapper mapper) {
        this.applicationRepository = applicationRepository;
        this.studentRepository = studentRepository;
        this.driveRepository = driveRepository;
        this.notificationRepository = notificationRepository;
        this.eligibilityService = eligibilityService;
        this.mapper = mapper;
    }

    @Transactional
    public ApplicationDto applyForDrive(ApplicationRequest request, String currentEmail, boolean isAdmin) {
        Student student;
        if (request.getStudentId() != null) {
            student = studentRepository.findById(request.getStudentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + request.getStudentId()));
            if (!isAdmin && !student.getUser().getEmail().equalsIgnoreCase(currentEmail)) {
                throw new AccessDeniedException("You can only submit applications for your own profile.");
            }
        } else {
            student = studentRepository.findByEmailIgnoreCase(currentEmail)
                    .orElseThrow(() -> new ResourceNotFoundException("Student profile not found for current user."));
        }

        PlacementDrive drive = driveRepository.findById(request.getDriveId())
                .orElseThrow(() -> new ResourceNotFoundException("Placement drive not found with ID: " + request.getDriveId()));

        if (applicationRepository.existsByStudentIdAndDriveId(student.getId(), drive.getId())) {
            throw new ConflictException("You have already applied for this placement drive.");
        }

        if (drive.getStatus() == DriveStatus.COMPLETED || drive.getStatus() == DriveStatus.CANCELLED) {
            throw new BadRequestException("Applications are closed because this drive is " + drive.getStatus().name() + ".");
        }

        if (drive.getApplicationDeadline() != null && LocalDate.now().isAfter(drive.getApplicationDeadline())) {
            throw new BadRequestException("The application deadline (" + drive.getApplicationDeadline() + ") has passed.");
        }

        EligibilityCheckResponse check = eligibilityService.evaluate(student, drive, null);
        if (!check.isEligible()) {
            throw new BadRequestException("Not eligible for this drive: " + check.getSummaryReason());
        }

        Application application = new Application();
        application.setStudent(student);
        application.setDrive(drive);
        application.setStatus(ApplicationStatus.APPLIED);
        application.setRemarks("Application submitted successfully.");
        application = applicationRepository.save(application);

        Notification notification = new Notification();
        notification.setTitle("Application Submitted: " + drive.getCompany().getName());
        notification.setMessage("Your application for " + drive.getJobRole() + " at " + drive.getCompany().getName() + " has been received.");
        notification.setType(NotificationType.STATUS);
        notification.setTargetRole("STUDENT");
        notification.setTargetUser(student.getUser());
        notification.setDrive(drive);
        notificationRepository.save(notification);

        return mapper.toApplicationDto(application);
    }

    @Transactional(readOnly = true)
    public List<ApplicationDto> getStudentApplications(Long studentId, String currentEmail, boolean isAdmin) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + studentId));
        if (!isAdmin && !student.getUser().getEmail().equalsIgnoreCase(currentEmail)) {
            throw new AccessDeniedException("You can only view your own applications.");
        }
        return applicationRepository.findByStudentIdOrderByAppliedAtDesc(studentId).stream()
                .map(mapper::toApplicationDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ApplicationDto> getAllApplications(Long driveId, String status) {
        List<Application> list = driveId != null
                ? applicationRepository.findByDriveIdOrderByAppliedAtDesc(driveId)
                : applicationRepository.findAllByOrderByAppliedAtDesc();

        return list.stream()
                .filter(a -> status == null || status.isBlank() || "ALL".equalsIgnoreCase(status)
                        || a.getStatus().name().equalsIgnoreCase(status.trim()))
                .map(mapper::toApplicationDto)
                .toList();
    }

    @Transactional
    public ApplicationDto updateApplicationStatus(Long id, ApplicationStatusUpdateRequest request) {
        Application application = applicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found with ID: " + id));

        ApplicationStatus newStatus;
        try {
            newStatus = ApplicationStatus.valueOf(request.getStatus().trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Invalid application status: " + request.getStatus());
        }

        application.setStatus(newStatus);
        if (request.getRemarks() != null) {
            application.setRemarks(request.getRemarks().trim());
        }
        application = applicationRepository.save(application);

        PlacementDrive drive = application.getDrive();
        Notification notification = new Notification();
        notification.setTitle("Application Status Updated: " + drive.getCompany().getName());
        notification.setMessage("Your status for " + drive.getJobRole() + " at " + drive.getCompany().getName()
                + " is now " + newStatus.name()
                + (application.getRemarks() != null && !application.getRemarks().isBlank() ? " (" + application.getRemarks() + ")" : "."));
        notification.setType(NotificationType.STATUS);
        notification.setTargetRole("STUDENT");
        notification.setTargetUser(application.getStudent().getUser());
        notification.setDrive(drive);
        notificationRepository.save(notification);

        return mapper.toApplicationDto(application);
    }
}
