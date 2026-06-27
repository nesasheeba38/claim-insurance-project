package com.insurance.repository;

import com.insurance.entity.Policy;
import com.insurance.enums.PolicyStatus;
import com.insurance.enums.PolicyType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface PolicyRepository extends JpaRepository<Policy, Long> {
    Optional<Policy> findByPolicyNumber(String policyNumber);
    boolean existsByPolicyNumber(String policyNumber);

    Page<Policy> findByCustomerId(Long customerId, Pageable pageable);
    Page<Policy> findByAgentId(Long agentId, Pageable pageable);

    List<Policy> findByCustomerIdAndStatus(Long customerId, PolicyStatus status);

    @Query("SELECT p FROM Policy p WHERE p.customer.id = :customerId " +
           "AND p.status = :status AND p.policyType = :type")
    List<Policy> findByCustomerIdAndStatusAndType(@Param("customerId") Long customerId,
                                                   @Param("status") PolicyStatus status,
                                                   @Param("type") PolicyType type);

    @Query("SELECT p FROM Policy p WHERE p.endDate BETWEEN :start AND :end AND p.status = 'ACTIVE'")
    List<Policy> findExpiringPolicies(@Param("start") LocalDate start, @Param("end") LocalDate end);

    long countByStatus(PolicyStatus status);

    @Query("SELECT p.policyType, COUNT(p) FROM Policy p GROUP BY p.policyType")
    List<Object[]> countByPolicyType();

    @Query("SELECT p FROM Policy p WHERE " +
           "(LOWER(p.policyNumber) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(p.policyName) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Policy> searchPolicies(@Param("search") String search, Pageable pageable);
}
