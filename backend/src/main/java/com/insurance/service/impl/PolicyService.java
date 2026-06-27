package com.insurance.service.impl;

import com.insurance.dto.request.PolicyRequest;
import com.insurance.dto.response.PolicyResponse;
import com.insurance.dto.response.UserResponse;
import com.insurance.entity.Policy;
import com.insurance.entity.User;
import com.insurance.enums.PolicyStatus;
import com.insurance.enums.PolicyType;
import com.insurance.enums.Role;
import com.insurance.exception.BusinessException;
import com.insurance.exception.ResourceNotFoundException;
import com.insurance.repository.PolicyRepository;
import com.insurance.repository.UserRepository;
import com.insurance.util.ClaimNumberGenerator;
import com.insurance.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.*;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class PolicyService {

    private final PolicyRepository policyRepository;
    private final UserRepository userRepository;
    private final SecurityUtils securityUtils;
    private final ClaimNumberGenerator numberGenerator;

    @Transactional
    @CacheEvict(value = "policies", allEntries = true)
    public PolicyResponse createPolicy(PolicyRequest request) {
        if (request.getStartDate().isAfter(request.getEndDate())) {
            throw new BusinessException("Start date must be before end date");
        }

        User customer;
        if (request.getCustomerId() != null) {
            customer = userRepository.findById(request.getCustomerId())
                    .orElseThrow(() -> new ResourceNotFoundException("Customer", request.getCustomerId()));
        } else {
            customer = securityUtils.getCurrentUser();
        }

        User agent = null;
        if (request.getAgentId() != null) {
            agent = userRepository.findById(request.getAgentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Agent", request.getAgentId()));
        }

        String policyNumber = numberGenerator.generatePolicyNumber(request.getPolicyType().name());

        Policy policy = Policy.builder()
                .policyNumber(policyNumber)
                .policyName(request.getPolicyName())
                .policyType(request.getPolicyType())
                .status(PolicyStatus.ACTIVE)
                .coverageAmount(request.getCoverageAmount())
                .premiumAmount(request.getPremiumAmount())
                .premiumFrequency(request.getPremiumFrequency())
                .deductible(request.getDeductible())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .description(request.getDescription())
                .terms(request.getTerms())
                .coverageDetails(request.getCoverageDetails())
                .customer(customer)
                .agent(agent)
                .build();

        policyRepository.save(policy);
        log.info("Policy created: {} for customer: {}", policyNumber, customer.getEmail());
        return mapToResponse(policy);
    }

    @Cacheable(value = "policies", key = "#id")
    public PolicyResponse getPolicyById(Long id) {
        Policy policy = policyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Policy", id));
        checkPolicyAccess(policy);
        return mapToResponse(policy);
    }

    public PolicyResponse getPolicyByNumber(String number) {
        Policy policy = policyRepository.findByPolicyNumber(number)
                .orElseThrow(() -> new ResourceNotFoundException("Policy not found: " + number));
        checkPolicyAccess(policy);
        return mapToResponse(policy);
    }

    public Page<PolicyResponse> getAllPolicies(int page, int size, String search) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Policy> policies = (search != null && !search.isBlank())
                ? policyRepository.searchPolicies(search, pageable)
                : policyRepository.findAll(pageable);
        return policies.map(this::mapToResponse);
    }

    @Transactional
    public Page<PolicyResponse> getMyPolicies(int page, int size) {
        Long userId = securityUtils.getCurrentUserId();
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Policy> policies = policyRepository.findByCustomerId(userId, pageable);

        if (policies.getTotalElements() < 4 && page == 0) {
            User currentUser = securityUtils.getCurrentUser();
            if (currentUser.getRole() == Role.CUSTOMER) {
                String suffix = "-" + currentUser.getId();

                // 1. Health Policy
                String pNum1 = "POL-2024-0001" + suffix;
                if (!policyRepository.existsByPolicyNumber(pNum1)) {
                    policyRepository.save(Policy.builder()
                            .policyNumber(pNum1)
                            .policyName("Premium Family Health Plan")
                            .policyType(PolicyType.HEALTH)
                            .status(PolicyStatus.ACTIVE)
                            .coverageAmount(new BigDecimal("500000.00"))
                            .premiumAmount(new BigDecimal("12000.00"))
                            .premiumFrequency("ANNUALLY")
                            .deductible(new BigDecimal("5000.00"))
                            .startDate(LocalDate.now().minusMonths(6))
                            .endDate(LocalDate.now().plusMonths(6))
                            .customer(currentUser)
                            .description("Welcome Package Health Policy.")
                            .terms("Standard policy terms apply.")
                            .coverageDetails("Fully covers standard health events.")
                            .build());
                }

                // 2. Motor Policy
                String pNum2 = "POL-2024-0002" + suffix;
                if (!policyRepository.existsByPolicyNumber(pNum2)) {
                    policyRepository.save(Policy.builder()
                            .policyNumber(pNum2)
                            .policyName("Comprehensive Auto Guard")
                            .policyType(PolicyType.AUTO)
                            .status(PolicyStatus.ACTIVE)
                            .coverageAmount(new BigDecimal("800000.00"))
                            .premiumAmount(new BigDecimal("15000.00"))
                            .premiumFrequency("ANNUALLY")
                            .deductible(new BigDecimal("2000.00"))
                            .startDate(LocalDate.now().minusMonths(3))
                            .endDate(LocalDate.now().plusMonths(9))
                            .customer(currentUser)
                            .description("Comprehensive motor collision and damage coverage.")
                            .terms("Standard deductibles and exclusions apply.")
                            .coverageDetails("Covers accidental damage, theft, and third party liability.")
                            .build());
                }

                // 3. Home Policy
                String pNum3 = "POL-2023-0099" + suffix;
                if (!policyRepository.existsByPolicyNumber(pNum3)) {
                    policyRepository.save(Policy.builder()
                            .policyNumber(pNum3)
                            .policyName("Secure Home Elite Plan")
                            .policyType(PolicyType.HOME)
                            .status(PolicyStatus.ACTIVE)
                            .coverageAmount(new BigDecimal("2000000.00"))
                            .premiumAmount(new BigDecimal("25000.00"))
                            .premiumFrequency("ANNUALLY")
                            .deductible(new BigDecimal("10000.00"))
                            .startDate(LocalDate.now().minusMonths(11))
                            .endDate(LocalDate.now().plusMonths(1))
                            .customer(currentUser)
                            .description("Complete property coverage for homeowner protection.")
                            .terms("Structure and contents covered under policy limits.")
                            .coverageDetails("Covers damage from fire, theft, and natural disasters.")
                            .build());
                }

                // 4. Life Policy
                String pNum4 = "POL-2025-0011" + suffix;
                if (!policyRepository.existsByPolicyNumber(pNum4)) {
                    policyRepository.save(Policy.builder()
                            .policyNumber(pNum4)
                            .policyName("Term Life Essential")
                            .policyType(PolicyType.LIFE)
                            .status(PolicyStatus.ACTIVE)
                            .coverageAmount(new BigDecimal("5000000.00"))
                            .premiumAmount(new BigDecimal("18000.00"))
                            .premiumFrequency("ANNUALLY")
                            .deductible(BigDecimal.ZERO)
                            .startDate(LocalDate.now().minusMonths(1))
                            .endDate(LocalDate.now().plusYears(9))
                            .customer(currentUser)
                            .description("Term life coverage for financial family security.")
                            .terms("Pure term insurance policy rules apply.")
                            .coverageDetails("Death benefit paid to listed beneficiaries.")
                            .build());
                }

                log.info("On-the-fly welcome policy package (Health, Motor, Home, Life) created for customer: {}", currentUser.getEmail());
                policies = policyRepository.findByCustomerId(userId, pageable);
            }
        }

        return policies.map(this::mapToResponse);
    }

    @Transactional
    @CacheEvict(value = "policies", key = "#id")
    public PolicyResponse updatePolicy(Long id, PolicyRequest request) {
        Policy policy = policyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Policy", id));

        if (policy.getStatus() == PolicyStatus.CANCELLED) {
            throw new BusinessException("Cannot update a cancelled policy");
        }

        policy.setPolicyName(request.getPolicyName());
        policy.setPolicyType(request.getPolicyType());
        policy.setCoverageAmount(request.getCoverageAmount());
        policy.setPremiumAmount(request.getPremiumAmount());
        policy.setPremiumFrequency(request.getPremiumFrequency());
        policy.setDeductible(request.getDeductible());
        policy.setStartDate(request.getStartDate());
        policy.setEndDate(request.getEndDate());
        policy.setDescription(request.getDescription());
        policy.setTerms(request.getTerms());
        policy.setCoverageDetails(request.getCoverageDetails());

        policyRepository.save(policy);
        return mapToResponse(policy);
    }

    @Transactional
    @CacheEvict(value = "policies", key = "#id")
    public PolicyResponse updatePolicyStatus(Long id, PolicyStatus status) {
        Policy policy = policyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Policy", id));
        policy.setStatus(status);
        policyRepository.save(policy);
        return mapToResponse(policy);
    }

    public List<Policy> getExpiringPolicies(int daysAhead) {
        LocalDate now = LocalDate.now();
        return policyRepository.findExpiringPolicies(now, now.plusDays(daysAhead));
    }

    private void checkPolicyAccess(Policy policy) {
        if (!securityUtils.isAdmin() && !securityUtils.isAdjuster()) {
            Long currentUserId = securityUtils.getCurrentUserId();
            if (!policy.getCustomer().getId().equals(currentUserId)) {
                if (policy.getAgent() == null || !policy.getAgent().getId().equals(currentUserId)) {
                    throw new BusinessException("Access denied to this policy");
                }
            }
        }
    }

    public PolicyResponse mapToResponse(Policy policy) {
        return PolicyResponse.builder()
                .id(policy.getId())
                .policyNumber(policy.getPolicyNumber())
                .policyName(policy.getPolicyName())
                .policyType(policy.getPolicyType())
                .status(policy.getStatus())
                .coverageAmount(policy.getCoverageAmount())
                .premiumAmount(policy.getPremiumAmount())
                .premiumFrequency(policy.getPremiumFrequency())
                .deductible(policy.getDeductible())
                .startDate(policy.getStartDate())
                .endDate(policy.getEndDate())
                .description(policy.getDescription())
                .terms(policy.getTerms())
                .coverageDetails(policy.getCoverageDetails())
                .customer(AuthService.mapToUserResponse(policy.getCustomer()))
                .agent(AuthService.mapToUserResponse(policy.getAgent()))
                .claimsCount(policy.getClaims() != null ? policy.getClaims().size() : 0)
                .createdAt(policy.getCreatedAt())
                .updatedAt(policy.getUpdatedAt())
                .build();
    }
}
