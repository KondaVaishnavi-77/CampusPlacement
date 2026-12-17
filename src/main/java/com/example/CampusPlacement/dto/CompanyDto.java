package com.example.CampusPlacement.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public class CompanyDto {

    private Long id;

    @NotBlank(message = "Company name is required")
    @Size(max = 150)
    private String name;

    private String logoUrl;

    @NotBlank(message = "Industry is required")
    @Size(max = 100)
    private String industry;

    @NotBlank(message = "Location is required")
    @Size(max = 150)
    private String location;

    private String website;
    private String description;
    private String hrContactName;

    @Email(message = "HR contact email must be valid")
    private String hrContactEmail;

    private long activeDrivesCount;
    private LocalDateTime createdAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getLogoUrl() { return logoUrl; }
    public void setLogoUrl(String logoUrl) { this.logoUrl = logoUrl; }

    public String getIndustry() { return industry; }
    public void setIndustry(String industry) { this.industry = industry; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getWebsite() { return website; }
    public void setWebsite(String website) { this.website = website; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getHrContactName() { return hrContactName; }
    public void setHrContactName(String hrContactName) { this.hrContactName = hrContactName; }

    public String getHrContactEmail() { return hrContactEmail; }
    public void setHrContactEmail(String hrContactEmail) { this.hrContactEmail = hrContactEmail; }

    public long getActiveDrivesCount() { return activeDrivesCount; }
    public void setActiveDrivesCount(long activeDrivesCount) { this.activeDrivesCount = activeDrivesCount; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
