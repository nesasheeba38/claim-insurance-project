package com.insurance.repository;

import com.insurance.entity.ApprovalWorkflow;
import com.insurance.enums.ApprovalStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ApprovalWorkflowRepository extends JpaRepository<ApprovalWorkflow, Long> {
    Optional<ApprovalWorkflow> findByClaimId(Long claimId);
    Page<ApprovalWorkflow> findByCurrentApproverId(Long approverId, Pageable pageable);
    Page<ApprovalWorkflow> findByStatus(ApprovalStatus status, Pageable pageable);
    long countByStatus(ApprovalStatus status);
}
