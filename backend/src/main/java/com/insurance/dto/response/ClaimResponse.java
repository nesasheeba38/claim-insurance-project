package com.insurance.dto.response;

import com.insurance.enums.ClaimStatus;
import com.insurance.enums.FraudRiskLevel;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClaimResponse {
    private Long id;
    private String claimNumber;
    private String title;
    private String description;
    private LocalDate incidentDate;
    private String incidentLocation;
    private ClaimStatus status;
    private BigDecimal claimedAmount;
    private BigDecimal approvedAmount;
    private BigDecimal settledAmount;
    private FraudRiskLevel fraudRiskLevel;
    private BigDecimal fraudScore;
    private boolean fraudFlagged;
    private String rejectionReason;
    private UserResponse customer;
    private PolicyResponse policy;
    private UserResponse assignedAdjuster;
    private LocalDateTime submittedAt;
    private LocalDateTime approvedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
