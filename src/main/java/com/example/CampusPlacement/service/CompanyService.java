package com.example.CampusPlacement.service;

import com.example.CampusPlacement.dto.CompanyDto;
import com.example.CampusPlacement.entity.Company;
import com.example.CampusPlacement.entity.DriveStatus;
import com.example.CampusPlacement.exception.ConflictException;
import com.example.CampusPlacement.exception.ResourceNotFoundException;
import com.example.CampusPlacement.repository.CompanyRepository;
import com.example.CampusPlacement.repository.PlacementDriveRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Comparator;
import java.util.List;

@Service
public class CompanyService {

    private final CompanyRepository companyRepository;
    private final PlacementDriveRepository driveRepository;
    private final DtoMapper mapper;

    public CompanyService(CompanyRepository companyRepository,
                          PlacementDriveRepository driveRepository,
                          DtoMapper mapper) {
        this.companyRepository = companyRepository;
        this.driveRepository = driveRepository;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public List<CompanyDto> getAllCompanies(String search) {
        return companyRepository.findAll().stream()
                .filter(c -> {
                    if (search == null || search.isBlank()) return true;
                    String q = search.trim().toLowerCase();
                    return c.getName().toLowerCase().contains(q)
                            || c.getIndustry().toLowerCase().contains(q)
                            || c.getLocation().toLowerCase().contains(q);
                })
                .sorted(Comparator.comparing(Company::getName))
                .map(c -> mapper.toCompanyDto(c, countActiveDrives(c.getId())))
                .toList();
    }

    @Transactional(readOnly = true)
    public CompanyDto getCompanyById(Long id) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with ID: " + id));
        return mapper.toCompanyDto(company, countActiveDrives(company.getId()));
    }

    @Transactional
    public CompanyDto createCompany(CompanyDto dto) {
        String name = dto.getName().trim();
        if (companyRepository.existsByNameIgnoreCase(name)) {
            throw new ConflictException("Company '" + name + "' already exists.");
        }

        Company company = new Company();
        applyFields(company, dto);
        company = companyRepository.save(company);
        return mapper.toCompanyDto(company, 0);
    }

    @Transactional
    public CompanyDto updateCompany(Long id, CompanyDto dto) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with ID: " + id));

        String newName = dto.getName().trim();
        if (!company.getName().equalsIgnoreCase(newName) && companyRepository.existsByNameIgnoreCase(newName)) {
            throw new ConflictException("Another company with name '" + newName + "' already exists.");
        }

        applyFields(company, dto);
        company = companyRepository.save(company);
        return mapper.toCompanyDto(company, countActiveDrives(company.getId()));
    }

    @Transactional
    public void deleteCompany(Long id) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with ID: " + id));
        companyRepository.delete(company);
    }

    private void applyFields(Company company, CompanyDto dto) {
        String name = dto.getName().trim();
        company.setName(name);
        String logo = dto.getLogoUrl() != null && !dto.getLogoUrl().isBlank()
                ? dto.getLogoUrl().trim()
                : "https://ui-avatars.com/api/?name=" + URLEncoder.encode(name, StandardCharsets.UTF_8) + "&background=1e40af&color=fff&bold=true";
        company.setLogoUrl(logo);
        company.setIndustry(dto.getIndustry().trim());
        company.setLocation(dto.getLocation().trim());
        company.setWebsite(dto.getWebsite() != null ? dto.getWebsite().trim() : null);
        company.setDescription(dto.getDescription() != null ? dto.getDescription().trim() : null);
        company.setHrContactName(dto.getHrContactName() != null ? dto.getHrContactName().trim() : null);
        company.setHrContactEmail(dto.getHrContactEmail() != null ? dto.getHrContactEmail().trim() : null);
    }

    private long countActiveDrives(Long companyId) {
        return driveRepository.findByCompanyId(companyId).stream()
                .filter(d -> d.getStatus() == DriveStatus.UPCOMING || d.getStatus() == DriveStatus.ONGOING)
                .count();
    }
}
