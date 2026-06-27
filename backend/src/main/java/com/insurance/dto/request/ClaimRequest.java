package com.insurance.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class ClaimRequest {

    @NotBlank
    private String title;

    @NotBlank @Size(min = 10)
    private String description;

    @NotNull
    private LocalDate incidentDate;

    @NotBlank
    private String incidentLocation;

    @NotNull @Positive
    private BigDecimal claimedAmount;

    @NotNull
    private Long policyId;
}
