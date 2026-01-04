package com.mergeerp.schoolservice.controller;

import com.mergeerp.schoolservice.dto.request.AssignSchoolAdminRequest;
import com.mergeerp.schoolservice.dto.response.ApiResponse;
import com.mergeerp.schoolservice.dto.response.SchoolAdminMappingResponse;
import com.mergeerp.schoolservice.service.SchoolAdminMappingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * REST Controller for School Admin Mapping operations
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@RestController
@RequestMapping("/api/schools")
@RequiredArgsConstructor
@Slf4j
public class SchoolAdminController {
    
    private final SchoolAdminMappingService adminMappingService;
    
    /**
     * Assign a school admin
     */
    @PostMapping("/{schoolId}/assign-admin")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<SchoolAdminMappingResponse>> assignAdmin(
            @PathVariable UUID schoolId,
            @Valid @RequestBody AssignSchoolAdminRequest request,
            @RequestHeader(value = "X-User-Id", required = false) UUID userId) {
        
        log.info("Assigning admin to school: {}", schoolId);
        
        SchoolAdminMappingResponse response = adminMappingService.assignAdmin(schoolId, request, userId);
        
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success(response, "School admin assigned successfully"));
    }
    
    /**
     * Get active admin for a school
     */
    @GetMapping("/{schoolId}/admin")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    public ResponseEntity<ApiResponse<SchoolAdminMappingResponse>> getActiveAdmin(
            @PathVariable UUID schoolId) {
        
        log.info("Fetching active admin for school: {}", schoolId);
        
        Optional<SchoolAdminMappingResponse> response = adminMappingService.getActiveAdmin(schoolId);
        
        if (response.isPresent()) {
            return ResponseEntity.ok(ApiResponse.success(response.get()));
        } else {
            return ResponseEntity.ok(ApiResponse.success(null, "No active admin found"));
        }
    }
    
    /**
     * Get admin history for a school
     */
    @GetMapping("/{schoolId}/admin/history")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<List<SchoolAdminMappingResponse>>> getAdminHistory(
            @PathVariable UUID schoolId) {
        
        log.info("Fetching admin history for school: {}", schoolId);
        
        List<SchoolAdminMappingResponse> response = adminMappingService.getAdminHistory(schoolId);
        
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    /**
     * Remove/deactivate admin for a school
     */
    @DeleteMapping("/{schoolId}/admin")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> removeAdmin(
            @PathVariable UUID schoolId,
            @RequestHeader(value = "X-User-Id", required = false) UUID userId) {
        
        log.info("Removing admin for school: {}", schoolId);
        
        adminMappingService.removeAdmin(schoolId, userId);
        
        return ResponseEntity.ok(ApiResponse.success(null, "School admin removed successfully"));
    }
}
