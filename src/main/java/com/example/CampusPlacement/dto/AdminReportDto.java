package com.example.CampusPlacement.dto;

import java.util.Map;

public class AdminReportDto {
    private long totalStudents;
    private long totalCompanies;
    private long totalDrives;
    private long upcomingDrives;
    private long completedDrives;
    private long totalApplications;
    private long selectedStudents;
    private Map<String, Long> applicationsByStatus;
    private Map<String, Long> studentsByBranch;
    private Map<String, Long> selectionsByBranch;

    public long getTotalStudents() { return totalStudents; }
    public void setTotalStudents(long totalStudents) { this.totalStudents = totalStudents; }

    public long getTotalCompanies() { return totalCompanies; }
    public void setTotalCompanies(long totalCompanies) { this.totalCompanies = totalCompanies; }

    public long getTotalDrives() { return totalDrives; }
    public void setTotalDrives(long totalDrives) { this.totalDrives = totalDrives; }

    public long getUpcomingDrives() { return upcomingDrives; }
    public void setUpcomingDrives(long upcomingDrives) { this.upcomingDrives = upcomingDrives; }

    public long getCompletedDrives() { return completedDrives; }
    public void setCompletedDrives(long completedDrives) { this.completedDrives = completedDrives; }

    public long getTotalApplications() { return totalApplications; }
    public void setTotalApplications(long totalApplications) { this.totalApplications = totalApplications; }

    public long getSelectedStudents() { return selectedStudents; }
    public void setSelectedStudents(long selectedStudents) { this.selectedStudents = selectedStudents; }

    public Map<String, Long> getApplicationsByStatus() { return applicationsByStatus; }
    public void setApplicationsByStatus(Map<String, Long> applicationsByStatus) { this.applicationsByStatus = applicationsByStatus; }

    public Map<String, Long> getStudentsByBranch() { return studentsByBranch; }
    public void setStudentsByBranch(Map<String, Long> studentsByBranch) { this.studentsByBranch = studentsByBranch; }

    public Map<String, Long> getSelectionsByBranch() { return selectionsByBranch; }
    public void setSelectionsByBranch(Map<String, Long> selectionsByBranch) { this.selectionsByBranch = selectionsByBranch; }
}
