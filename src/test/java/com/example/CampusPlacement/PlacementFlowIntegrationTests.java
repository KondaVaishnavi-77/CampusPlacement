package com.example.CampusPlacement;

import com.example.CampusPlacement.dto.*;
import com.example.CampusPlacement.entity.Role;
import com.example.CampusPlacement.exception.BadRequestException;
import com.example.CampusPlacement.exception.ConflictException;
import com.example.CampusPlacement.service.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class PlacementFlowIntegrationTests {

    @Autowired private AuthService authService;
    @Autowired private PlacementDriveService driveService;
    @Autowired private EligibilityService eligibilityService;
    @Autowired private ApplicationService applicationService;
    @Autowired private NotificationService notificationService;
    @Autowired private ReportService reportService;

    @Test
    void fullStudentAndAdminWorkflowSucceeds() {
        // 1. Seeded admin login
        LoginRequest adminLogin = new LoginRequest();
        adminLogin.setEmail("admin@campus.edu");
        adminLogin.setPassword("Password@123");
        AuthResponse adminAuth = authService.login(adminLogin);
        assertEquals(Role.ADMIN.name(), adminAuth.getRole());
        assertNotNull(adminAuth.getToken());

        // 2. Register new eligible CSE student
        RegisterRequest reg = new RegisterRequest();
        reg.setName("Kavya Menon");
        reg.setRollNumber("22CSE999");
        reg.setEmail("kavya.menon@campus.edu");
        reg.setPassword("Secure@123");
        reg.setPhone("9899988877");
        reg.setBranch("CSE");
        reg.setCgpa(new BigDecimal("8.75"));
        reg.setBacklogs(0);
        reg.setGraduationYear(2027);
        reg.setSkills("Java, Spring Boot, MySQL");

        AuthResponse studentAuth = authService.registerStudent(reg);
        assertEquals(Role.STUDENT.name(), studentAuth.getRole());
        assertNotNull(studentAuth.getStudentId());

        // 3. Find Apex Cloud Systems upcoming drive
        List<DriveDto> upcomingDrives = driveService.getAllDrives("UPCOMING", null);
        assertFalse(upcomingDrives.isEmpty());
        DriveDto targetDrive = upcomingDrives.get(0);

        // 4. Verify eligibility
        EligibilityCheckResponse check = eligibilityService.checkEligibility(studentAuth.getStudentId(), targetDrive.getId());
        assertTrue(check.isEligible());
        assertTrue(check.isCanApply());

        // 5. Apply for eligible drive
        ApplicationRequest appReq = new ApplicationRequest();
        appReq.setStudentId(studentAuth.getStudentId());
        appReq.setDriveId(targetDrive.getId());
        ApplicationDto createdApp = applicationService.applyForDrive(appReq, studentAuth.getEmail(), false);
        assertEquals("APPLIED", createdApp.getStatus());

        // 6. Prevent duplicate application
        assertThrows(ConflictException.class, () ->
                applicationService.applyForDrive(appReq, studentAuth.getEmail(), false));

        // 7. Admin updates application status -> SHORTLISTED
        ApplicationStatusUpdateRequest statusUpdate = new ApplicationStatusUpdateRequest();
        statusUpdate.setStatus("SHORTLISTED");
        statusUpdate.setRemarks("Invited for technical test.");
        ApplicationDto updatedApp = applicationService.updateApplicationStatus(createdApp.getId(), statusUpdate);
        assertEquals("SHORTLISTED", updatedApp.getStatus());

        // 8. Student sees status notification
        List<NotificationDto> notifications = notificationService.getNotificationsForUser(studentAuth.getEmail(), false);
        assertTrue(notifications.stream().anyMatch(n -> n.getTitle().contains("Application Status Updated")));

        // 9. Admin report reflects counts
        AdminReportDto report = reportService.getAdminReport();
        assertTrue(report.getTotalStudents() >= 5);
        assertTrue(report.getTotalApplications() >= 3);
    }

    @Test
    void ineligibleStudentCannotApplyForDrive() {
        LoginRequest login = new LoginRequest();
        login.setEmail("rohan.verma@campus.edu"); // ME, 6.40 CGPA, 1 backlog
        login.setPassword("Password@123");
        AuthResponse rohanAuth = authService.login(login);

        DriveDto apexDrive = driveService.getAllDrives("UPCOMING", null).stream()
                .filter(d -> d.getCompanyName().contains("Apex"))
                .findFirst()
                .orElseThrow();

        ApplicationRequest req = new ApplicationRequest();
        req.setStudentId(rohanAuth.getStudentId());
        req.setDriveId(apexDrive.getId());

        assertThrows(BadRequestException.class, () ->
                applicationService.applyForDrive(req, rohanAuth.getEmail(), false));
    }
}
