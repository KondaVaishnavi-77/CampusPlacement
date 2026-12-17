package com.example.CampusPlacement.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public class DriveDto {

    private Long id;

    @NotNull(message = "Company is required")
    private Long companyId;

    private String companyName;
    private String companyLogoUrl;
    private String companyLocation;
    private String companyIndustry;

    @NotBlank(message = "Job role is required")
    @Size(max = 150)
    private String jobRole;

    @NotNull(message = "Package (LPA) is required")
    @DecimalMin(value = "0.0", message = "Package cannot be negative")
    private BigDecimal packageLpa;

    private String salaryDetails;

    @NotBlank(message = "Job description is required")
    private String jobDescription;

    private String requiredSkills;

    @NotNull(message = "Drive date is required")
    private LocalDate driveDate;

    @NotNull(message = "Application deadline is required")
    private LocalDate applicationDeadline;

    private String venue;
    private String driveMode = "On-Campus";
    private String status = "UPCOMING";

    // Eligibility Criteria fields
    @NotNull(message = "Minimum CGPA is required")
    @DecimalMin("0.0")
    @DecimalMax("10.0")
    private BigDecimal minCgpa = BigDecimal.ZERO;

    @NotBlank(message = "Eligible branches are required")
    private String eligibleBranches = "ALL";

    @NotNull(message = "Maximum backlogs is required")
    @Min(0)
    private Integer maxBacklogs = 0;

    private Integer graduationYear;
    private String additionalRequirements;

    private long applicantsCount;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getCompanyId() { return companyId; }
    public void setCompanyId(Long companyId) { this.companyId = companyId; }

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    public String getCompanyLogoUrl() { return companyLogoUrl; }
    public void setCompanyLogoUrl(String companyLogoUrl) { this.companyLogoUrl = companyLogoUrl; }

    public String getCompanyLocation() { return companyLocation; }
    public void setCompanyLocation(String companyLocation) { this.companyLocation = companyLocation; }

    public String getCompanyIndustry() { return companyIndustry; }
    public void setCompanyIndustry(String companyIndustry) { this.companyIndustry = companyIndustry; }

    public String getJobRole() { return jobRole; }
    public void setJobRole(String jobRole) { this.jobRole = jobRole; }

    public BigDecimal getPackageLpa() { return packageLpa; }
    public void setPackageLpa(BigDecimal packageLpa) { this.packageLpa = packageLpa; }

    public String getSalaryDetails() { return salaryDetails; }
    public void setSalaryDetails(String salaryDetails) { this.salaryDetails = salaryDetails; }

    public String getJobDescription() { return jobDescription; }
    public void setJobDescription(String jobDescription) { this.jobDescription = jobDescription; }

    public String getRequiredSkills() { return requiredSkills; }
    public void setRequiredSkills(String requiredSkills) { this.requiredSkills = requiredSkills; }

    public LocalDate getDriveDate() { return driveDate; }
    public void setDriveDate(LocalDate driveDate) { this.driveDate = driveDate; }

    public LocalDate getApplicationDeadline() { return applicationDeadline; }
    public void setApplicationDeadline(LocalDate applicationDeadline) { this.applicationDeadline = applicationDeadline; }

    public String getVenue() { return venue; }
    public void setVenue(String venue) { this.venue = venue; }

    public String getDriveMode() { return driveMode; }
    public void setDriveMode(String driveMode) { this.driveMode = driveMode; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public BigDecimal getMinCgpa() { return minCgpa; }
    public void setMinCgpa(BigDecimal minCgpa) { this.minCgpa = minCgpa; }

    public String getEligibleBranches() { return eligibleBranches; }
    public void setEligibleBranches(String eligibleBranches) { this.eligibleBranches = eligibleBranches; }

    public Integer getMaxBacklogs() { return maxBacklogs; }
    public void setMaxBacklogs(Integer maxBacklogs) { this.maxBacklogs = maxBacklogs; }

    public Integer getGraduationYear() { return graduationYear; }
    public void setGraduationYear(Integer graduationYear) { this.graduationYear = graduationYear; }

    public String getAdditionalRequirements() { return additionalRequirements; }
    public void setAdditionalRequirements(String additionalRequirements) { this.additionalRequirements = additionalRequirements; }

    public long getApplicantsCount() { return applicantsCount; }
    public void setApplicantsCount(long applicantsCount) { this.applicantsCount = applicantsCount; }
}
