package com.example.CampusPlacement.service;

import com.example.CampusPlacement.dto.AdminReportDto;
import com.example.CampusPlacement.entity.*;
import com.example.CampusPlacement.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ReportService {

    private final StudentRepository studentRepository;
    private final CompanyRepository companyRepository;
    private final PlacementDriveRepository driveRepository;
    private final ApplicationRepository applicationRepository;

    public ReportService(StudentRepository studentRepository,
                         CompanyRepository companyRepository,
                         PlacementDriveRepository driveRepository,
                         ApplicationRepository applicationRepository) {
        this.studentRepository = studentRepository;
        this.companyRepository = companyRepository;
        this.driveRepository = driveRepository;
        this.applicationRepository = applicationRepository;
    }

    @Transactional(readOnly = true)
    public AdminReportDto getAdminReport() {
        List<Student> students = studentRepository.findAll();
        List<PlacementDrive> drives = driveRepository.findAll();
        List<Application> applications = applicationRepository.findAll();

        AdminReportDto report = new AdminReportDto();
        report.setTotalStudents(students.size());
        report.setTotalCompanies(companyRepository.count());
        report.setTotalDrives(drives.size());
        report.setUpcomingDrives(drives.stream()
                .filter(d -> d.getStatus() == DriveStatus.UPCOMING || d.getStatus() == DriveStatus.ONGOING).count());
        report.setCompletedDrives(drives.stream()
                .filter(d -> d.getStatus() == DriveStatus.COMPLETED).count());
        report.setTotalApplications(applications.size());

        long selectedCount = applications.stream()
                .filter(a -> a.getStatus() == ApplicationStatus.SELECTED)
                .map(a -> a.getStudent().getId())
                .distinct()
                .count();
        report.setSelectedStudents(selectedCount);

        Map<String, Long> byStatus = new LinkedHashMap<>();
        for (ApplicationStatus s : ApplicationStatus.values()) {
            byStatus.put(s.name(), applications.stream().filter(a -> a.getStatus() == s).count());
        }
        report.setApplicationsByStatus(byStatus);

        Map<String, Long> studentsByBranch = new LinkedHashMap<>();
        for (Student s : students) {
            studentsByBranch.merge(s.getBranch(), 1L, Long::sum);
        }
        report.setStudentsByBranch(studentsByBranch);

        Map<String, Long> selectionsByBranch = new LinkedHashMap<>();
        applications.stream()
                .filter(a -> a.getStatus() == ApplicationStatus.SELECTED)
                .forEach(a -> selectionsByBranch.merge(a.getStudent().getBranch(), 1L, Long::sum));
        report.setSelectionsByBranch(selectionsByBranch);

        return report;
    }
}
