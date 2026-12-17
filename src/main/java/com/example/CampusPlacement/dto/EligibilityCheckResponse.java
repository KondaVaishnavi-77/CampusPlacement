package com.example.CampusPlacement.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class EligibilityCheckResponse {

    private Long studentId;
    private String studentName;
    private String rollNumber;
    private String studentBranch;
    private BigDecimal studentCgpa;
    private Integer studentBacklogs;
    private Integer studentGraduationYear;

    private Long driveId;
    private String companyName;
    private String companyLogoUrl;
    private String jobRole;
    private BigDecimal packageLpa;
    private LocalDate driveDate;
    private LocalDate applicationDeadline;
    private String driveStatus;

    private BigDecimal requiredMinCgpa;
    private String requiredBranches;
    private Integer requiredMaxBacklogs;
    private Integer requiredGraduationYear;
    private String additionalRequirements;

    private boolean eligible;
    private String status; // "ELIGIBLE" or "NOT ELIGIBLE"
    private List<String> reasons = new ArrayList<>();
    private String summaryReason;

    private boolean cgpaMet;
    private boolean branchMet;
    private boolean backlogsMet;
    private boolean graduationYearMet;

    private boolean alreadyApplied;
    private String applicationStatus;
    private boolean canApply;

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getRollNumber() { return rollNumber; }
    public void setRollNumber(String rollNumber) { this.rollNumber = rollNumber; }

    public String getStudentBranch() { return studentBranch; }
    public void setStudentBranch(String studentBranch) { this.studentBranch = studentBranch; }

    public BigDecimal getStudentCgpa() { return studentCgpa; }
    public void setStudentCgpa(BigDecimal studentCgpa) { this.studentCgpa = studentCgpa; }

    public Integer getStudentBacklogs() { return studentBacklogs; }
    public void setStudentBacklogs(Integer studentBacklogs) { this.studentBacklogs = studentBacklogs; }

    public Integer getStudentGraduationYear() { return studentGraduationYear; }
    public void setStudentGraduationYear(Integer studentGraduationYear) { this.studentGraduationYear = studentGraduationYear; }

    public Long getDriveId() { return driveId; }
    public void setDriveId(Long driveId) { this.driveId = driveId; }

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    public String getCompanyLogoUrl() { return companyLogoUrl; }
    public void setCompanyLogoUrl(String companyLogoUrl) { this.companyLogoUrl = companyLogoUrl; }

    public String getJobRole() { return jobRole; }
    public void setJobRole(String jobRole) { this.jobRole = jobRole; }

    public BigDecimal getPackageLpa() { return packageLpa; }
    public void setPackageLpa(BigDecimal packageLpa) { this.packageLpa = packageLpa; }

    public LocalDate getDriveDate() { return driveDate; }
    public void setDriveDate(LocalDate driveDate) { this.driveDate = driveDate; }

    public LocalDate getApplicationDeadline() { return applicationDeadline; }
    public void setApplicationDeadline(LocalDate applicationDeadline) { this.applicationDeadline = applicationDeadline; }

    public String getDriveStatus() { return driveStatus; }
    public void setDriveStatus(String driveStatus) { this.driveStatus = driveStatus; }

    public BigDecimal getRequiredMinCgpa() { return requiredMinCgpa; }
    public void setRequiredMinCgpa(BigDecimal requiredMinCgpa) { this.requiredMinCgpa = requiredMinCgpa; }

    public String getRequiredBranches() { return requiredBranches; }
    public void setRequiredBranches(String requiredBranches) { this.requiredBranches = requiredBranches; }

    public Integer getRequiredMaxBacklogs() { return requiredMaxBacklogs; }
    public void setRequiredMaxBacklogs(Integer requiredMaxBacklogs) { this.requiredMaxBacklogs = requiredMaxBacklogs; }

    public Integer getRequiredGraduationYear() { return requiredGraduationYear; }
    public void setRequiredGraduationYear(Integer requiredGraduationYear) { this.requiredGraduationYear = requiredGraduationYear; }

    public String getAdditionalRequirements() { return additionalRequirements; }
    public void setAdditionalRequirements(String additionalRequirements) { this.additionalRequirements = additionalRequirements; }

    public boolean isEligible() { return eligible; }
    public void setEligible(boolean eligible) { this.eligible = eligible; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public List<String> getReasons() { return reasons; }
    public void setReasons(List<String> reasons) { this.reasons = reasons; }

    public String getSummaryReason() { return summaryReason; }
    public void setSummaryReason(String summaryReason) { this.summaryReason = summaryReason; }

    public boolean isCgpaMet() { return cgpaMet; }
    public void setCgpaMet(boolean cgpaMet) { this.cgpaMet = cgpaMet; }

    public boolean isBranchMet() { return branchMet; }
    public void setBranchMet(boolean branchMet) { this.branchMet = branchMet; }

    public boolean isBacklogsMet() { return backlogsMet; }
    public void setBacklogsMet(boolean backlogsMet) { this.backlogsMet = backlogsMet; }

    public boolean isGraduationYearMet() { return graduationYearMet; }
    public void setGraduationYearMet(boolean graduationYearMet) { this.graduationYearMet = graduationYearMet; }

    public boolean isAlreadyApplied() { return alreadyApplied; }
    public void setAlreadyApplied(boolean alreadyApplied) { this.alreadyApplied = alreadyApplied; }

    public String getApplicationStatus() { return applicationStatus; }
    public void setApplicationStatus(String applicationStatus) { this.applicationStatus = applicationStatus; }

    public boolean isCanApply() { return canApply; }
    public void setCanApply(boolean canApply) { this.canApply = canApply; }
}
