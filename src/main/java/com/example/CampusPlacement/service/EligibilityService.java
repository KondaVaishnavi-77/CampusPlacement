package com.example.CampusPlacement.service;

import com.example.CampusPlacement.dto.EligibilityCheckResponse;
import com.example.CampusPlacement.entity.*;
import com.example.CampusPlacement.exception.ResourceNotFoundException;
import com.example.CampusPlacement.repository.ApplicationRepository;
import com.example.CampusPlacement.repository.PlacementDriveRepository;
import com.example.CampusPlacement.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Service
public class EligibilityService {

    private final StudentRepository studentRepository;
    private final PlacementDriveRepository driveRepository;
    private final ApplicationRepository applicationRepository;

    public EligibilityService(StudentRepository studentRepository,
                              PlacementDriveRepository driveRepository,
                              ApplicationRepository applicationRepository) {
        this.studentRepository = studentRepository;
        this.driveRepository = driveRepository;
        this.applicationRepository = applicationRepository;
    }

    @Transactional(readOnly = true)
    public EligibilityCheckResponse checkEligibility(Long studentId, Long driveId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + studentId));
        PlacementDrive drive = driveRepository.findById(driveId)
                .orElseThrow(() -> new ResourceNotFoundException("Placement drive not found with ID: " + driveId));

        Optional<Application> existingApplication = applicationRepository.findByStudentIdAndDriveId(studentId, driveId);
        return evaluate(student, drive, existingApplication.orElse(null));
    }

    @Transactional(readOnly = true)
    public List<EligibilityCheckResponse> checkAllDrivesForStudent(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + studentId));
        List<PlacementDrive> drives = driveRepository.findAllByOrderByDriveDateAsc();
        Map<Long, Application> applicationMap = new HashMap<>();
        for (Application app : applicationRepository.findByStudentIdOrderByAppliedAtDesc(studentId)) {
            applicationMap.put(app.getDrive().getId(), app);
        }

        List<EligibilityCheckResponse> results = new ArrayList<>();
        for (PlacementDrive drive : drives) {
            results.add(evaluate(student, drive, applicationMap.get(drive.getId())));
        }
        return results;
    }

    @Transactional(readOnly = true)
    public List<EligibilityCheckResponse> checkAllStudentsForDrive(Long driveId) {
        PlacementDrive drive = driveRepository.findById(driveId)
                .orElseThrow(() -> new ResourceNotFoundException("Placement drive not found with ID: " + driveId));
        List<Student> students = studentRepository.findAll();
        Map<Long, Application> applicationMap = new HashMap<>();
        for (Application app : applicationRepository.findByDriveIdOrderByAppliedAtDesc(driveId)) {
            applicationMap.put(app.getStudent().getId(), app);
        }

        List<EligibilityCheckResponse> results = new ArrayList<>();
        for (Student student : students) {
            results.add(evaluate(student, drive, applicationMap.get(student.getId())));
        }
        return results;
    }

    public EligibilityCheckResponse evaluate(Student student, PlacementDrive drive, Application existingApplication) {
        EligibilityCheckResponse res = new EligibilityCheckResponse();

        res.setStudentId(student.getId());
        res.setStudentName(student.getName());
        res.setRollNumber(student.getRollNumber());
        res.setStudentBranch(student.getBranch());
        res.setStudentCgpa(student.getCgpa());
        res.setStudentBacklogs(student.getBacklogs());
        res.setStudentGraduationYear(student.getGraduationYear());

        res.setDriveId(drive.getId());
        res.setCompanyName(drive.getCompany().getName());
        res.setCompanyLogoUrl(drive.getCompany().getLogoUrl());
        res.setJobRole(drive.getJobRole());
        res.setPackageLpa(drive.getPackageLpa());
        res.setDriveDate(drive.getDriveDate());
        res.setApplicationDeadline(drive.getApplicationDeadline());
        res.setDriveStatus(drive.getStatus().name());

        EligibilityCriteria criteria = drive.getEligibilityCriteria();
        BigDecimal minCgpa = criteria != null && criteria.getMinCgpa() != null ? criteria.getMinCgpa() : BigDecimal.ZERO;
        String eligibleBranches = criteria != null && criteria.getEligibleBranches() != null ? criteria.getEligibleBranches() : "ALL";
        int maxBacklogs = criteria != null && criteria.getMaxBacklogs() != null ? criteria.getMaxBacklogs() : 0;
        Integer reqGradYear = criteria != null ? criteria.getGraduationYear() : null;

        res.setRequiredMinCgpa(minCgpa);
        res.setRequiredBranches(eligibleBranches);
        res.setRequiredMaxBacklogs(maxBacklogs);
        res.setRequiredGraduationYear(reqGradYear);
        res.setAdditionalRequirements(criteria != null ? criteria.getAdditionalRequirements() : null);

        List<String> reasons = new ArrayList<>();

        // 1. CGPA Check
        boolean cgpaMet = student.getCgpa() != null && student.getCgpa().compareTo(minCgpa) >= 0;
        if (!cgpaMet) {
            reasons.add("CGPA " + (student.getCgpa() != null ? student.getCgpa() : "N/A")
                    + " is below minimum required CGPA of " + minCgpa);
        }

        // 2. Branch Check
        boolean branchMet = isBranchEligible(student.getBranch(), eligibleBranches);
        if (!branchMet) {
            reasons.add("Branch '" + (student.getBranch() != null ? student.getBranch() : "N/A")
                    + "' is not in eligible branches (" + eligibleBranches + ")");
        }

        // 3. Backlogs Check
        boolean backlogsMet = student.getBacklogs() != null && student.getBacklogs() <= maxBacklogs;
        if (!backlogsMet) {
            reasons.add("Active backlogs (" + (student.getBacklogs() != null ? student.getBacklogs() : "N/A")
                    + ") exceed maximum allowed (" + maxBacklogs + ")");
        }

        // 4. Graduation Year Check
        boolean graduationYearMet = reqGradYear == null
                || (student.getGraduationYear() != null && student.getGraduationYear().equals(reqGradYear));
        if (!graduationYearMet) {
            reasons.add("Graduation year (" + (student.getGraduationYear() != null ? student.getGraduationYear() : "N/A")
                    + ") does not match required batch (" + reqGradYear + ")");
        }

        boolean eligible = cgpaMet && branchMet && backlogsMet && graduationYearMet;
        res.setCgpaMet(cgpaMet);
        res.setBranchMet(branchMet);
        res.setBacklogsMet(backlogsMet);
        res.setGraduationYearMet(graduationYearMet);
        res.setEligible(eligible);
        res.setStatus(eligible ? "ELIGIBLE" : "NOT ELIGIBLE");
        res.setReasons(reasons);
        res.setSummaryReason(eligible
                ? "You meet all eligibility requirements for this drive."
                : String.join("; ", reasons));

        boolean alreadyApplied = existingApplication != null;
        res.setAlreadyApplied(alreadyApplied);
        res.setApplicationStatus(alreadyApplied ? existingApplication.getStatus().name() : null);

        boolean driveOpen = (drive.getStatus() == DriveStatus.UPCOMING || drive.getStatus() == DriveStatus.ONGOING)
                && (drive.getApplicationDeadline() == null || !LocalDate.now().isAfter(drive.getApplicationDeadline()));
        res.setCanApply(eligible && !alreadyApplied && driveOpen);

        return res;
    }

    private boolean isBranchEligible(String studentBranch, String eligibleBranches) {
        if (eligibleBranches == null || eligibleBranches.isBlank()) {
            return true;
        }
        String normalizedStudentBranch = studentBranch == null ? "" : studentBranch.trim().toUpperCase(Locale.ROOT);
        String[] allowed = eligibleBranches.split(",");
        for (String b : allowed) {
            String token = b.trim().toUpperCase(Locale.ROOT);
            if ("ALL".equals(token) || (!normalizedStudentBranch.isEmpty() && token.equals(normalizedStudentBranch))) {
                return true;
            }
        }
        return false;
    }
}
