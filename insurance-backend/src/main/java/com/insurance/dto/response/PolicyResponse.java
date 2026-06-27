package com.insurance.dto.response;

import com.insurance.enums.PolicyStatus;
import com.insurance.enums.PolicyType;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PolicyResponse {
    private Long id;
    private String policyNumber;
    private String policyName;
    private PolicyType policyType;
    private PolicyStatus status;
    private BigDecimal coverageAmount;
    private BigDecimal premiumAmount;
    private String premiumFrequency;
    private BigDecimal deductible;
    private LocalDate startDate;
    private LocalDate endDate;
    private String description;
    private String terms;
    private String coverageDetails;
    private UserResponse customer;
    private UserResponse agent;
    private long claimsCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
