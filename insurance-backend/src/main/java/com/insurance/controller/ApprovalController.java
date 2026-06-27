package com.insurance.controller;

import com.insurance.dto.response.ApiResponse;
import com.insurance.service.impl.ApprovalWorkflowService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/approval")
@RequiredArgsConstructor
@Tag(name = "Approval Workflow", description = "Manage claim approval workflows")
@PreAuthorize("hasAnyRole('ADMIN','ADJUSTER')")
public class ApprovalController {

    private final ApprovalWorkflowService workflowService;

    @GetMapping("/claims/{claimId}")
    @Operation(summary = "Get workflow for a claim")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getWorkflow(@PathVariable Long claimId) {
        return ResponseEntity.ok(ApiResponse.success(workflowService.getWorkflowByClaim(claimId)));
    }

    @GetMapping("/pending")
    @Operation(summary = "Get all pending approvals")
    public ResponseEntity<ApiResponse<Page<Map<String, Object>>>> getPendingApprovals(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success(workflowService.getPendingApprovals(page, size)));
    }

    @GetMapping("/my")
    @Operation(summary = "Get approvals assigned to current user")
    public ResponseEntity<ApiResponse<Page<Map<String, Object>>>> getMyApprovals(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success(workflowService.getMyPendingApprovals(page, size)));
    }

    @PostMapping("/{workflowId}/process")
    @Operation(summary = "Process approval action (APPROVED/REJECTED/ESCALATED)")
    public ResponseEntity<ApiResponse<Map<String, Object>>> processApproval(
            @PathVariable Long workflowId,
            @RequestParam String action,
            @RequestParam(required = false) BigDecimal recommendedAmount,
            @RequestParam(required = false) String comments) {
        return ResponseEntity.ok(ApiResponse.success("Action processed",
                workflowService.processApproval(workflowId, action, recommendedAmount, comments)));
    }

    @PatchMapping("/{workflowId}/assign")
    @Operation(summary = "Assign approver to workflow")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> assignApprover(
            @PathVariable Long workflowId, @RequestParam Long approverId) {
        return ResponseEntity.ok(ApiResponse.success("Approver assigned",
                workflowService.assignApprover(workflowId, approverId)));
    }
}
