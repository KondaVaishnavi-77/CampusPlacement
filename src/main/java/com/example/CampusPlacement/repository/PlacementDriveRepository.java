package com.example.CampusPlacement.repository;

import com.example.CampusPlacement.entity.DriveStatus;
import com.example.CampusPlacement.entity.PlacementDrive;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PlacementDriveRepository extends JpaRepository<PlacementDrive, Long> {
    List<PlacementDrive> findAllByOrderByDriveDateAsc();
    List<PlacementDrive> findByCompanyId(Long companyId);
    List<PlacementDrive> findByStatusOrderByDriveDateAsc(DriveStatus status);
}
