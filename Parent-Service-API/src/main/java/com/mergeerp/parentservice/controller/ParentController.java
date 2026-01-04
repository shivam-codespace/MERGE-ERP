package com.mergeerp.parentservice.controller;

import com.mergeerp.parentservice.dto.*;
import com.mergeerp.parentservice.enums.ParentStatus;
import com.mergeerp.parentservice.exception.UnauthorizedAccessException;
import com.mergeerp.parentservice.security.UserPrincipal;
import com.mergeerp.parentservice.service.ParentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST Controller for Parent operations
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@RestController
@RequestMapping("/api/parents")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Parent Management", description = "APIs for managing parents and parent-student relationships")
@SecurityRequirement(name = "Bearer Authentication")
public class ParentController {
    
    private final ParentService parentService;
    
    /**
     * Create a new parent
     * Access: SuperAdmin, SchoolAdmin
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    @Operation(summary = "Create a new parent", description = "Creates a new parent account and syncs with Auth-Service")
    public ResponseEntity<SuccessResponse<ParentResponse>> createParent(
            @Valid @RequestBody CreateParentRequest request,
            Authentication authentication) {
        
        UserPrincipal principal = getUserPrincipal(authentication);
        
        log.info("Creating parent for school: {} by user: {}", principal.getSchoolId(), principal.getUserId());
        
        ParentResponse response = parentService.createParent(request, principal.getSchoolId(), principal.getUserId());
        
        SuccessResponse<ParentResponse> successResponse = SuccessResponse.<ParentResponse>builder()
                .status(HttpStatus.CREATED.value())
                .message("Parent created successfully")
                .data(response)
                .build();
        
        return new ResponseEntity<>(successResponse, HttpStatus.CREATED);
    }
    
    /**
     * Update an existing parent
     * Access: SuperAdmin, SchoolAdmin
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    @Operation(summary = "Update a parent", description = "Updates parent information and syncs with Auth-Service")
    public ResponseEntity<SuccessResponse<ParentResponse>> updateParent(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateParentRequest request,
            Authentication authentication) {
        
        UserPrincipal principal = getUserPrincipal(authentication);
        
        log.info("Updating parent: {} for school: {} by user: {}", id, principal.getSchoolId(), principal.getUserId());
        
        ParentResponse response = parentService.updateParent(id, request, principal.getSchoolId(), principal.getUserId());
        
        SuccessResponse<ParentResponse> successResponse = SuccessResponse.<ParentResponse>builder()
                .status(HttpStatus.OK.value())
                .message("Parent updated successfully")
                .data(response)
                .build();
        
        return ResponseEntity.ok(successResponse);
    }
    
    /**
     * Get parent by ID
     * Access: SuperAdmin, SchoolAdmin, Teacher, Parent (own data only)
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'TEACHER', 'PARENT')")
    @Operation(summary = "Get parent by ID", description = "Retrieves parent information by ID")
    public ResponseEntity<SuccessResponse<ParentResponse>> getParentById(
            @PathVariable UUID id,
            Authentication authentication) {
        
        UserPrincipal principal = getUserPrincipal(authentication);
        
        // If role is PARENT, ensure they can only access their own data
        if ("PARENT".equals(principal.getRole())) {
            // TODO: Validate that the parent ID matches the authenticated user's parent ID
            log.info("Parent accessing own data: {}", id);
        }
        
        log.info("Fetching parent: {} for school: {}", id, principal.getSchoolId());
        
        ParentResponse response = parentService.getParentById(id, principal.getSchoolId());
        
        SuccessResponse<ParentResponse> successResponse = SuccessResponse.<ParentResponse>builder()
                .status(HttpStatus.OK.value())
                .message("Parent retrieved successfully")
                .data(response)
                .build();
        
        return ResponseEntity.ok(successResponse);
    }
    
    /**
     * Get parent with mapped students
     * Access: SuperAdmin, SchoolAdmin, Teacher, Parent (own data only)
     */
    @GetMapping("/{id}/students")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'TEACHER', 'PARENT')")
    @Operation(summary = "Get parent with students", description = "Retrieves parent information with mapped students")
    public ResponseEntity<SuccessResponse<ParentWithStudentsResponse>> getParentWithStudents(
            @PathVariable UUID id,
            Authentication authentication) {
        
        UserPrincipal principal = getUserPrincipal(authentication);
        
        log.info("Fetching parent with students: {} for school: {}", id, principal.getSchoolId());
        
        ParentWithStudentsResponse response = parentService.getParentWithStudents(id, principal.getSchoolId());
        
        SuccessResponse<ParentWithStudentsResponse> successResponse = SuccessResponse.<ParentWithStudentsResponse>builder()
                .status(HttpStatus.OK.value())
                .message("Parent with students retrieved successfully")
                .data(response)
                .build();
        
        return ResponseEntity.ok(successResponse);
    }
    
    /**
     * Get all parents with pagination
     * Access: SuperAdmin, SchoolAdmin, Teacher
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'TEACHER')")
    @Operation(summary = "Get all parents", description = "Retrieves all parents with pagination")
    public ResponseEntity<SuccessResponse<Page<ParentResponse>>> getAllParents(
            @Parameter(description = "Page number (0-indexed)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Sort by field") @RequestParam(defaultValue = "createdAt") String sortBy,
            @Parameter(description = "Sort direction") @RequestParam(defaultValue = "DESC") String sortDir,
            @Parameter(description = "Filter by status") @RequestParam(required = false) ParentStatus status,
            @Parameter(description = "Search term") @RequestParam(required = false) String search,
            Authentication authentication) {
        
        UserPrincipal principal = getUserPrincipal(authentication);
        
        Sort sort = sortDir.equalsIgnoreCase("ASC") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<ParentResponse> response;
        
        if (search != null && !search.trim().isEmpty()) {
            log.info("Searching parents with term: {} for school: {}", search, principal.getSchoolId());
            response = parentService.searchParents(principal.getSchoolId(), search, pageable);
        } else if (status != null) {
            log.info("Fetching parents by status: {} for school: {}", status, principal.getSchoolId());
            response = parentService.getParentsByStatus(principal.getSchoolId(), status, pageable);
        } else {
            log.info("Fetching all parents for school: {}", principal.getSchoolId());
            response = parentService.getAllParents(principal.getSchoolId(), pageable);
        }
        
        SuccessResponse<Page<ParentResponse>> successResponse = SuccessResponse.<Page<ParentResponse>>builder()
                .status(HttpStatus.OK.value())
                .message("Parents retrieved successfully")
                .data(response)
                .build();
        
        return ResponseEntity.ok(successResponse);
    }
    
    /**
     * Get parents by student ID
     * Access: SuperAdmin, SchoolAdmin, Teacher
     */
    @GetMapping("/student/{studentId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'TEACHER')")
    @Operation(summary = "Get parents by student", description = "Retrieves all parents of a specific student")
    public ResponseEntity<SuccessResponse<List<ParentResponse>>> getParentsByStudent(
            @PathVariable UUID studentId,
            Authentication authentication) {
        
        UserPrincipal principal = getUserPrincipal(authentication);
        
        log.info("Fetching parents for student: {} in school: {}", studentId, principal.getSchoolId());
        
        List<ParentResponse> response = parentService.getParentsByStudent(studentId, principal.getSchoolId());
        
        SuccessResponse<List<ParentResponse>> successResponse = SuccessResponse.<List<ParentResponse>>builder()
                .status(HttpStatus.OK.value())
                .message("Parents retrieved successfully")
                .data(response)
                .build();
        
        return ResponseEntity.ok(successResponse);
    }
    
    /**
     * Map parent to student
     * Access: SuperAdmin, SchoolAdmin
     */
    @PostMapping("/{id}/map-student")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    @Operation(summary = "Map parent to student", description = "Creates a mapping between parent and student")
    public ResponseEntity<SuccessResponse<String>> mapParentToStudent(
            @PathVariable UUID id,
            @Valid @RequestBody MapParentStudentRequest request,
            Authentication authentication) {
        
        UserPrincipal principal = getUserPrincipal(authentication);
        
        log.info("Mapping parent: {} to student: {} for school: {}", id, request.getStudentId(), principal.getSchoolId());
        
        parentService.mapParentToStudent(id, request, principal.getSchoolId(), principal.getUserId());
        
        SuccessResponse<String> successResponse = SuccessResponse.<String>builder()
                .status(HttpStatus.OK.value())
                .message("Parent mapped to student successfully")
                .data("Mapping created")
                .build();
        
        return ResponseEntity.ok(successResponse);
    }
    
    /**
     * Unmap parent from student
     * Access: SuperAdmin, SchoolAdmin
     */
    @DeleteMapping("/{id}/map-student/{studentId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    @Operation(summary = "Unmap parent from student", description = "Removes mapping between parent and student")
    public ResponseEntity<SuccessResponse<String>> unmapParentFromStudent(
            @PathVariable UUID id,
            @PathVariable UUID studentId,
            Authentication authentication) {
        
        UserPrincipal principal = getUserPrincipal(authentication);
        
        log.info("Unmapping parent: {} from student: {} for school: {}", id, studentId, principal.getSchoolId());
        
        parentService.unmapParentFromStudent(id, studentId, principal.getSchoolId(), principal.getUserId());
        
        SuccessResponse<String> successResponse = SuccessResponse.<String>builder()
                .status(HttpStatus.OK.value())
                .message("Parent unmapped from student successfully")
                .data("Mapping removed")
                .build();
        
        return ResponseEntity.ok(successResponse);
    }
    
    /**
     * Activate parent account
     * Access: SuperAdmin, SchoolAdmin
     */
    @PutMapping("/{id}/activate")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    @Operation(summary = "Activate parent", description = "Activates a parent account")
    public ResponseEntity<SuccessResponse<ParentResponse>> activateParent(
            @PathVariable UUID id,
            Authentication authentication) {
        
        UserPrincipal principal = getUserPrincipal(authentication);
        
        log.info("Activating parent: {} for school: {}", id, principal.getSchoolId());
        
        ParentResponse response = parentService.activateParent(id, principal.getSchoolId(), principal.getUserId());
        
        SuccessResponse<ParentResponse> successResponse = SuccessResponse.<ParentResponse>builder()
                .status(HttpStatus.OK.value())
                .message("Parent activated successfully")
                .data(response)
                .build();
        
        return ResponseEntity.ok(successResponse);
    }
    
    /**
     * Deactivate parent account
     * Access: SuperAdmin, SchoolAdmin
     */
    @PutMapping("/{id}/deactivate")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    @Operation(summary = "Deactivate parent", description = "Deactivates a parent account")
    public ResponseEntity<SuccessResponse<ParentResponse>> deactivateParent(
            @PathVariable UUID id,
            Authentication authentication) {
        
        UserPrincipal principal = getUserPrincipal(authentication);
        
        log.info("Deactivating parent: {} for school: {}", id, principal.getSchoolId());
        
        ParentResponse response = parentService.deactivateParent(id, principal.getSchoolId(), principal.getUserId());
        
        SuccessResponse<ParentResponse> successResponse = SuccessResponse.<ParentResponse>builder()
                .status(HttpStatus.OK.value())
                .message("Parent deactivated successfully")
                .data(response)
                .build();
        
        return ResponseEntity.ok(successResponse);
    }
    
    /**
     * Delete parent (soft delete)
     * Access: SuperAdmin, SchoolAdmin
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    @Operation(summary = "Delete parent", description = "Soft deletes a parent account")
    public ResponseEntity<SuccessResponse<String>> deleteParent(
            @PathVariable UUID id,
            Authentication authentication) {
        
        UserPrincipal principal = getUserPrincipal(authentication);
        
        log.info("Deleting parent: {} for school: {}", id, principal.getSchoolId());
        
        parentService.deleteParent(id, principal.getSchoolId(), principal.getUserId());
        
        SuccessResponse<String> successResponse = SuccessResponse.<String>builder()
                .status(HttpStatus.OK.value())
                .message("Parent deleted successfully")
                .data("Parent account deactivated")
                .build();
        
        return ResponseEntity.ok(successResponse);
    }
    
    /**
     * Helper method to extract UserPrincipal from Authentication
     */
    private UserPrincipal getUserPrincipal(Authentication authentication) {
        if (authentication == null || authentication.getDetails() == null) {
            throw new UnauthorizedAccessException("Authentication required");
        }
        
        if (!(authentication.getDetails() instanceof UserPrincipal)) {
            throw new UnauthorizedAccessException("Invalid authentication details");
        }
        
        return (UserPrincipal) authentication.getDetails();
    }
}
