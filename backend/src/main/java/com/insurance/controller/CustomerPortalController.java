package com.insurance.controller;

import com.insurance.dto.response.*;
import com.insurance.service.impl.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/portal")
@RequiredArgsConstructor
@Tag(name = "Customer Portal", description = "Customer self-service portal endpoints")
public class CustomerPortalController {

    private final ClaimService claimService;
    private final PolicyService policyService;
    private final NotificationService notificationService;
    private final AnalyticsService analyticsService;

    @GetMapping("/dashboard")
    @Operation(summary = "Get customer dashboard")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getDashboard() {
        // Customer dashboard uses the analytics service internally
        return ResponseEntity.ok(ApiResponse.success(Map.of("message", "Use /analytics/dashboard/customer")));
    }

    @GetMapping("/claims")
    @Operation(summary = "Get my claims")
    public ResponseEntity<ApiResponse<Page<ClaimResponse>>> getMyClaims(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success(claimService.getMyClaims(page, size)));
    }

    @GetMapping("/policies")
    @Operation(summary = "Get my policies")
    public ResponseEntity<ApiResponse<Page<PolicyResponse>>> getMyPolicies(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success(policyService.getMyPolicies(page, size)));
    }

    @GetMapping("/notifications")
    @Operation(summary = "Get my notifications")
    public ResponseEntity<ApiResponse<Page<Map<String, Object>>>> getNotifications(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success(notificationService.getMyNotifications(page, size)));
    }

    @GetMapping("/notifications/unread-count")
    @Operation(summary = "Get unread notification count")
    public ResponseEntity<ApiResponse<Long>> getUnreadCount() {
        return ResponseEntity.ok(ApiResponse.success(notificationService.getUnreadCount()));
    }

    @PatchMapping("/notifications/{id}/read")
    @Operation(summary = "Mark notification as read")
    public ResponseEntity<ApiResponse<Void>> markRead(@PathVariable Long id) {
        notificationService.markAsRead(id);
        return ResponseEntity.ok(ApiResponse.success("Marked as read", null));
    }

    @PatchMapping("/notifications/read-all")
    @Operation(summary = "Mark all notifications as read")
    public ResponseEntity<ApiResponse<Integer>> markAllRead() {
        return ResponseEntity.ok(ApiResponse.success(notificationService.markAllAsRead()));
    }
}
