package com.insurance.service.impl;

import com.insurance.dto.response.DashboardStats;
import com.insurance.entity.Claim;
import com.insurance.enums.*;
import com.insurance.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AnalyticsService {

    private final ClaimRepository claimRepository;
    private final PolicyRepository policyRepository;
    private final UserRepository userRepository;
    private final FraudDetectionResultRepository fraudRepository;

    @Cacheable(value = "dashboard", key = "'admin-stats'")
    public DashboardStats getAdminDashboard() {
        // Claim counts
        long totalClaims = claimRepository.count();
        long pendingClaims = claimRepository.countByStatus(ClaimStatus.SUBMITTED)
                + claimRepository.countByStatus(ClaimStatus.UNDER_REVIEW)
                + claimRepository.countByStatus(ClaimStatus.UNDER_VERIFICATION);
        long approvedClaims = claimRepository.countByStatus(ClaimStatus.APPROVED)
                + claimRepository.countByStatus(ClaimStatus.SETTLED);
        long rejectedClaims = claimRepository.countByStatus(ClaimStatus.REJECTED);
        long fraudFlagged = claimRepository.countByFraudFlaggedTrue();

        // Amounts
        BigDecimal totalClaimed = claimRepository.sumPendingClaimAmount();
        BigDecimal totalApproved = claimRepository.sumApprovedClaimAmount();

        // Policy counts
        long totalPolicies = policyRepository.count();
        long activePolicies = policyRepository.countByStatus(PolicyStatus.ACTIVE);
        long expiredPolicies = policyRepository.countByStatus(PolicyStatus.EXPIRED);

        // User counts
        long totalCustomers = userRepository.countByRole(Role.CUSTOMER);
        long totalAgents = userRepository.countByRole(Role.AGENT);

        // Claims by status
        Map<String, Long> claimsByStatus = new LinkedHashMap<>();
        for (ClaimStatus s : ClaimStatus.values()) {
            long cnt = claimRepository.countByStatus(s);
            if (cnt > 0) claimsByStatus.put(s.name(), cnt);
        }

        // Claims by policy type
        Map<String, Long> claimsByPolicyType = new LinkedHashMap<>();
        List<Object[]> typeStats = claimRepository.claimStatsByPolicyType();
        for (Object[] row : typeStats) {
            claimsByPolicyType.put(row[0].toString(), (Long) row[1]);
        }

        // Fraud risk distribution
        Map<String, Long> fraudDist = new LinkedHashMap<>();
        for (FraudRiskLevel level : FraudRiskLevel.values()) {
            fraudDist.put(level.name(), claimRepository.countByFraudRiskLevel(level));
        }

        // Monthly claims data (last 6 months)
        List<DashboardStats.MonthlyStats> monthlyData = buildMonthlyStats();

        return DashboardStats.builder()
                .totalClaims(totalClaims)
                .pendingClaims(pendingClaims)
                .approvedClaims(approvedClaims)
                .rejectedClaims(rejectedClaims)
                .fraudFlaggedClaims(fraudFlagged)
                .totalClaimedAmount(totalClaimed != null ? totalClaimed : BigDecimal.ZERO)
                .totalApprovedAmount(totalApproved != null ? totalApproved : BigDecimal.ZERO)
                .totalPolicies(totalPolicies)
                .activePolicies(activePolicies)
                .expiredPolicies(expiredPolicies)
                .totalCustomers(totalCustomers)
                .totalAgents(totalAgents)
                .claimsByStatus(claimsByStatus)
                .claimsByPolicyType(claimsByPolicyType)
                .fraudRiskDistribution(fraudDist)
                .monthlyClaimsData(monthlyData)
                .build();
    }

    public Map<String, Object> getCustomerDashboard(Long customerId) {
        long totalClaims = claimRepository.countByCustomerId(customerId);
        long pendingClaims = claimRepository.findByCustomerIdAndStatus(customerId, ClaimStatus.SUBMITTED).size()
                + claimRepository.findByCustomerIdAndStatus(customerId, ClaimStatus.UNDER_REVIEW).size();
        long approvedClaims = claimRepository.findByCustomerIdAndStatus(customerId, ClaimStatus.APPROVED).size()
                + claimRepository.findByCustomerIdAndStatus(customerId, ClaimStatus.SETTLED).size();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("totalClaims", totalClaims);
        result.put("pendingClaims", pendingClaims);
        result.put("approvedClaims", approvedClaims);
        result.put("activePolicies", policyRepository.findByCustomerIdAndStatus(customerId, PolicyStatus.ACTIVE).size());
        return result;
    }

    public Map<String, Object> getClaimsAnalytics(String period) {
        LocalDateTime from = switch (period) {
            case "7d"  -> LocalDateTime.now().minusDays(7);
            case "30d" -> LocalDateTime.now().minusDays(30);
            case "90d" -> LocalDateTime.now().minusDays(90);
            case "1y"  -> LocalDateTime.now().minusYears(1);
            default    -> LocalDateTime.now().minusDays(30);
        };

        List<Claim> claims = claimRepository.findByCreatedAtBetween(from, LocalDateTime.now());

        Map<String, Long> byStatus = claims.stream()
                .collect(Collectors.groupingBy(c -> c.getStatus().name(), Collectors.counting()));

        Map<String, Long> byType = claims.stream()
                .collect(Collectors.groupingBy(
                        c -> c.getPolicy().getPolicyType().name(), Collectors.counting()));

        BigDecimal totalClaimed = claims.stream()
                .map(Claim::getClaimedAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalApproved = claims.stream()
                .map(Claim::getApprovedAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("period", period);
        result.put("totalClaims", claims.size());
        result.put("byStatus", byStatus);
        result.put("byPolicyType", byType);
        result.put("totalClaimedAmount", totalClaimed);
        result.put("totalApprovedAmount", totalApproved);
        result.put("fraudFlagged", claims.stream().filter(Claim::isFraudFlagged).count());
        return result;
    }

    public Map<String, Object> getFraudAnalytics() {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("totalFraudFlagged", claimRepository.countByFraudFlaggedTrue());
        result.put("lowRisk", fraudRepository.countByRiskLevel(FraudRiskLevel.LOW));
        result.put("mediumRisk", fraudRepository.countByRiskLevel(FraudRiskLevel.MEDIUM));
        result.put("highRisk", fraudRepository.countByRiskLevel(FraudRiskLevel.HIGH));
        result.put("criticalRisk", fraudRepository.countByRiskLevel(FraudRiskLevel.CRITICAL));
        result.put("pendingManualReview",
                fraudRepository.findByManualReviewRequiredTrueAndReviewedFalse(
                        org.springframework.data.domain.PageRequest.of(0, 1)).getTotalElements());
        return result;
    }

    private List<DashboardStats.MonthlyStats> buildMonthlyStats() {
        List<DashboardStats.MonthlyStats> stats = new ArrayList<>();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MMM yyyy");
        for (int i = 5; i >= 0; i--) {
            LocalDateTime monthStart = LocalDateTime.now().minusMonths(i).withDayOfMonth(1).withHour(0).withMinute(0);
            LocalDateTime monthEnd   = monthStart.plusMonths(1);
            List<Claim> monthlyClaims = claimRepository.findByCreatedAtBetween(monthStart, monthEnd);
            BigDecimal amount = monthlyClaims.stream()
                    .map(Claim::getClaimedAmount)
                    .filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            stats.add(DashboardStats.MonthlyStats.builder()
                    .month(monthStart.format(fmt))
                    .claims(monthlyClaims.size())
                    .amount(amount)
                    .build());
        }
        return stats;
    }
}
