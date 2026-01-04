package com.mergeerp.assignmentservice.controller;

import com.mergeerp.assignmentservice.dto.request.CreateAssignmentRequest;
import com.mergeerp.assignmentservice.dto.request.UpdateAssignmentRequest;
import com.mergeerp.assignmentservice.dto.response.AssignmentResponse;
import com.mergeerp.assignmentservice.enums.AssignmentStatus;
import com.mergeerp.assignmentservice.service.AssignmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/assignments")
@RequiredArgsConstructor
@Tag(name = "Assignment Management", description = "APIs for managing assignments")
@SecurityRequirement(name = "Bearer Authentication")
public class AssignmentController {
    
    private final AssignmentService assignmentService;
    
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Create a new assignment", description = "Teachers can create assignments for their classes")
    public ResponseEntity<AssignmentResponse> createAssignment(
            @Valid @ModelAttribute CreateAssignmentRequest request,
            Authentication authentication) {
        UUID teacherId = (UUID) authentication.getPrincipal();
        AssignmentResponse response = assignmentService.createAssignment(request, teacherId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Update an assignment", description = "Teachers can update their own assignments")
    public ResponseEntity<AssignmentResponse> updateAssignment(
            @PathVariable UUID id,
            @Valid @ModelAttribute UpdateAssignmentRequest request,
            Authentication authentication) {
        UUID teacherId = (UUID) authentication.getPrincipal();
        AssignmentResponse response = assignmentService.updateAssignment(id, request, teacherId);
        return ResponseEntity.ok(response);
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an assignment", description = "Teachers can delete their own assignments")
    public ResponseEntity<Void> deleteAssignment(
            @PathVariable UUID id,
            Authentication authentication) {
        UUID teacherId = (UUID) authentication.getPrincipal();
        assignmentService.deleteAssignment(id, teacherId);
        return ResponseEntity.noContent().build();
    }
    
    @PatchMapping("/{id}/publish")
    @Operation(summary = "Publish an assignment", description = "Change assignment status from DRAFT to PUBLISHED")
    public ResponseEntity<AssignmentResponse> publishAssignment(
            @PathVariable UUID id,
            Authentication authentication) {
        UUID teacherId = (UUID) authentication.getPrincipal();
        AssignmentResponse response = assignmentService.publishAssignment(id, teacherId);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get assignment by ID", description = "Retrieve a specific assignment")
    public ResponseEntity<AssignmentResponse> getAssignmentById(@PathVariable UUID id) {
        AssignmentResponse response = assignmentService.getAssignmentById(id);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/class/{classId}")
    @Operation(summary = "List assignments by class", description = "Get all assignments for a specific class")
    public ResponseEntity<Page<AssignmentResponse>> listAssignmentsByClass(
            @PathVariable UUID classId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("ASC") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<AssignmentResponse> response = assignmentService.listAssignmentsByClass(classId, pageable);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/teacher/{teacherId}")
    @Operation(summary = "List assignments by teacher", description = "Get all assignments created by a teacher")
    public ResponseEntity<Page<AssignmentResponse>> listAssignmentsByTeacher(
            @PathVariable UUID teacherId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("ASC") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<AssignmentResponse> response = assignmentService.listAssignmentsByTeacher(teacherId, pageable);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/search")
    @Operation(summary = "Search assignments", description = "Search assignments by title, class, and status")
    public ResponseEntity<Page<AssignmentResponse>> searchAssignments(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) UUID classId,
            @RequestParam(required = false) AssignmentStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("ASC") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<AssignmentResponse> response = assignmentService.searchAssignments(title, classId, status, pageable);
        return ResponseEntity.ok(response);
    }
}
