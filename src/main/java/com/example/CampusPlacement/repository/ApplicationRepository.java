package com.example.CampusPlacement.repository;

import com.example.CampusPlacement.entity.Application;
import com.example.CampusPlacement.entity.ApplicationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ApplicationRepository extends JpaRepository<Application, Long> {
    List<Application> findByStudentIdOrderByAppliedAtDesc(Long studentId);
    List<Application> findByDriveIdOrderByAppliedAtDesc(Long driveId);
    List<Application> findAllByOrderByAppliedAtDesc();
    Optional<Application> findByStudentIdAndDriveId(Long studentId, Long driveId);
    boolean existsByStudentIdAndDriveId(Long studentId, Long driveId);
    long countByStatus(ApplicationStatus status);
    long countByDriveId(Long driveId);
}
