package com.insurance;

import com.insurance.dto.request.PolicyRequest;
import com.insurance.dto.response.PolicyResponse;
import com.insurance.entity.*;
import com.insurance.enums.*;
import com.insurance.exception.BusinessException;
import com.insurance.repository.*;
import com.insurance.service.impl.PolicyService;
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
class PolicyServiceTest {

    @Mock PolicyRepository policyRepository;
    @Mock UserRepository userRepository;
    @Mock SecurityUtils securityUtils;
    @Mock ClaimNumberGenerator numberGenerator;

    @InjectMocks PolicyService policyService;

    private User admin;

    @BeforeEach
    void setup() {
        admin = User.builder().id(1L).email("admin@test.com")
                .firstName("Admin").lastName("User").role(Role.ADMIN).build();
    }

    @Test
    void createPolicy_success() {
        PolicyRequest req = new PolicyRequest();
        req.setPolicyName("Health Gold");
        req.setPolicyType(PolicyType.HEALTH);
        req.setCoverageAmount(new BigDecimal("100000"));
        req.setPremiumAmount(new BigDecimal("500"));
        req.setPremiumFrequency("MONTHLY");
        req.setDeductible(new BigDecimal("1000"));
        req.setStartDate(LocalDate.now());
        req.setEndDate(LocalDate.now().plusYears(1));
        req.setCustomerId(1L);

        when(userRepository.findById(1L)).thenReturn(Optional.of(admin));
        when(numberGenerator.generatePolicyNumber(anyString())).thenReturn("POL-HEA-20240101-00001");
        when(policyRepository.save(any(Policy.class))).thenAnswer(inv -> {
            Policy p = inv.getArgument(0);
            p.setId(1L);
            return p;
        });

        PolicyResponse response = policyService.createPolicy(req);

        assertNotNull(response);
        assertEquals("POL-HEA-20240101-00001", response.getPolicyNumber());
        assertEquals(PolicyStatus.ACTIVE, response.getStatus());
    }

    @Test
    void createPolicy_startAfterEnd_throws() {
        PolicyRequest req = new PolicyRequest();
        req.setPolicyName("Bad Policy");
        req.setPolicyType(PolicyType.AUTO);
        req.setCoverageAmount(BigDecimal.valueOf(10000));
        req.setPremiumAmount(BigDecimal.valueOf(200));
        req.setPremiumFrequency("MONTHLY");
        req.setDeductible(BigDecimal.ZERO);
        req.setStartDate(LocalDate.now().plusDays(10));
        req.setEndDate(LocalDate.now()); // end before start

        assertThrows(BusinessException.class, () -> policyService.createPolicy(req));
    }

    @Test
    void updatePolicyStatus_success() {
        Policy policy = Policy.builder()
                .id(1L).policyNumber("POL-001")
                .status(PolicyStatus.ACTIVE)
                .policyType(PolicyType.HEALTH)
                .policyName("Health Gold")
                .coverageAmount(BigDecimal.valueOf(100000))
                .premiumAmount(BigDecimal.valueOf(500))
                .premiumFrequency("MONTHLY")
                .deductible(BigDecimal.valueOf(1000))
                .startDate(LocalDate.now())
                .endDate(LocalDate.now().plusYears(1))
                .customer(admin)
                .build();

        when(policyRepository.findById(1L)).thenReturn(Optional.of(policy));
        when(policyRepository.save(any())).thenReturn(policy);

        PolicyResponse response = policyService.updatePolicyStatus(1L, PolicyStatus.SUSPENDED);

        assertEquals(PolicyStatus.SUSPENDED, response.getStatus());
    }
}
