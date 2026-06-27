package com.insurance.config;

import com.insurance.entity.User;
import com.insurance.entity.Policy;
import com.insurance.entity.Claim;
import com.insurance.enums.Role;
import com.insurance.enums.PolicyType;
import com.insurance.enums.PolicyStatus;
import com.insurance.enums.ClaimStatus;
import com.insurance.enums.FraudRiskLevel;
import com.insurance.repository.UserRepository;
import com.insurance.repository.PolicyRepository;
import com.insurance.repository.ClaimRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PolicyRepository policyRepository;
    private final ClaimRepository claimRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        seedUser("admin@insurance.com",    "Admin123!",    "System",  "Admin",   Role.ADMIN);
        seedUser("agent@insurance.com",    "Agent123!",    "John",    "Agent",   Role.AGENT);
        seedUser("adjuster@insurance.com", "Adjuster123!", "Jane",    "Adjuster",Role.ADJUSTER);
        seedUser("customer@insurance.com", "Customer123!", "Alice",   "Customer",Role.CUSTOMER);

        User customer = userRepository.findByEmail("customer@insurance.com").orElse(null);
        User agent = userRepository.findByEmail("agent@insurance.com").orElse(null);
        User adjuster = userRepository.findByEmail("adjuster@insurance.com").orElse(null);

        if (customer != null) {
            Policy healthPolicy = seedPolicy(
                    "POL-HEALTH-001",
                    "Family Health Premium Plus",
                    PolicyType.HEALTH,
                    PolicyStatus.ACTIVE,
                    new BigDecimal("500000.00"),
                    new BigDecimal("12000.00"),
                    "ANNUALLY",
                    new BigDecimal("5000.00"),
                    LocalDate.now().minusMonths(6),
                    LocalDate.now().plusMonths(6),
                    customer,
                    agent
            );

            Policy autoPolicy = seedPolicy(
                    "POL-AUTO-002",
                    "Super Auto Protect Plus",
                    PolicyType.AUTO,
                    PolicyStatus.ACTIVE,
                    new BigDecimal("800000.00"),
                    new BigDecimal("15000.00"),
                    "ANNUALLY",
                    new BigDecimal("2000.00"),
                    LocalDate.now().minusMonths(3),
                    LocalDate.now().plusMonths(9),
                    customer,
                    agent
            );

            Policy homePolicy = seedPolicy(
                    "POL-HOME-003",
                    "Secure Home Elite Plan",
                    PolicyType.HOME,
                    PolicyStatus.ACTIVE,
                    new BigDecimal("2000000.00"),
                    new BigDecimal("25000.00"),
                    "ANNUALLY",
                    new BigDecimal("10000.00"),
                    LocalDate.now().minusMonths(11),
                    LocalDate.now().plusMonths(1),
                    customer,
                    agent
            );

            if (healthPolicy != null) {
                seedClaim(
                        "CLM-HEALTH-001",
                        "Emergency Appendectomy",
                        "Patient was admitted for emergency appendicitis surgery at City Hospital.",
                        LocalDate.now().minusDays(30),
                        ClaimStatus.SETTLED,
                        new BigDecimal("45000.00"),
                        new BigDecimal("40000.00"),
                        FraudRiskLevel.LOW,
                        new BigDecimal("0.0520"),
                        "Standard medical claim. Verification passed.",
                        false,
                        customer,
                        healthPolicy,
                        adjuster
                );

                seedClaim(
                        "CLM-HEALTH-002",
                        "Dental Root Canal Treatment",
                        "Claim for root canal treatment and dental capping.",
                        LocalDate.now().minusDays(10),
                        ClaimStatus.SUBMITTED,
                        new BigDecimal("12000.00"),
                        null,
                        FraudRiskLevel.LOW,
                        new BigDecimal("0.1240"),
                        "Routine check pending.",
                        false,
                        customer,
                        healthPolicy,
                        adjuster
                );
            }

            if (autoPolicy != null) {
                seedClaim(
                        "CLM-AUTO-001",
                        "Rear-End Collision Repair",
                        "Vehicle was rear-ended at a traffic signal. Front driver fender and bumper damaged.",
                        LocalDate.now().minusDays(20),
                        ClaimStatus.APPROVED,
                        new BigDecimal("75000.00"),
                        new BigDecimal("72000.00"),
                        FraudRiskLevel.LOW,
                        new BigDecimal("0.0810"),
                        "Accident report verified.",
                        false,
                        customer,
                        autoPolicy,
                        adjuster
                );

                seedClaim(
                        "CLM-AUTO-002",
                        "Multiple Vehicle Accident Claim",
                        "Suspicious claim submitted for severe damage. Third-party liability claims. Potential fake accident report.",
                        LocalDate.now().minusDays(5),
                        ClaimStatus.FRAUD_CHECK,
                        new BigDecimal("350000.00"),
                        null,
                        FraudRiskLevel.HIGH,
                        new BigDecimal("0.8950"),
                        "High claim amount shortly after policy start. Discrepancies in crash location description.",
                        true,
                        customer,
                        autoPolicy,
                        adjuster
                );
            }
        }

        log.info("Data seeding complete.");
    }

    private void seedUser(String email, String password, String first, String last, Role role) {
        if (!userRepository.existsByEmail(email)) {
            userRepository.save(User.builder()
                    .email(email)
                    .password(passwordEncoder.encode(password))
                    .firstName(first)
                    .lastName(last)
                    .role(role)
                    .enabled(true)
                    .accountNonLocked(true)
                    .build());
            log.info("Created seed user: {} ({})", email, role);
        }
    }

    private Policy seedPolicy(String policyNumber, String policyName, PolicyType type, PolicyStatus status,
                              BigDecimal coverage, BigDecimal premium, String frequency, BigDecimal deductible,
                              LocalDate start, LocalDate end, User customer, User agent) {
        if (!policyRepository.existsByPolicyNumber(policyNumber)) {
            Policy policy = policyRepository.save(Policy.builder()
                    .policyNumber(policyNumber)
                    .policyName(policyName)
                    .policyType(type)
                    .status(status)
                    .coverageAmount(coverage)
                    .premiumAmount(premium)
                    .premiumFrequency(frequency)
                    .deductible(deductible)
                    .startDate(start)
                    .endDate(end)
                    .customer(customer)
                    .agent(agent)
                    .description("Standard " + type + " policy")
                    .terms("All standard rules apply.")
                    .coverageDetails("Fully covers standard " + type + " events.")
                    .build());
            log.info("Created seed policy: {} for {}", policyNumber, customer.getEmail());
            return policy;
        }
        return policyRepository.findByPolicyNumber(policyNumber).orElse(null);
    }

    private void seedClaim(String claimNumber, String title, String description, LocalDate incidentDate,
                           ClaimStatus status, BigDecimal claimedAmount, BigDecimal approvedAmount,
                           FraudRiskLevel risk, BigDecimal fraudScore, String fraudReasons, boolean fraudFlagged,
                           User customer, Policy policy, User adjuster) {
        if (!claimRepository.existsByClaimNumber(claimNumber)) {
            claimRepository.save(Claim.builder()
                    .claimNumber(claimNumber)
                    .title(title)
                    .description(description)
                    .incidentDate(incidentDate)
                    .incidentLocation("Main St, Metropolis")
                    .status(status)
                    .claimedAmount(claimedAmount)
                    .approvedAmount(approvedAmount)
                    .settledAmount(status == ClaimStatus.SETTLED ? approvedAmount : null)
                    .fraudRiskLevel(risk)
                    .fraudScore(fraudScore)
                    .fraudReasons(fraudReasons)
                    .fraudFlagged(fraudFlagged)
                    .documentsVerified(true)
                    .policyValid(true)
                    .submittedAt(LocalDateTime.now().minusDays(15))
                    .customer(customer)
                    .policy(policy)
                    .assignedAdjuster(adjuster)
                    .build());
            log.info("Created seed claim: {} on policy {}", claimNumber, policy.getPolicyNumber());
        }
    }
}
