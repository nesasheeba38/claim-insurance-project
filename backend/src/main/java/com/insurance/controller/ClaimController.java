package com.insurance.controller;

import com.insurance.dto.request.ClaimRequest;
import com.insurance.dto.response.*;
import com.insurance.enums.ClaimStatus;
import com.insurance.service.impl.ClaimService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/claims")
@RequiredArgsConstructor
@Tag(name = "Claim Management", description = "Submit and manage insurance claims")
public class ClaimController {

    private final ClaimService claimService;

    @PostMapping
    @Operation(summary = "Submit a new claim")
    public ResponseEntity<ApiResponse<ClaimResponse>> submitClaim(@Valid @RequestBody ClaimRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Claim submitted", claimService.submitClaim(request)));
    }

    @GetMapping
    @Operation(summary = "Get all claims (admin/adjuster)")
    @PreAuthorize("hasAnyRole('ADMIN','ADJUSTER','AGENT')")
    public ResponseEntity<ApiResponse<Page<ClaimResponse>>> getAllClaims(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String search) {
        return ResponseEntity.ok(ApiResponse.success(claimService.getAllClaims(page, size, status, search)));
    }

    @GetMapping("/my")
    @Operation(summary = "Get current user's claims")
    public ResponseEntity<ApiResponse<Page<ClaimResponse>>> getMyClaims(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success(claimService.getMyClaims(page, size)));
    }

    @GetMapping("/adjuster")
    @Operation(summary = "Get claims assigned to current adjuster")
    @PreAuthorize("hasAnyRole('ADMIN','ADJUSTER')")
    public ResponseEntity<ApiResponse<Page<ClaimResponse>>> getAdjusterClaims(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success(claimService.getAdjusterClaims(page, size)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get claim by ID")
    public ResponseEntity<ApiResponse<ClaimResponse>> getClaimById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(claimService.getClaimById(id)));
    }

    @GetMapping("/number/{claimNumber}")
    @Operation(summary = "Get claim by claim number")
    public ResponseEntity<ApiResponse<ClaimResponse>> getByNumber(@PathVariable String claimNumber) {
        return ResponseEntity.ok(ApiResponse.success(claimService.getClaimByNumber(claimNumber)));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Update claim status")
    @PreAuthorize("hasAnyRole('ADMIN','ADJUSTER')")
    public ResponseEntity<ApiResponse<ClaimResponse>> updateStatus(
            @PathVariable Long id,
            @RequestParam ClaimStatus status,
            @RequestParam(required = false) String reason) {
        return ResponseEntity.ok(ApiResponse.success("Status updated",
                claimService.updateClaimStatus(id, status, reason)));
    }

    @PatchMapping("/{id}/assign-adjuster")
    @Operation(summary = "Assign adjuster to a claim")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<ApiResponse<ClaimResponse>> assignAdjuster(
            @PathVariable Long id, @RequestParam Long adjusterId) {
        return ResponseEntity.ok(ApiResponse.success("Adjuster assigned",
                claimService.assignAdjuster(id, adjusterId)));
    }

    @PatchMapping("/{id}/approved-amount")
    @Operation(summary = "Set approved amount")
    @PreAuthorize("hasAnyRole('ADMIN','ADJUSTER')")
    public ResponseEntity<ApiResponse<ClaimResponse>> setApprovedAmount(
            @PathVariable Long id, @RequestParam BigDecimal amount) {
        return ResponseEntity.ok(ApiResponse.success("Amount set",
                claimService.setApprovedAmount(id, amount)));
    }

    @PostMapping("/{id}/notes")
    @Operation(summary = "Add a note to a claim")
    @PreAuthorize("hasAnyRole('ADMIN','ADJUSTER')")
    public ResponseEntity<ApiResponse<Void>> addNote(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        claimService.addNote(id, body.get("content"), body.getOrDefault("noteType", "INTERNAL"));
        return ResponseEntity.ok(ApiResponse.success("Note added", null));
    }

    @GetMapping("/{id}/notes")
    @Operation(summary = "Get claim notes")
    public ResponseEntity<ApiResponse<?>> getNotes(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(claimService.getClaimNotes(id)));
    }
}
