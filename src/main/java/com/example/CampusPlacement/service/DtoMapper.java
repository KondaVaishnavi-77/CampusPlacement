package com.example.CampusPlacement.service;

import com.example.CampusPlacement.dto.*;
import com.example.CampusPlacement.entity.*;
import org.springframework.stereotype.Component;

@Component
public class DtoMapper {

    public StudentDto toStudentDto(Student student) {
        StudentDto dto = new StudentDto();
        dto.setId(student.getId());
        dto.setUserId(student.getUser().getId());
        dto.setName(student.getName());
        dto.setRollNumber(student.getRollNumber());
        dto.setEmail(student.getEmail());
        dto.setPhone(student.getPhone());
        dto.setBranch(student.getBranch());
        dto.setCgpa(student.getCgpa());
        dto.setBacklogs(student.getBacklogs());
        dto.setGraduationYear(student.getGraduationYear());
        dto.setSkills(student.getSkills());
        dto.setResumeOriginalName(student.getResumeOriginalName());
        dto.setHasResume(student.getResumePath() != null && !student.getResumePath().isBlank());
        dto.setCreatedAt(student.getCreatedAt());
        dto.setUpdatedAt(student.getUpdatedAt());
        return dto;
    }

    public CompanyDto toCompanyDto(Company company, long activeDrivesCount) {
        CompanyDto dto = new CompanyDto();
        dto.setId(company.getId());
        dto.setName(company.getName());
        dto.setLogoUrl(company.getLogoUrl());
        dto.setIndustry(company.getIndustry());
        dto.setLocation(company.getLocation());
        dto.setWebsite(company.getWebsite());
        dto.setDescription(company.getDescription());
        dto.setHrContactName(company.getHrContactName());
        dto.setHrContactEmail(company.getHrContactEmail());
        dto.setActiveDrivesCount(activeDrivesCount);
        dto.setCreatedAt(company.getCreatedAt());
        return dto;
    }

    public DriveDto toDriveDto(PlacementDrive drive, long applicantsCount) {
        DriveDto dto = new DriveDto();
        dto.setId(drive.getId());
        Company company = drive.getCompany();
        dto.setCompanyId(company.getId());
        dto.setCompanyName(company.getName());
        dto.setCompanyLogoUrl(company.getLogoUrl());
        dto.setCompanyLocation(company.getLocation());
        dto.setCompanyIndustry(company.getIndustry());
        dto.setJobRole(drive.getJobRole());
        dto.setPackageLpa(drive.getPackageLpa());
        dto.setSalaryDetails(drive.getSalaryDetails());
        dto.setJobDescription(drive.getJobDescription());
        dto.setRequiredSkills(drive.getRequiredSkills());
        dto.setDriveDate(drive.getDriveDate());
        dto.setApplicationDeadline(drive.getApplicationDeadline());
        dto.setVenue(drive.getVenue());
        dto.setDriveMode(drive.getDriveMode());
        dto.setStatus(drive.getStatus().name());
        dto.setApplicantsCount(applicantsCount);

        EligibilityCriteria criteria = drive.getEligibilityCriteria();
        if (criteria != null) {
            dto.setMinCgpa(criteria.getMinCgpa());
            dto.setEligibleBranches(criteria.getEligibleBranches());
            dto.setMaxBacklogs(criteria.getMaxBacklogs());
            dto.setGraduationYear(criteria.getGraduationYear());
            dto.setAdditionalRequirements(criteria.getAdditionalRequirements());
        }
        return dto;
    }

    public ApplicationDto toApplicationDto(Application application) {
        ApplicationDto dto = new ApplicationDto();
        dto.setId(application.getId());

        Student student = application.getStudent();
        dto.setStudentId(student.getId());
        dto.setStudentName(student.getName());
        dto.setRollNumber(student.getRollNumber());
        dto.setStudentBranch(student.getBranch());
        dto.setStudentCgpa(student.getCgpa());
        dto.setStudentBacklogs(student.getBacklogs());

        PlacementDrive drive = application.getDrive();
        dto.setDriveId(drive.getId());
        dto.setCompanyId(drive.getCompany().getId());
        dto.setCompanyName(drive.getCompany().getName());
        dto.setCompanyLogoUrl(drive.getCompany().getLogoUrl());
        dto.setJobRole(drive.getJobRole());
        dto.setPackageLpa(drive.getPackageLpa());
        dto.setDriveDate(drive.getDriveDate());

        dto.setStatus(application.getStatus().name());
        dto.setRemarks(application.getRemarks());
        dto.setAppliedAt(application.getAppliedAt());
        dto.setUpdatedAt(application.getUpdatedAt());
        return dto;
    }

    public NotificationDto toNotificationDto(Notification notification) {
        NotificationDto dto = new NotificationDto();
        dto.setId(notification.getId());
        dto.setTitle(notification.getTitle());
        dto.setMessage(notification.getMessage());
        dto.setType(notification.getType().name());
        dto.setTargetRole(notification.getTargetRole());
        dto.setTargetUserId(notification.getTargetUser() != null ? notification.getTargetUser().getId() : null);
        if (notification.getDrive() != null) {
            dto.setDriveId(notification.getDrive().getId());
            dto.setDriveTitle(notification.getDrive().getCompany().getName() + " - " + notification.getDrive().getJobRole());
        }
        dto.setRead(notification.isRead());
        dto.setCreatedAt(notification.getCreatedAt());
        return dto;
    }
}
