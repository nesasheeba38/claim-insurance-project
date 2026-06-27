package com.insurance;

import com.insurance.dto.request.ClaimRequest;
import com.insurance.dto.response.ClaimResponse;
import com.insurance.entity.*;
import com.insurance.enums.*;
import com.insurance.exception.BusinessException;
import com.insurance.repository.*;
import com.insurance.service.impl.*;
import com.insurance.util.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClaimServiceTest {

    @Mock ClaimRepository claimRepository;
    @Mock PolicyRepository policyRepository;
    @Mock UserRepository userRepository;
    @Mock ClaimNoteRepository claimNoteRepository;
    @Mock ApprovalWorkflowRepository workflowRepository;
    @Mock SecurityUtils securityUtils;
    @Mock ClaimNumberGenerator numberGenerator;
    @Mock FraudDetectionService fraudDetectionService;
    @Mock NotificationService notificationService;

    @InjectMocks ClaimService claimService;

    private User customer;
    private Policy policy;

    @BeforeEach
    void setup() {
        customer = User.builder().id(1L).email("c@test.com")
                .firstName("John").lastName("Doe").role(Role.CUSTOMER).build();

        policy = Policy.builder()
                .id(10L).policyNumber("POL-001")
                .status(PolicyStatus.ACTIVE)
                .coverageAmount(new BigDecimal("100000"))
                .startDate(LocalDate.now().minusMonths(6))
                .endDate(LocalDate.now().plusMonths(6))
                .customer(customer)
                .build();
        policy.setPolicyType(PolicyType.HEALTH);
        policy.setPolicyName("Health Plus");
    }

    @Test
    void submitClaim_success() {
        ClaimRequest req = new ClaimRequest();
        req.setPolicyId(10L);
        req.setTitle("Medical Claim");
        req.setDescription("Hospital admission for treatment of illness");
        req.setIncidentDate(LocalDate.now().minusDays(5));
        req.setIncidentLocation("City Hospital");
        req.setClaimedAmount(new BigDecimal("50000"));

        when(securityUtils.getCurrentUser()).thenReturn(customer);
        when(policyRepository.findById(10L)).thenReturn(Optional.of(policy));
        when(numberGenerator.generate()).thenReturn("CLM-20240101-0001");
        when(claimRepository.save(any(Claim.class))).thenAnswer(inv -> {
            Claim c = inv.getArgument(0);
            c.setId(1L);
            return c;
        });
        when(workflowRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        doThrow(new RuntimeException("ML unavailable"))
                .when(fraudDetectionService).analyzeClaim(anyLong());

        ClaimResponse response = claimService.submitClaim(req);

        assertNotNull(response);
        assertEquals("CLM-20240101-0001", response.getClaimNumber());
        assertEquals(new BigDecimal("50000"), response.getClaimedAmount());
    }

    @Test
    void submitClaim_inactivePolicyThrows() {
        policy.setStatus(PolicyStatus.EXPIRED);
        ClaimRequest req = new ClaimRequest();
        req.setPolicyId(10L);
        req.setTitle("Test"); req.setDescription("Description text");
        req.setIncidentDate(LocalDate.now().minusDays(1));
        req.setIncidentLocation("Location");
        req.setClaimedAmount(BigDecimal.valueOf(1000));

        when(securityUtils.getCurrentUser()).thenReturn(customer);
        when(policyRepository.findById(10L)).thenReturn(Optional.of(policy));

        assertThrows(BusinessException.class, () -> claimService.submitClaim(req));
    }

    @Test
    void submitClaim_amountExceedsCoverage_throws() {
        ClaimRequest req = new ClaimRequest();
        req.setPolicyId(10L);
        req.setTitle("Test"); req.setDescription("Description text");
        req.setIncidentDate(LocalDate.now().minusDays(1));
        req.setIncidentLocation("Location");
        req.setClaimedAmount(new BigDecimal("200000")); // > 100000 coverage

        when(securityUtils.getCurrentUser()).thenReturn(customer);
        when(policyRepository.findById(10L)).thenReturn(Optional.of(policy));

        assertThrows(BusinessException.class, () -> claimService.submitClaim(req));
    }
}
