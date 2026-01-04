package com.mergeerp.schoolservice.controller;

import com.mergeerp.schoolservice.dto.request.CreateAcademicYearRequest;
import com.mergeerp.schoolservice.dto.request.UpdateAcademicYearRequest;
import com.mergeerp.schoolservice.dto.response.AcademicYearResponse;
import com.mergeerp.schoolservice.dto.response.ApiResponse;
import com.mergeerp.schoolservice.service.AcademicYearService;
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
 * REST Controller for Academic Year operations
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Slf4j
public class AcademicYearController {
    
    private final AcademicYearService academicYearService;
    
    /**
     * Create a new academic year
     */
    @PostMapping("/schools/{schoolId}/academic-years")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    public ResponseEntity<ApiResponse<AcademicYearResponse>> createAcademicYear(
            @PathVariable UUID schoolId,
            @Valid @RequestBody CreateAcademicYearRequest request,
            @RequestHeader(value = "X-User-Id", required = false) UUID userId) {
        
        log.info("Creating academic year for school: {}", schoolId);
        
        AcademicYearResponse response = academicYearService.createAcademicYear(schoolId, request, userId);
        
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success(response, "Academic year created successfully"));
    }
    
    /**
     * Get all academic years for a school
     */
    @GetMapping("/schools/{schoolId}/academic-years")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'TEACHER', 'STUDENT', 'PARENT')")
    public ResponseEntity<ApiResponse<List<AcademicYearResponse>>> getAcademicYears(
            @PathVariable UUID schoolId) {
        
        log.info("Fetching academic years for school: {}", schoolId);
        
        List<AcademicYearResponse> response = academicYearService.getAcademicYears(schoolId);
        
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    /**
     * Get active academic year for a school
     */
    @GetMapping("/schools/{schoolId}/academic-years/active")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'TEACHER', 'STUDENT', 'PARENT')")
    public ResponseEntity<ApiResponse<AcademicYearResponse>> getActiveAcademicYear(
            @PathVariable UUID schoolId) {
        
        log.info("Fetching active academic year for school: {}", schoolId);
        
        Optional<AcademicYearResponse> response = academicYearService.getActiveAcademicYear(schoolId);
        
        if (response.isPresent()) {
            return ResponseEntity.ok(ApiResponse.success(response.get()));
        } else {
            return ResponseEntity.ok(ApiResponse.success(null, "No active academic year found"));
        }
    }
    
    /**
     * Get academic year by ID
     */
    @GetMapping("/academic-years/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'TEACHER', 'STUDENT', 'PARENT')")
    public ResponseEntity<ApiResponse<AcademicYearResponse>> getAcademicYear(
            @PathVariable UUID id) {
        
        log.info("Fetching academic year: {}", id);
        
        AcademicYearResponse response = academicYearService.getAcademicYearById(id);
        
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    /**
     * Update an academic year
     */
    @PutMapping("/academic-years/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    public ResponseEntity<ApiResponse<AcademicYearResponse>> updateAcademicYear(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateAcademicYearRequest request,
            @RequestHeader(value = "X-User-Id", required = false) UUID userId) {
        
        log.info("Updating academic year: {}", id);
        
        AcademicYearResponse response = academicYearService.updateAcademicYear(id, request, userId);
        
        return ResponseEntity.ok(ApiResponse.success(response, "Academic year updated successfully"));
    }
    
    /**
     * Activate an academic year (deactivates others)
     */
    @PutMapping("/academic-years/{id}/activate")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    public ResponseEntity<ApiResponse<AcademicYearResponse>> activateAcademicYear(
            @PathVariable UUID id,
            @RequestHeader(value = "X-User-Id", required = false) UUID userId) {
        
        log.info("Activating academic year: {}", id);
        
        AcademicYearResponse response = academicYearService.activateAcademicYear(id, userId);
        
        return ResponseEntity.ok(ApiResponse.success(response, "Academic year activated successfully"));
    }
    
    /**
     * Delete an academic year
     */
    @DeleteMapping("/academic-years/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteAcademicYear(@PathVariable UUID id) {
        
        log.info("Deleting academic year: {}", id);
        
        academicYearService.deleteAcademicYear(id);
        
        return ResponseEntity.ok(ApiResponse.success(null, "Academic year deleted successfully"));
    }
}
