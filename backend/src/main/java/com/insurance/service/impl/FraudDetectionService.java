package com.insurance.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.insurance.dto.response.FraudDetectionResponse;
import com.insurance.entity.*;
import com.insurance.enums.FraudRiskLevel;
import com.insurance.exception.ResourceNotFoundException;
import com.insurance.repository.*;
import com.insurance.util.SecurityUtils;
import lombok.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.*;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class FraudDetectionService {

    private final FraudDetectionResultRepository fraudRepository;
    private final ClaimRepository claimRepository;
    private final SecurityUtils securityUtils;
    private final ObjectMapper objectMapper;

    @Value("${app.ml.service.url}")
    private String mlServiceUrl;

    @Transactional
    public FraudDetectionResponse analyzeClaim(Long claimId) {
        Claim claim = claimRepository.findById(claimId)
                .orElseThrow(() -> new ResourceNotFoundException("Claim", claimId));

        // Call Python ML service
        FraudAnalysisResult mlResult = callMlService(claim);

        // Persist result
        FraudDetectionResult result = fraudRepository.findByClaimId(claimId)
                .orElse(FraudDetectionResult.builder().claim(claim).build());

        result.setFraudScore(mlResult.getFraudScore());
        result.setRiskLevel(mlResult.getRiskLevel());
        result.setDetectedPatterns(String.join("|", mlResult.getDetectedPatterns()));
        result.setRiskFactors(String.join("|", mlResult.getRiskFactors()));
        result.setModelVersion(mlResult.getModelVersion());
        result.setManualReviewRequired(mlResult.getRiskLevel() == FraudRiskLevel.HIGH ||
                                       mlResult.getRiskLevel() == FraudRiskLevel.CRITICAL);
        result.setAnalyzedAt(LocalDateTime.now());

        fraudRepository.save(result);

        // Update claim with fraud info
        claim.setFraudScore(mlResult.getFraudScore());
        claim.setFraudRiskLevel(mlResult.getRiskLevel());
        claim.setFraudFlagged(mlResult.getRiskLevel() == FraudRiskLevel.HIGH ||
                              mlResult.getRiskLevel() == FraudRiskLevel.CRITICAL);
        claim.setFraudReasons(String.join("; ", mlResult.getRiskFactors()));
        claimRepository.save(claim);

        log.info("Fraud analysis complete for claim {}: score={}, level={}",
                claimId, mlResult.getFraudScore(), mlResult.getRiskLevel());
        return mapToResponse(result);
    }

    @Cacheable(value = "fraud", key = "#claimId")
    public FraudDetectionResponse getFraudResult(Long claimId) {
        FraudDetectionResult result = fraudRepository.findByClaimId(claimId)
                .orElseThrow(() -> new ResourceNotFoundException("Fraud result not found for claim: " + claimId));
        return mapToResponse(result);
    }

    public Page<FraudDetectionResponse> getHighRiskClaims(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("analyzedAt").descending());
        return fraudRepository.findByRiskLevel(FraudRiskLevel.HIGH, pageable).map(this::mapToResponse);
    }

    public Page<FraudDetectionResponse> getPendingManualReview(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("analyzedAt").descending());
        return fraudRepository.findByManualReviewRequiredTrueAndReviewedFalse(pageable).map(this::mapToResponse);
    }

    @Transactional
    public FraudDetectionResponse submitManualReview(Long resultId, boolean fraudConfirmed, String notes) {
        FraudDetectionResult result = fraudRepository.findById(resultId)
                .orElseThrow(() -> new ResourceNotFoundException("Fraud result", resultId));
        result.setReviewed(true);
        result.setReviewNotes(notes);
        result.setReviewedBy(securityUtils.getCurrentUser());
        result.setReviewedAt(LocalDateTime.now());
        fraudRepository.save(result);

        if (!fraudConfirmed) {
            Claim claim = result.getClaim();
            claim.setFraudFlagged(false);
            claim.setFraudRiskLevel(FraudRiskLevel.LOW);
            claimRepository.save(claim);
        }
        return mapToResponse(result);
    }

    private FraudAnalysisResult callMlService(Claim claim) {
        try {
            RestTemplate restTemplate = new RestTemplate();
            Map<String, Object> payload = buildMlPayload(claim);
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(payload, headers);

            ResponseEntity<Map> response = restTemplate.postForEntity(
                    mlServiceUrl + "/predict/fraud", request, Map.class);

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                return parseMlResponse(response.getBody());
            }
        } catch (Exception e) {
            log.warn("ML service unavailable, falling back to rule-based detection: {}", e.getMessage());
        }
        return ruleBasedFraudAnalysis(claim);
    }

    private Map<String, Object> buildMlPayload(Claim claim) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("claim_id", claim.getId());
        payload.put("claimed_amount", claim.getClaimedAmount());
        payload.put("coverage_amount", claim.getPolicy().getCoverageAmount());
        payload.put("customer_id", claim.getCustomer().getId());
        payload.put("policy_type", claim.getPolicy().getPolicyType().name());
        payload.put("incident_date", claim.getIncidentDate().toString());
        payload.put("submission_date", claim.getSubmittedAt() != null ? claim.getSubmittedAt().toString() : LocalDateTime.now().toString());
        payload.put("incident_location", claim.getIncidentLocation());
        payload.put("description_length", claim.getDescription().length());
        return payload;
    }

    @SuppressWarnings("unchecked")
    private FraudAnalysisResult parseMlResponse(Map<String, Object> body) {
        double score = ((Number) body.getOrDefault("fraud_score", 0.0)).doubleValue();
        String level = (String) body.getOrDefault("risk_level", "LOW");
        List<String> patterns = (List<String>) body.getOrDefault("detected_patterns", List.of());
        List<String> factors = (List<String>) body.getOrDefault("risk_factors", List.of());

        return FraudAnalysisResult.builder()
                .fraudScore(BigDecimal.valueOf(score))
                .riskLevel(FraudRiskLevel.valueOf(level))
                .detectedPatterns(patterns)
                .riskFactors(factors)
                .modelVersion((String) body.getOrDefault("model_version", "1.0.0"))
                .build();
    }

    private FraudAnalysisResult ruleBasedFraudAnalysis(Claim claim) {
        double score = 0.0;
        List<String> factors = new ArrayList<>();
        List<String> patterns = new ArrayList<>();

        // Rule 1: Claim amount vs coverage ratio
        BigDecimal ratio = claim.getClaimedAmount()
                .divide(claim.getPolicy().getCoverageAmount(), 4, java.math.RoundingMode.HALF_UP);
        if (ratio.compareTo(BigDecimal.valueOf(0.9)) > 0) {
            score += 0.35;
            factors.add("Claim amount is over 90% of coverage limit");
            patterns.add("HIGH_VALUE_CLAIM");
        } else if (ratio.compareTo(BigDecimal.valueOf(0.7)) > 0) {
            score += 0.15;
            factors.add("Claim amount is over 70% of coverage limit");
        }

        // Rule 2: Quick claim after policy start
        long daysActive = java.time.temporal.ChronoUnit.DAYS.between(
                claim.getPolicy().getStartDate(), claim.getIncidentDate());
        if (daysActive < 30) {
            score += 0.30;
            factors.add("Claim filed within 30 days of policy start");
            patterns.add("EARLY_CLAIM");
        } else if (daysActive < 90) {
            score += 0.10;
            factors.add("Claim filed within 90 days of policy start");
        }

        // Rule 3: Multiple claims by customer
        long recentClaims = claimRepository.countRecentClaimsByCustomer(
                claim.getCustomer().getId(),
                LocalDateTime.now().minusMonths(12));
        if (recentClaims > 3) {
            score += 0.20;
            factors.add("Customer has " + recentClaims + " claims in last 12 months");
            patterns.add("FREQUENT_CLAIMANT");
        } else if (recentClaims > 1) {
            score += 0.10;
        }

        // Rule 4: Claim just before policy expiry
        long daysToExpiry = java.time.temporal.ChronoUnit.DAYS.between(
                claim.getIncidentDate(), claim.getPolicy().getEndDate());
        if (daysToExpiry < 30) {
            score += 0.15;
            factors.add("Claim filed within 30 days of policy expiry");
            patterns.add("EXPIRY_CLAIM");
        }

        score = Math.min(score, 1.0);
        FraudRiskLevel level = score < 0.3 ? FraudRiskLevel.LOW
                : score < 0.6 ? FraudRiskLevel.MEDIUM
                : score < 0.8 ? FraudRiskLevel.HIGH
                : FraudRiskLevel.CRITICAL;

        return FraudAnalysisResult.builder()
                .fraudScore(BigDecimal.valueOf(score))
                .riskLevel(level)
                .detectedPatterns(patterns)
                .riskFactors(factors)
                .modelVersion("rules-1.0.0")
                .build();
    }

    private FraudDetectionResponse mapToResponse(FraudDetectionResult r) {
        return FraudDetectionResponse.builder()
                .id(r.getId())
                .claimId(r.getClaim().getId())
                .claimNumber(r.getClaim().getClaimNumber())
                .fraudScore(r.getFraudScore())
                .riskLevel(r.getRiskLevel())
                .detectedPatterns(r.getDetectedPatterns() != null
                        ? Arrays.asList(r.getDetectedPatterns().split("\\|")) : List.of())
                .riskFactors(r.getRiskFactors() != null
                        ? Arrays.asList(r.getRiskFactors().split("\\|")) : List.of())
                .manualReviewRequired(r.isManualReviewRequired())
                .reviewed(r.isReviewed())
                .reviewNotes(r.getReviewNotes())
                .analyzedAt(r.getAnalyzedAt())
                .build();
    }

    @Data @Builder
    private static class FraudAnalysisResult {
        private BigDecimal fraudScore;
        private FraudRiskLevel riskLevel;
        private List<String> detectedPatterns;
        private List<String> riskFactors;
        private String modelVersion;
    }
}
