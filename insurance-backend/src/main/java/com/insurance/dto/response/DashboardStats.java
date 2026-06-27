package com.insurance.dto.response;

import lombok.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardStats {
    // Claim stats
    private long totalClaims;
    private long pendingClaims;
    private long approvedClaims;
    private long rejectedClaims;
    private long fraudFlaggedClaims;
    private BigDecimal totalClaimedAmount;
    private BigDecimal totalApprovedAmount;

    // Policy stats
    private long totalPolicies;
    private long activePolicies;
    private long expiredPolicies;

    // User stats
    private long totalCustomers;
    private long totalAgents;

    // Chart data
    private Map<String, Long> claimsByStatus;
    private Map<String, Long> claimsByPolicyType;
    private Map<String, Long> fraudRiskDistribution;
    private List<MonthlyStats> monthlyClaimsData;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MonthlyStats {
        private String month;
        private long claims;
        private BigDecimal amount;
    }
}
