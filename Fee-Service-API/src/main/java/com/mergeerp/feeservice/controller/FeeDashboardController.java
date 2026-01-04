package com.mergeerp.feeservice.controller;

import com.mergeerp.feeservice.dto.ApiResponse;
import com.mergeerp.feeservice.dto.SchoolFeeDashboardResponse;
import com.mergeerp.feeservice.dto.StudentFeeDashboardResponse;
import com.mergeerp.feeservice.service.FeePaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/fees/dashboard")
@RequiredArgsConstructor
@Tag(name = "Fee Dashboard", description = "APIs for fee dashboards and statistics")
@SecurityRequirement(name = "bearerAuth")
@CrossOrigin(origins = "*")
public class FeeDashboardController {
    
    private final FeePaymentService feePaymentService;
    
    @GetMapping("/student/{studentId}")
    @Operation(summary = "Student dashboard", description = "Get fee dashboard for a student")
    public ResponseEntity<ApiResponse<StudentFeeDashboardResponse>> getStudentDashboard(
            @PathVariable UUID studentId) {
        StudentFeeDashboardResponse response = feePaymentService.getStudentDashboard(studentId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    @GetMapping("/school")
    @PreAuthorize("hasAnyRole('ROLE_SUPER_ADMIN', 'ROLE_SCHOOL_ADMIN')")
    @Operation(summary = "School dashboard", description = "Get fee dashboard for a school")
    public ResponseEntity<ApiResponse<SchoolFeeDashboardResponse>> getSchoolDashboard(
            Authentication authentication) {
        
        Map<String, Object> principal = (Map<String, Object>) authentication.getPrincipal();
        UUID schoolId = UUID.fromString(principal.get("schoolId").toString());
        
        SchoolFeeDashboardResponse response = feePaymentService.getSchoolDashboard(schoolId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
