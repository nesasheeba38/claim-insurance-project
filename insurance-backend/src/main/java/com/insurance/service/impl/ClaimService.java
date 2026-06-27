package com.insurance.service.impl;

import com.insurance.dto.request.ClaimRequest;
import com.insurance.dto.response.ClaimResponse;
import com.insurance.entity.*;
import com.insurance.enums.*;
import com.insurance.exception.*;
import com.insurance.repository.*;
import com.insurance.util.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class ClaimService {

    private final ClaimRepository claimRepository;
    private final PolicyRepository policyRepository;
    private final UserRepository userRepository;
    private final ClaimNoteRepository claimNoteRepository;
    private final ApprovalWorkflowRepository workflowRepository;
    private final SecurityUtils securityUtils;
    private final ClaimNumberGenerator numberGenerator;
    private final FraudDetectionService fraudDetectionService;
    private final NotificationService notificationService;

    @Transactional
    @CacheEvict(value = "claims", allEntries = true)
    public ClaimResponse submitClaim(ClaimRequest request) {
        User currentUser = securityUtils.getCurrentUser();

        Policy policy = policyRepository.findById(request.getPolicyId())
                .orElseThrow(() -> new ResourceNotFoundException("Policy", request.getPolicyId()));

        // Validations
        if (policy.getStatus() != PolicyStatus.ACTIVE) {
            throw new BusinessException("Policy is not active: " + policy.getPolicyNumber());
        }
        if (!policy.getCustomer().getId().equals(currentUser.getId()) && !securityUtils.isAdmin()) {
            throw new BusinessException("You can only submit claims for your own policies");
        }
        if (request.getIncidentDate().isAfter(java.time.LocalDate.now())) {
            throw new BusinessException("Incident date cannot be in the future");
        }
        if (request.getClaimedAmount().compareTo(policy.getCoverageAmount()) > 0) {
            throw new BusinessException("Claimed amount exceeds policy coverage amount");
        }

        String claimNumber = numberGenerator.generate();

        Claim claim = Claim.builder()
                .claimNumber(claimNumber)
                .title(request.getTitle())
                .description(request.getDescription())
                .incidentDate(request.getIncidentDate())
                .incidentLocation(request.getIncidentLocation())
                .status(ClaimStatus.SUBMITTED)
                .claimedAmount(request.getClaimedAmount())
                .customer(currentUser)
                .policy(policy)
                .submittedAt(LocalDateTime.now())
                .build();

        claimRepository.save(claim);

        // Add system note
        addSystemNote(claim, "Claim submitted by customer");

        // Trigger async fraud detection
        try {
            fraudDetectionService.analyzeClaim(claim.getId());
            claim.setStatus(ClaimStatus.FRAUD_CHECK);
            claimRepository.save(claim);
        } catch (Exception e) {
            log.warn("Fraud analysis deferred for claim {}: {}", claimNumber, e.getMessage());
        }

        // Initialize approval workflow
        initializeApprovalWorkflow(claim);

        // Send notification
        notificationService.sendClaimSubmittedNotification(claim);

        log.info("Claim submitted: {} by {}", claimNumber, currentUser.getEmail());
        return mapToResponse(claim);
    }

    public Page<ClaimResponse> getAllClaims(int page, int size, String status, String search) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        if (status != null && !status.isBlank()) {
            ClaimStatus claimStatus = ClaimStatus.valueOf(status.toUpperCase());
            return claimRepository.findByStatus(claimStatus, pageable).map(this::mapToResponse);
        }
        if (search != null && !search.isBlank()) {
            return claimRepository.searchClaims(search, pageable).map(this::mapToResponse);
        }
        return claimRepository.findAll(pageable).map(this::mapToResponse);
    }

    public Page<ClaimResponse> getMyClaims(int page, int size) {
        Long userId = securityUtils.getCurrentUserId();
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return claimRepository.findByCustomerId(userId, pageable).map(this::mapToResponse);
    }

    public Page<ClaimResponse> getAdjusterClaims(int page, int size) {
        Long adjusterId = securityUtils.getCurrentUserId();
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return claimRepository.findByAssignedAdjusterId(adjusterId, pageable).map(this::mapToResponse);
    }

    public ClaimResponse getClaimById(Long id) {
        Claim claim = claimRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Claim", id));
        checkClaimAccess(claim);
        return mapToResponse(claim);
    }

    public ClaimResponse getClaimByNumber(String number) {
        Claim claim = claimRepository.findByClaimNumber(number)
                .orElseThrow(() -> new ResourceNotFoundException("Claim not found: " + number));
        checkClaimAccess(claim);
        return mapToResponse(claim);
    }

    @Transactional
    public ClaimResponse updateClaimStatus(Long id, ClaimStatus newStatus, String reason) {
        Claim claim = claimRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Claim", id));

        ClaimStatus oldStatus = claim.getStatus();
        claim.setStatus(newStatus);

        if (newStatus == ClaimStatus.APPROVED) {
            claim.setApprovedAt(LocalDateTime.now());
        } else if (newStatus == ClaimStatus.SETTLED) {
            claim.setSettledAt(LocalDateTime.now());
            claim.setSettledAmount(claim.getApprovedAmount());
        } else if (newStatus == ClaimStatus.REJECTED) {
            claim.setRejectionReason(reason);
        }

        claimRepository.save(claim);
        addSystemNote(claim, "Status changed from " + oldStatus + " to " + newStatus +
                (reason != null ? " | Reason: " + reason : ""));
        notificationService.sendClaimStatusUpdateNotification(claim);
        return mapToResponse(claim);
    }

    @Transactional
    public ClaimResponse assignAdjuster(Long claimId, Long adjusterId) {
        Claim claim = claimRepository.findById(claimId)
                .orElseThrow(() -> new ResourceNotFoundException("Claim", claimId));
        User adjuster = userRepository.findById(adjusterId)
                .orElseThrow(() -> new ResourceNotFoundException("Adjuster", adjusterId));

        claim.setAssignedAdjuster(adjuster);
        claim.setStatus(ClaimStatus.UNDER_REVIEW);
        claimRepository.save(claim);
        addSystemNote(claim, "Claim assigned to adjuster: " + adjuster.getFullName());

        workflowRepository.findByClaimId(claimId).ifPresent(w -> {
            w.setCurrentApprover(adjuster);
            workflowRepository.save(w);
        });

        return mapToResponse(claim);
    }

    @Transactional
    public ClaimResponse setApprovedAmount(Long claimId, java.math.BigDecimal amount) {
        Claim claim = claimRepository.findById(claimId)
                .orElseThrow(() -> new ResourceNotFoundException("Claim", claimId));
        if (amount.compareTo(claim.getClaimedAmount()) > 0) {
            throw new BusinessException("Approved amount cannot exceed claimed amount");
        }
        claim.setApprovedAmount(amount);
        claimRepository.save(claim);
        return mapToResponse(claim);
    }

    public void addNote(Long claimId, String content, String noteType) {
        Claim claim = claimRepository.findById(claimId)
                .orElseThrow(() -> new ResourceNotFoundException("Claim", claimId));
        ClaimNote note = ClaimNote.builder()
                .claim(claim)
                .content(content)
                .noteType(noteType)
                .createdBy(securityUtils.getCurrentUser())
                .build();
        claimNoteRepository.save(note);
    }

    public List<ClaimNote> getClaimNotes(Long claimId) {
        return claimNoteRepository.findByClaimIdOrderByCreatedAtDesc(claimId);
    }

    private void checkClaimAccess(Claim claim) {
        if (!securityUtils.isAdmin() && !securityUtils.isAdjuster()) {
            Long currentUserId = securityUtils.getCurrentUserId();
            if (!claim.getCustomer().getId().equals(currentUserId)) {
                throw new BusinessException("Access denied to this claim");
            }
        }
    }

    private void addSystemNote(Claim claim, String message) {
        ClaimNote note = ClaimNote.builder()
                .claim(claim)
                .content(message)
                .noteType("SYSTEM")
                .build();
        claimNoteRepository.save(note);
    }

    @Transactional
    private void initializeApprovalWorkflow(Claim claim) {
        ApprovalWorkflow workflow = ApprovalWorkflow.builder()
                .claim(claim)
                .status(ApprovalStatus.PENDING)
                .currentStep(1)
                .totalSteps(3)
                .currentStepName("Initial Review")
                .build();
        workflowRepository.save(workflow);
    }

    public ClaimResponse mapToResponse(Claim claim) {
        return ClaimResponse.builder()
                .id(claim.getId())
                .claimNumber(claim.getClaimNumber())
                .title(claim.getTitle())
                .description(claim.getDescription())
                .incidentDate(claim.getIncidentDate())
                .incidentLocation(claim.getIncidentLocation())
                .status(claim.getStatus())
                .claimedAmount(claim.getClaimedAmount())
                .approvedAmount(claim.getApprovedAmount())
                .settledAmount(claim.getSettledAmount())
                .fraudRiskLevel(claim.getFraudRiskLevel())
                .fraudScore(claim.getFraudScore())
                .fraudFlagged(claim.isFraudFlagged())
                .rejectionReason(claim.getRejectionReason())
                .customer(AuthService.mapToUserResponse(claim.getCustomer()))
                .policy(claim.getPolicy() != null ? buildPolicySummary(claim.getPolicy()) : null)
                .assignedAdjuster(AuthService.mapToUserResponse(claim.getAssignedAdjuster()))
                .submittedAt(claim.getSubmittedAt())
                .approvedAt(claim.getApprovedAt())
                .createdAt(claim.getCreatedAt())
                .updatedAt(claim.getUpdatedAt())
                .build();
    }

    private com.insurance.dto.response.PolicyResponse buildPolicySummary(Policy p) {
        return com.insurance.dto.response.PolicyResponse.builder()
                .id(p.getId())
                .policyNumber(p.getPolicyNumber())
                .policyName(p.getPolicyName())
                .policyType(p.getPolicyType())
                .status(p.getStatus())
                .coverageAmount(p.getCoverageAmount())
                .build();
    }
}
