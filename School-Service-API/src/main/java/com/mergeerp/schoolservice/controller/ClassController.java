package com.mergeerp.schoolservice.controller;

import com.mergeerp.schoolservice.dto.request.CreateClassRequest;
import com.mergeerp.schoolservice.dto.request.UpdateClassRequest;
import com.mergeerp.schoolservice.dto.response.ApiResponse;
import com.mergeerp.schoolservice.dto.response.ClassResponse;
import com.mergeerp.schoolservice.service.ClassService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST Controller for Class operations
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Slf4j
public class ClassController {
    
    private final ClassService classService;
    
    /**
     * Create a new class
     */
    @PostMapping("/schools/{schoolId}/classes")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    public ResponseEntity<ApiResponse<ClassResponse>> createClass(
            @PathVariable UUID schoolId,
            @Valid @RequestBody CreateClassRequest request,
            @RequestHeader(value = "X-User-Id", required = false) UUID userId) {
        
        log.info("Creating class for school: {}", schoolId);
        
        ClassResponse response = classService.createClass(schoolId, request, userId);
        
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success(response, "Class created successfully"));
    }
    
    /**
     * Get all classes for a school and academic year
     */
    @GetMapping("/schools/{schoolId}/classes")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'TEACHER', 'STUDENT', 'PARENT')")
    public ResponseEntity<ApiResponse<List<ClassResponse>>> getClasses(
            @PathVariable UUID schoolId,
            @RequestParam UUID academicYearId) {
        
        log.info("Fetching classes for school: {} and academic year: {}", schoolId, academicYearId);
        
        List<ClassResponse> response = classService.getClasses(schoolId, academicYearId);
        
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    /**
     * Get class by ID
     */
    @GetMapping("/classes/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'TEACHER', 'STUDENT', 'PARENT')")
    public ResponseEntity<ApiResponse<ClassResponse>> getClass(@PathVariable UUID id) {
        
        log.info("Fetching class: {}", id);
        
        ClassResponse response = classService.getClassById(id);
        
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    /**
     * Update a class
     */
    @PutMapping("/classes/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    public ResponseEntity<ApiResponse<ClassResponse>> updateClass(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateClassRequest request,
            @RequestHeader(value = "X-User-Id", required = false) UUID userId) {
        
        log.info("Updating class: {}", id);
        
        ClassResponse response = classService.updateClass(id, request, userId);
        
        return ResponseEntity.ok(ApiResponse.success(response, "Class updated successfully"));
    }
    
    /**
     * Delete a class
     */
    @DeleteMapping("/classes/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteClass(@PathVariable UUID id) {
        
        log.info("Deleting class: {}", id);
        
        classService.deleteClass(id);
        
        return ResponseEntity.ok(ApiResponse.success(null, "Class deleted successfully"));
    }
}
