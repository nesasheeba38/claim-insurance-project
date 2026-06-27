package com.insurance.controller;

import com.insurance.dto.response.*;
import com.insurance.service.impl.FraudDetectionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/fraud")
@RequiredArgsConstructor
@Tag(name = "Fraud Detection", description = "Fraud detection and review endpoints")
@PreAuthorize("hasAnyRole('ADMIN','ADJUSTER')")
public class FraudController {

    private final FraudDetectionService fraudDetectionService;

    @PostMapping("/analyze/{claimId}")
    @Operation(summary = "Trigger fraud analysis for a claim")
    public ResponseEntity<ApiResponse<FraudDetectionResponse>> analyzeClaim(@PathVariable Long claimId) {
        return ResponseEntity.ok(ApiResponse.success(fraudDetectionService.analyzeClaim(claimId)));
    }

    @GetMapping("/claims/{claimId}")
    @Operation(summary = "Get fraud result for a claim")
    public ResponseEntity<ApiResponse<FraudDetectionResponse>> getFraudResult(@PathVariable Long claimId) {
        return ResponseEntity.ok(ApiResponse.success(fraudDetectionService.getFraudResult(claimId)));
    }

    @GetMapping("/high-risk")
    @Operation(summary = "Get high risk claims")
    public ResponseEntity<ApiResponse<Page<FraudDetectionResponse>>> getHighRisk(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success(fraudDetectionService.getHighRiskClaims(page, size)));
    }

    @GetMapping("/pending-review")
    @Operation(summary = "Get claims pending manual review")
    public ResponseEntity<ApiResponse<Page<FraudDetectionResponse>>> getPendingReview(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success(fraudDetectionService.getPendingManualReview(page, size)));
    }

    @PostMapping("/{resultId}/review")
    @Operation(summary = "Submit manual fraud review decision")
    public ResponseEntity<ApiResponse<FraudDetectionResponse>> submitReview(
            @PathVariable Long resultId,
            @RequestParam boolean fraudConfirmed,
            @RequestParam(required = false) String notes) {
        return ResponseEntity.ok(ApiResponse.success("Review submitted",
                fraudDetectionService.submitManualReview(resultId, fraudConfirmed, notes)));
    }
}
