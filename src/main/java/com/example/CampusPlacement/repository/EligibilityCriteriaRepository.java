package com.example.CampusPlacement.repository;

import com.example.CampusPlacement.entity.EligibilityCriteria;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EligibilityCriteriaRepository extends JpaRepository<EligibilityCriteria, Long> {
    Optional<EligibilityCriteria> findByDriveId(Long driveId);
}
