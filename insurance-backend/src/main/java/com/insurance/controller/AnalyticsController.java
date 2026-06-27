package com.insurance.controller;

import com.insurance.dto.response.*;
import com.insurance.service.impl.AnalyticsService;
import com.insurance.util.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/analytics")
@RequiredArgsConstructor
@Tag(name = "Analytics Dashboard", description = "Analytics and reporting endpoints")
public class AnalyticsController {

    private final AnalyticsService analyticsService;
    private final SecurityUtils securityUtils;

    @GetMapping("/dashboard")
    @Operation(summary = "Get admin dashboard statistics")
    @PreAuthorize("hasAnyRole('ADMIN','AGENT','ADJUSTER')")
    public ResponseEntity<ApiResponse<DashboardStats>> getAdminDashboard() {
        return ResponseEntity.ok(ApiResponse.success(analyticsService.getAdminDashboard()));
    }

    @GetMapping("/dashboard/customer")
    @Operation(summary = "Get customer dashboard statistics")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getCustomerDashboard() {
        Long userId = securityUtils.getCurrentUserId();
        return ResponseEntity.ok(ApiResponse.success(analyticsService.getCustomerDashboard(userId)));
    }

    @GetMapping("/claims")
    @Operation(summary = "Get claims analytics for a time period")
    @PreAuthorize("hasAnyRole('ADMIN','AGENT','ADJUSTER')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getClaimsAnalytics(
            @RequestParam(defaultValue = "30d") String period) {
        return ResponseEntity.ok(ApiResponse.success(analyticsService.getClaimsAnalytics(period)));
    }

    @GetMapping("/fraud")
    @Operation(summary = "Get fraud analytics")
    @PreAuthorize("hasAnyRole('ADMIN','ADJUSTER')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getFraudAnalytics() {
        return ResponseEntity.ok(ApiResponse.success(analyticsService.getFraudAnalytics()));
    }
}
