package com.insurance;

import com.insurance.dto.response.FraudDetectionResponse;
import com.insurance.entity.*;
import com.insurance.enums.*;
import com.insurance.repository.*;
import com.insurance.service.impl.FraudDetectionService;
import com.insurance.util.SecurityUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FraudDetectionServiceTest {

    @Mock FraudDetectionResultRepository fraudRepository;
    @Mock ClaimRepository claimRepository;
    @Mock SecurityUtils securityUtils;
    @Mock ObjectMapper objectMapper;

    @InjectMocks FraudDetectionService fraudDetectionService;

    private Claim buildClaim(BigDecimal claimedAmount, BigDecimal coverage, int daysActive) {
        User customer = User.builder().id(1L).email("c@test.com")
                .firstName("John").lastName("Doe").build();
        Policy policy = Policy.builder()
                .id(1L).policyNumber("POL-001")
                .policyType(PolicyType.AUTO)
                .coverageAmount(coverage)
                .startDate(LocalDate.now().minusDays(daysActive))
                .endDate(LocalDate.now().plusMonths(6))
                .customer(customer)
                .build();
        return Claim.builder()
                .id(1L).claimNumber("CLM-001")
                .claimedAmount(claimedAmount)
                .incidentDate(LocalDate.now().minusDays(5))
                .description("Test description for the insurance claim")
                .customer(customer)
                .policy(policy)
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    void analyzeClaim_highValueEarlyClaimGetsFlagged() {
        Claim claim = buildClaim(
                new BigDecimal("95000"),  // 95% of coverage
                new BigDecimal("100000"),
                15                        // only 15 days active
        );

        when(claimRepository.findById(1L)).thenReturn(Optional.of(claim));
        when(fraudRepository.findByClaimId(1L)).thenReturn(Optional.empty());
        when(fraudRepository.save(any())).thenAnswer(inv -> {
            FraudDetectionResult r = inv.getArgument(0);
            r.setId(1L);
            return r;
        });
        when(claimRepository.save(any())).thenReturn(claim);
        when(claimRepository.countRecentClaimsByCustomer(anyLong(), any())).thenReturn(0L);

        FraudDetectionResponse response = fraudDetectionService.analyzeClaim(1L);

        assertNotNull(response);
        assertTrue(response.getFraudScore().compareTo(BigDecimal.valueOf(0.4)) >= 0,
                "High-value early claim should have score >= 0.4");
        assertFalse(response.getRiskFactors().isEmpty());
    }

    @Test
    void analyzeClaim_lowRiskClaimPassesNormally() {
        Claim claim = buildClaim(
                new BigDecimal("10000"),   // only 10% of coverage
                new BigDecimal("100000"),
                500                        // 500 days active
        );

        when(claimRepository.findById(1L)).thenReturn(Optional.of(claim));
        when(fraudRepository.findByClaimId(1L)).thenReturn(Optional.empty());
        when(fraudRepository.save(any())).thenAnswer(inv -> {
            FraudDetectionResult r = inv.getArgument(0);
            r.setId(1L);
            return r;
        });
        when(claimRepository.save(any())).thenReturn(claim);
        when(claimRepository.countRecentClaimsByCustomer(anyLong(), any())).thenReturn(0L);

        FraudDetectionResponse response = fraudDetectionService.analyzeClaim(1L);

        assertNotNull(response);
        assertEquals(FraudRiskLevel.LOW, response.getRiskLevel());
    }
}
