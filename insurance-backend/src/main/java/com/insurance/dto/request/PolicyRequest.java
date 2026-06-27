package com.insurance.dto.request;

import com.insurance.enums.PolicyStatus;
import com.insurance.enums.PolicyType;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class PolicyRequest {

    @NotBlank
    private String policyName;

    @NotNull
    private PolicyType policyType;

    @NotNull @Positive
    private BigDecimal coverageAmount;

    @NotNull @Positive
    private BigDecimal premiumAmount;

    @NotBlank
    private String premiumFrequency;

    @NotNull @PositiveOrZero
    private BigDecimal deductible;

    @NotNull
    private LocalDate startDate;

    @NotNull
    private LocalDate endDate;

    private String description;

    private String terms;

    private String coverageDetails;

    private Long customerId;

    private Long agentId;
}
