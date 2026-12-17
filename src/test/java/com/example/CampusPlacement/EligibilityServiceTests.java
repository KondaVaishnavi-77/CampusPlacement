package com.example.CampusPlacement;

import com.example.CampusPlacement.dto.EligibilityCheckResponse;
import com.example.CampusPlacement.entity.*;
import com.example.CampusPlacement.service.EligibilityService;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class EligibilityServiceTests {

    private final EligibilityService eligibilityService = new EligibilityService(null, null, null);

    @Test
    void studentMeetingAllCriteriaIsEligible() {
        Student student = buildStudent("CSE", "8.20", 0, 2027);
        PlacementDrive drive = buildDrive("7.00", "CSE,IT,ECE", 0, 2027);

        EligibilityCheckResponse result = eligibilityService.evaluate(student, drive, null);

        assertTrue(result.isEligible());
        assertEquals("ELIGIBLE", result.getStatus());
        assertTrue(result.getReasons().isEmpty());
        assertTrue(result.isCgpaMet());
        assertTrue(result.isBranchMet());
        assertTrue(result.isBacklogsMet());
        assertTrue(result.isGraduationYearMet());
        assertTrue(result.isCanApply());
    }

    @Test
    void studentFailingMultipleCriteriaReceivesExactReasons() {
        Student student = buildStudent("ME", "6.40", 2, 2026);
        PlacementDrive drive = buildDrive("7.50", "CSE,IT,ECE", 0, 2027);

        EligibilityCheckResponse result = eligibilityService.evaluate(student, drive, null);

        assertFalse(result.isEligible());
        assertEquals("NOT ELIGIBLE", result.getStatus());
        assertEquals(4, result.getReasons().size());
        assertFalse(result.isCanApply());
        assertTrue(result.getSummaryReason().contains("CGPA"));
        assertTrue(result.getSummaryReason().contains("Branch"));
        assertTrue(result.getSummaryReason().contains("backlogs"));
        assertTrue(result.getSummaryReason().contains("Graduation year"));
    }

    private Student buildStudent(String branch, String cgpa, int backlogs, int gradYear) {
        Student s = new Student();
        s.setId(1L);
        s.setName("Test Student");
        s.setRollNumber("22CSE001");
        s.setBranch(branch);
        s.setCgpa(new BigDecimal(cgpa));
        s.setBacklogs(backlogs);
        s.setGraduationYear(gradYear);
        return s;
    }

    private PlacementDrive buildDrive(String minCgpa, String branches, int maxBacklogs, Integer gradYear) {
        Company company = new Company();
        company.setId(1L);
        company.setName("Test Corp");

        PlacementDrive drive = new PlacementDrive();
        drive.setId(10L);
        drive.setCompany(company);
        drive.setJobRole("SDE");
        drive.setPackageLpa(new BigDecimal("10.00"));
        drive.setStatus(DriveStatus.UPCOMING);
        drive.setDriveDate(LocalDate.now().plusDays(10));
        drive.setApplicationDeadline(LocalDate.now().plusDays(5));

        EligibilityCriteria criteria = new EligibilityCriteria();
        criteria.setMinCgpa(new BigDecimal(minCgpa));
        criteria.setEligibleBranches(branches);
        criteria.setMaxBacklogs(maxBacklogs);
        criteria.setGraduationYear(gradYear);
        drive.setEligibilityCriteria(criteria);
        return drive;
    }
}
