package com.insurance.repository;

import com.insurance.entity.Claim;
import com.insurance.enums.ClaimStatus;
import com.insurance.enums.FraudRiskLevel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ClaimRepository extends JpaRepository<Claim, Long> {
    Optional<Claim> findByClaimNumber(String claimNumber);
    boolean existsByClaimNumber(String claimNumber);

    Page<Claim> findByCustomerId(Long customerId, Pageable pageable);
    Page<Claim> findByPolicyId(Long policyId, Pageable pageable);
    Page<Claim> findByAssignedAdjusterId(Long adjusterId, Pageable pageable);

    Page<Claim> findByStatus(ClaimStatus status, Pageable pageable);
    Page<Claim> findByFraudRiskLevel(FraudRiskLevel riskLevel, Pageable pageable);

    List<Claim> findByFraudFlaggedTrueAndStatusNot(ClaimStatus status);

    @Query("SELECT c FROM Claim c WHERE c.customer.id = :customerId AND c.status = :status")
    List<Claim> findByCustomerIdAndStatus(@Param("customerId") Long customerId, @Param("status") ClaimStatus status);

    long countByStatus(ClaimStatus status);
    long countByFraudFlaggedTrue();
    long countByFraudRiskLevel(FraudRiskLevel level);

    @Query("SELECT SUM(c.claimedAmount) FROM Claim c WHERE c.status = 'SUBMITTED'")
    BigDecimal sumPendingClaimAmount();

    @Query("SELECT SUM(c.approvedAmount) FROM Claim c WHERE c.status IN ('APPROVED', 'SETTLED')")
    BigDecimal sumApprovedClaimAmount();

    @Query("SELECT c.status, COUNT(c) FROM Claim c GROUP BY c.status")
    List<Object[]> countByStatus();

    @Query("SELECT c.policy.policyType, COUNT(c), SUM(c.claimedAmount) FROM Claim c GROUP BY c.policy.policyType")
    List<Object[]> claimStatsByPolicyType();

    @Query("SELECT c FROM Claim c WHERE c.createdAt BETWEEN :start AND :end")
    List<Claim> findByCreatedAtBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Query("SELECT c FROM Claim c WHERE " +
           "(LOWER(c.claimNumber) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(c.title) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Claim> searchClaims(@Param("search") String search, Pageable pageable);

    @Query("SELECT COUNT(c) FROM Claim c WHERE c.customer.id = :customerId")
    long countByCustomerId(@Param("customerId") Long customerId);

    @Query("SELECT COUNT(c) FROM Claim c WHERE c.customer.id = :customerId " +
           "AND c.createdAt > :since AND c.status != 'REJECTED'")
    long countRecentClaimsByCustomer(@Param("customerId") Long customerId, @Param("since") LocalDateTime since);
}
