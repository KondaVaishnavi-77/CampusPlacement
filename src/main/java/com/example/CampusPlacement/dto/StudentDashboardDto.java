package com.example.CampusPlacement.dto;

import java.util.List;

public class StudentDashboardDto {
    private StudentDto student;
    private long totalDrives;
    private long eligibleDrives;
    private long nonEligibleDrives;
    private long appliedCount;
    private long shortlistedOrFurtherCount;
    private long selectedCount;
    private List<EligibilityCheckResponse> upcomingDrives;
    private List<ApplicationDto> recentApplications;
    private List<NotificationDto> recentNotifications;

    public StudentDto getStudent() { return student; }
    public void setStudent(StudentDto student) { this.student = student; }

    public long getTotalDrives() { return totalDrives; }
    public void setTotalDrives(long totalDrives) { this.totalDrives = totalDrives; }

    public long getEligibleDrives() { return eligibleDrives; }
    public void setEligibleDrives(long eligibleDrives) { this.eligibleDrives = eligibleDrives; }

    public long getNonEligibleDrives() { return nonEligibleDrives; }
    public void setNonEligibleDrives(long nonEligibleDrives) { this.nonEligibleDrives = nonEligibleDrives; }

    public long getAppliedCount() { return appliedCount; }
    public void setAppliedCount(long appliedCount) { this.appliedCount = appliedCount; }

    public long getShortlistedOrFurtherCount() { return shortlistedOrFurtherCount; }
    public void setShortlistedOrFurtherCount(long shortlistedOrFurtherCount) { this.shortlistedOrFurtherCount = shortlistedOrFurtherCount; }

    public long getSelectedCount() { return selectedCount; }
    public void setSelectedCount(long selectedCount) { this.selectedCount = selectedCount; }

    public List<EligibilityCheckResponse> getUpcomingDrives() { return upcomingDrives; }
    public void setUpcomingDrives(List<EligibilityCheckResponse> upcomingDrives) { this.upcomingDrives = upcomingDrives; }

    public List<ApplicationDto> getRecentApplications() { return recentApplications; }
    public void setRecentApplications(List<ApplicationDto> recentApplications) { this.recentApplications = recentApplications; }

    public List<NotificationDto> getRecentNotifications() { return recentNotifications; }
    public void setRecentNotifications(List<NotificationDto> recentNotifications) { this.recentNotifications = recentNotifications; }
}
