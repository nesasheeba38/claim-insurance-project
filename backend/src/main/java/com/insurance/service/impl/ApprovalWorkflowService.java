package com.insurance.service.impl;

import com.insurance.dto.response.ApiResponse;
import com.insurance.entity.*;
import com.insurance.enums.*;
import com.insurance.exception.*;
import com.insurance.repository.*;
import com.insurance.util.SecurityUtils;
import lombok.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class ApprovalWorkflowService {

    private final ApprovalWorkflowRepository workflowRepository;
    private final ApprovalStepRepository stepRepository;
    private final ClaimRepository claimRepository;
    private final SecurityUtils securityUtils;
    private final NotificationService notificationService;

    public Map<String, Object> getWorkflowByClaim(Long claimId) {
        ApprovalWorkflow workflow = workflowRepository.findByClaimId(claimId)
                .orElseThrow(() -> new ResourceNotFoundException("Workflow not found for claim: " + claimId));
        return buildWorkflowMap(workflow);
    }

    public Page<Map<String, Object>> getPendingApprovals(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return workflowRepository.findByStatus(ApprovalStatus.PENDING, pageable)
                .map(this::buildWorkflowMap);
    }

    public Page<Map<String, Object>> getMyPendingApprovals(int page, int size) {
        Long userId = securityUtils.getCurrentUserId();
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return workflowRepository.findByCurrentApproverId(userId, pageable)
                .map(this::buildWorkflowMap);
    }

    @Transactional
    public Map<String, Object> processApproval(Long workflowId, String action,
                                               BigDecimal recommendedAmount, String comments) {
        ApprovalWorkflow workflow = workflowRepository.findById(workflowId)
                .orElseThrow(() -> new ResourceNotFoundException("Workflow", workflowId));

        if (workflow.getStatus() != ApprovalStatus.PENDING) {
            throw new BusinessException("Workflow is not in PENDING state");
        }

        User currentUser = securityUtils.getCurrentUser();
        ApprovalStatus stepStatus = ApprovalStatus.valueOf(action.toUpperCase());

        // Record this step
        ApprovalStep step = ApprovalStep.builder()
                .workflow(workflow)
                .stepNumber(workflow.getCurrentStep())
                .stepName(workflow.getCurrentStepName())
                .status(stepStatus)
                .approver(currentUser)
                .comments(comments)
                .actionTakenAt(LocalDateTime.now())
                .build();
        stepRepository.save(step);

        Claim claim = workflow.getClaim();

        if (stepStatus == ApprovalStatus.REJECTED) {
            workflow.setStatus(ApprovalStatus.REJECTED);
            workflow.setComments(comments);
            workflow.setCompletedAt(LocalDateTime.now());
            claim.setStatus(ClaimStatus.REJECTED);
            claim.setRejectionReason(comments);
        } else if (stepStatus == ApprovalStatus.APPROVED) {
            if (workflow.getCurrentStep() < workflow.getTotalSteps()) {
                // Move to next step
                workflow.setCurrentStep(workflow.getCurrentStep() + 1);
                workflow.setCurrentStepName(getStepName(workflow.getCurrentStep()));
            } else {
                // Final approval
                workflow.setStatus(ApprovalStatus.APPROVED);
                workflow.setCompletedAt(LocalDateTime.now());
                if (recommendedAmount != null) {
                    workflow.setRecommendedAmount(recommendedAmount);
                    claim.setApprovedAmount(recommendedAmount);
                }
                claim.setStatus(ClaimStatus.APPROVED);
                claim.setApprovedAt(LocalDateTime.now());
            }
        } else if (stepStatus == ApprovalStatus.ESCALATED) {
            workflow.setStatus(ApprovalStatus.ESCALATED);
            workflow.setComments("Escalated: " + comments);
        }

        workflowRepository.save(workflow);
        claimRepository.save(claim);
        notificationService.sendClaimStatusUpdateNotification(claim);

        log.info("Approval action '{}' on workflow {} by {}", action, workflowId, currentUser.getEmail());
        return buildWorkflowMap(workflow);
    }

    @Transactional
    public Map<String, Object> assignApprover(Long workflowId, Long approverId) {
        ApprovalWorkflow workflow = workflowRepository.findById(workflowId)
                .orElseThrow(() -> new ResourceNotFoundException("Workflow", workflowId));
        User approver = new User();
        approver.setId(approverId);
        workflow.setCurrentApprover(approver);
        workflowRepository.save(workflow);
        return buildWorkflowMap(workflow);
    }

    private String getStepName(int step) {
        return switch (step) {
            case 1 -> "Initial Review";
            case 2 -> "Senior Adjuster Review";
            case 3 -> "Manager Approval";
            default -> "Step " + step;
        };
    }

    private Map<String, Object> buildWorkflowMap(ApprovalWorkflow w) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", w.getId());
        map.put("claimId", w.getClaim().getId());
        map.put("claimNumber", w.getClaim().getClaimNumber());
        map.put("status", w.getStatus());
        map.put("currentStep", w.getCurrentStep());
        map.put("totalSteps", w.getTotalSteps());
        map.put("currentStepName", w.getCurrentStepName());
        map.put("recommendedAmount", w.getRecommendedAmount());
        map.put("comments", w.getComments());
        map.put("dueDate", w.getDueDate());
        map.put("completedAt", w.getCompletedAt());
        map.put("createdAt", w.getCreatedAt());
        if (w.getCurrentApprover() != null) {
            map.put("currentApprover", AuthService.mapToUserResponse(w.getCurrentApprover()));
        }
        return map;
    }
}
