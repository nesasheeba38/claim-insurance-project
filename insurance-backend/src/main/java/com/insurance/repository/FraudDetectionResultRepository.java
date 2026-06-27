package com.insurance.repository;

import com.insurance.entity.FraudDetectionResult;
import com.insurance.enums.FraudRiskLevel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FraudDetectionResultRepository extends JpaRepository<FraudDetectionResult, Long> {
    Optional<FraudDetectionResult> findByClaimId(Long claimId);
    Page<FraudDetectionResult> findByRiskLevel(FraudRiskLevel riskLevel, Pageable pageable);
    Page<FraudDetectionResult> findByManualReviewRequiredTrueAndReviewedFalse(Pageable pageable);
    long countByRiskLevel(FraudRiskLevel riskLevel);
}
