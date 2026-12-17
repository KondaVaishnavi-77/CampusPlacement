package com.example.CampusPlacement.service;

import com.example.CampusPlacement.dto.DriveDto;
import com.example.CampusPlacement.entity.*;
import com.example.CampusPlacement.exception.BadRequestException;
import com.example.CampusPlacement.exception.ResourceNotFoundException;
import com.example.CampusPlacement.repository.ApplicationRepository;
import com.example.CampusPlacement.repository.CompanyRepository;
import com.example.CampusPlacement.repository.NotificationRepository;
import com.example.CampusPlacement.repository.PlacementDriveRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PlacementDriveService {

    private final PlacementDriveRepository driveRepository;
    private final CompanyRepository companyRepository;
    private final ApplicationRepository applicationRepository;
    private final NotificationRepository notificationRepository;
    private final DtoMapper mapper;

    public PlacementDriveService(PlacementDriveRepository driveRepository,
                                 CompanyRepository companyRepository,
                                 ApplicationRepository applicationRepository,
                                 NotificationRepository notificationRepository,
                                 DtoMapper mapper) {
        this.driveRepository = driveRepository;
        this.companyRepository = companyRepository;
        this.applicationRepository = applicationRepository;
        this.notificationRepository = notificationRepository;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public List<DriveDto> getAllDrives(String status, Long companyId) {
        return driveRepository.findAllByOrderByDriveDateAsc().stream()
                .filter(d -> status == null || status.isBlank() || "ALL".equalsIgnoreCase(status)
                        || d.getStatus().name().equalsIgnoreCase(status.trim()))
                .filter(d -> companyId == null || d.getCompany().getId().equals(companyId))
                .map(d -> mapper.toDriveDto(d, applicationRepository.countByDriveId(d.getId())))
                .toList();
    }

    @Transactional(readOnly = true)
    public DriveDto getDriveById(Long id) {
        PlacementDrive drive = driveRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Placement drive not found with ID: " + id));
        return mapper.toDriveDto(drive, applicationRepository.countByDriveId(drive.getId()));
    }

    @Transactional
    public DriveDto createDrive(DriveDto dto) {
        validateDates(dto);
        Company company = companyRepository.findById(dto.getCompanyId())
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with ID: " + dto.getCompanyId()));

        PlacementDrive drive = new PlacementDrive();
        applyDriveFields(drive, company, dto);

        EligibilityCriteria criteria = new EligibilityCriteria();
        applyCriteriaFields(criteria, dto);
        drive.setEligibilityCriteria(criteria);

        drive = driveRepository.save(drive);

        // Automatically notify students about the new placement drive
        Notification notification = new Notification();
        notification.setTitle("New Placement Drive: " + company.getName() + " (" + drive.getPackageLpa() + " LPA)");
        notification.setMessage(company.getName() + " is hiring for " + drive.getJobRole()
                + ". Minimum CGPA: " + criteria.getMinCgpa()
                + ", Eligible Branches: " + criteria.getEligibleBranches()
                + ". Apply before " + drive.getApplicationDeadline() + ".");
        notification.setType(NotificationType.DRIVE);
        notification.setTargetRole("STUDENT");
        notification.setDrive(drive);
        notificationRepository.save(notification);

        return mapper.toDriveDto(drive, 0);
    }

    @Transactional
    public DriveDto updateDrive(Long id, DriveDto dto) {
        validateDates(dto);
        PlacementDrive drive = driveRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Placement drive not found with ID: " + id));
        Company company = companyRepository.findById(dto.getCompanyId())
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with ID: " + dto.getCompanyId()));

        applyDriveFields(drive, company, dto);

        EligibilityCriteria criteria = drive.getEligibilityCriteria();
        if (criteria == null) {
            criteria = new EligibilityCriteria();
            drive.setEligibilityCriteria(criteria);
        }
        applyCriteriaFields(criteria, dto);

        drive = driveRepository.save(drive);
        return mapper.toDriveDto(drive, applicationRepository.countByDriveId(drive.getId()));
    }

    @Transactional
    public void deleteDrive(Long id) {
        PlacementDrive drive = driveRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Placement drive not found with ID: " + id));
        driveRepository.delete(drive);
    }

    private void validateDates(DriveDto dto) {
        if (dto.getApplicationDeadline().isAfter(dto.getDriveDate())) {
            throw new BadRequestException("Application deadline cannot be after the placement drive date.");
        }
    }

    private void applyDriveFields(PlacementDrive drive, Company company, DriveDto dto) {
        drive.setCompany(company);
        drive.setJobRole(dto.getJobRole().trim());
        drive.setPackageLpa(dto.getPackageLpa());
        drive.setSalaryDetails(dto.getSalaryDetails() != null ? dto.getSalaryDetails().trim() : null);
        drive.setJobDescription(dto.getJobDescription().trim());
        drive.setRequiredSkills(dto.getRequiredSkills() != null ? dto.getRequiredSkills().trim() : null);
        drive.setDriveDate(dto.getDriveDate());
        drive.setApplicationDeadline(dto.getApplicationDeadline());
        drive.setVenue(dto.getVenue() != null ? dto.getVenue().trim() : null);
        drive.setDriveMode(dto.getDriveMode() != null && !dto.getDriveMode().isBlank() ? dto.getDriveMode().trim() : "On-Campus");
        drive.setStatus(parseStatus(dto.getStatus()));
    }

    private void applyCriteriaFields(EligibilityCriteria criteria, DriveDto dto) {
        criteria.setMinCgpa(dto.getMinCgpa());
        criteria.setEligibleBranches(dto.getEligibleBranches().trim().toUpperCase());
        criteria.setMaxBacklogs(dto.getMaxBacklogs());
        criteria.setGraduationYear(dto.getGraduationYear());
        criteria.setAdditionalRequirements(dto.getAdditionalRequirements() != null ? dto.getAdditionalRequirements().trim() : null);
    }

    private DriveStatus parseStatus(String rawStatus) {
        if (rawStatus == null || rawStatus.isBlank()) {
            return DriveStatus.UPCOMING;
        }
        try {
            return DriveStatus.valueOf(rawStatus.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Invalid drive status: " + rawStatus);
        }
    }
}
