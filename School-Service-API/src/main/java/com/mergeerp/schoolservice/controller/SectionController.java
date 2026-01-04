package com.mergeerp.schoolservice.controller;

import com.mergeerp.schoolservice.dto.request.CreateSectionRequest;
import com.mergeerp.schoolservice.dto.request.UpdateSectionRequest;
import com.mergeerp.schoolservice.dto.response.ApiResponse;
import com.mergeerp.schoolservice.dto.response.SectionResponse;
import com.mergeerp.schoolservice.service.SectionService;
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
 * REST Controller for Section operations
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Slf4j
public class SectionController {
    
    private final SectionService sectionService;
    
    /**
     * Create a new section
     */
    @PostMapping("/classes/{classId}/sections")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    public ResponseEntity<ApiResponse<SectionResponse>> createSection(
            @PathVariable UUID classId,
            @Valid @RequestBody CreateSectionRequest request,
            @RequestHeader(value = "X-User-Id", required = false) UUID userId) {
        
        log.info("Creating section for class: {}", classId);
        
        SectionResponse response = sectionService.createSection(classId, request, userId);
        
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success(response, "Section created successfully"));
    }
    
    /**
     * Get all sections for a class
     */
    @GetMapping("/classes/{classId}/sections")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'TEACHER', 'STUDENT', 'PARENT')")
    public ResponseEntity<ApiResponse<List<SectionResponse>>> getSections(@PathVariable UUID classId) {
        
        log.info("Fetching sections for class: {}", classId);
        
        List<SectionResponse> response = sectionService.getSections(classId);
        
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    /**
     * Get section by ID
     */
    @GetMapping("/sections/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'TEACHER', 'STUDENT', 'PARENT')")
    public ResponseEntity<ApiResponse<SectionResponse>> getSection(@PathVariable UUID id) {
        
        log.info("Fetching section: {}", id);
        
        SectionResponse response = sectionService.getSectionById(id);
        
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    /**
     * Update a section
     */
    @PutMapping("/sections/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    public ResponseEntity<ApiResponse<SectionResponse>> updateSection(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateSectionRequest request,
            @RequestHeader(value = "X-User-Id", required = false) UUID userId) {
        
        log.info("Updating section: {}", id);
        
        SectionResponse response = sectionService.updateSection(id, request, userId);
        
        return ResponseEntity.ok(ApiResponse.success(response, "Section updated successfully"));
    }
    
    /**
     * Update section strength (internal API for Student-Service)
     */
    @PutMapping("/sections/{id}/strength")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> updateSectionStrength(
            @PathVariable UUID id,
            @RequestParam Integer strength) {
        
        log.info("Updating section strength for section: {} to {}", id, strength);
        
        sectionService.updateSectionStrength(id, strength);
        
        return ResponseEntity.ok(ApiResponse.success(null, "Section strength updated successfully"));
    }
    
    /**
     * Delete a section
     */
    @DeleteMapping("/sections/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteSection(@PathVariable UUID id) {
        
        log.info("Deleting section: {}", id);
        
        sectionService.deleteSection(id);
        
        return ResponseEntity.ok(ApiResponse.success(null, "Section deleted successfully"));
    }
}
