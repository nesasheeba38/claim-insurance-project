package com.insurance.controller;

import com.insurance.dto.request.PolicyRequest;
import com.insurance.dto.response.*;
import com.insurance.enums.PolicyStatus;
import com.insurance.service.impl.PolicyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/policies")
@RequiredArgsConstructor
@Tag(name = "Policy Management", description = "Create and manage insurance policies")
public class PolicyController {

    private final PolicyService policyService;

    @PostMapping
    @Operation(summary = "Create a new policy")
    @PreAuthorize("hasAnyRole('ADMIN','AGENT')")
    public ResponseEntity<ApiResponse<PolicyResponse>> createPolicy(@Valid @RequestBody PolicyRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Policy created", policyService.createPolicy(request)));
    }

    @GetMapping
    @Operation(summary = "Get all policies (admin/agent)")
    @PreAuthorize("hasAnyRole('ADMIN','AGENT','ADJUSTER')")
    public ResponseEntity<ApiResponse<Page<PolicyResponse>>> getAllPolicies(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search) {
        return ResponseEntity.ok(ApiResponse.success(policyService.getAllPolicies(page, size, search)));
    }

    @GetMapping("/my")
    @Operation(summary = "Get current user's policies")
    public ResponseEntity<ApiResponse<Page<PolicyResponse>>> getMyPolicies(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success(policyService.getMyPolicies(page, size)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get policy by ID")
    public ResponseEntity<ApiResponse<PolicyResponse>> getPolicyById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(policyService.getPolicyById(id)));
    }

    @GetMapping("/number/{policyNumber}")
    @Operation(summary = "Get policy by policy number")
    public ResponseEntity<ApiResponse<PolicyResponse>> getPolicyByNumber(@PathVariable String policyNumber) {
        return ResponseEntity.ok(ApiResponse.success(policyService.getPolicyByNumber(policyNumber)));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a policy")
    @PreAuthorize("hasAnyRole('ADMIN','AGENT')")
    public ResponseEntity<ApiResponse<PolicyResponse>> updatePolicy(
            @PathVariable Long id, @Valid @RequestBody PolicyRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Policy updated", policyService.updatePolicy(id, request)));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Update policy status")
    @PreAuthorize("hasAnyRole('ADMIN','AGENT')")
    public ResponseEntity<ApiResponse<PolicyResponse>> updateStatus(
            @PathVariable Long id, @RequestParam PolicyStatus status) {
        return ResponseEntity.ok(ApiResponse.success("Status updated", policyService.updatePolicyStatus(id, status)));
    }
}
