package com.insurance.dto.response;

import com.insurance.enums.FraudRiskLevel;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FraudDetectionResponse {
    private Long id;
    private Long claimId;
    private String claimNumber;
    private BigDecimal fraudScore;
    private FraudRiskLevel riskLevel;
    private List<String> detectedPatterns;
    private List<String> riskFactors;
    private boolean manualReviewRequired;
    private boolean reviewed;
    private String reviewNotes;
    private LocalDateTime analyzedAt;
}
