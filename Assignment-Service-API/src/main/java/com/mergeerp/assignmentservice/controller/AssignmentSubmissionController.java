package com.mergeerp.assignmentservice.controller;

import com.mergeerp.assignmentservice.dto.request.GradeSubmissionRequest;
import com.mergeerp.assignmentservice.dto.request.SubmitAssignmentRequest;
import com.mergeerp.assignmentservice.dto.response.AssignmentSubmissionResponse;
import com.mergeerp.assignmentservice.service.AssignmentSubmissionService;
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
@RequestMapping("/submissions")
@RequiredArgsConstructor
@Tag(name = "Assignment Submission Management", description = "APIs for managing assignment submissions")
@SecurityRequirement(name = "Bearer Authentication")
public class AssignmentSubmissionController {
    
    private final AssignmentSubmissionService submissionService;
    
    @PostMapping(value = "/assignment/{assignmentId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Submit an assignment", description = "Students can submit their assignments")
    public ResponseEntity<AssignmentSubmissionResponse> submitAssignment(
            @PathVariable UUID assignmentId,
            @Valid @ModelAttribute SubmitAssignmentRequest request,
            Authentication authentication) {
        UUID studentId = (UUID) authentication.getPrincipal();
        AssignmentSubmissionResponse response = submissionService.submitAssignment(assignmentId, request, studentId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Update a submission", description = "Students can update their own submissions before grading")
    public ResponseEntity<AssignmentSubmissionResponse> updateSubmission(
            @PathVariable UUID id,
            @Valid @ModelAttribute SubmitAssignmentRequest request,
            Authentication authentication) {
        UUID studentId = (UUID) authentication.getPrincipal();
        AssignmentSubmissionResponse response = submissionService.updateSubmission(id, request, studentId);
        return ResponseEntity.ok(response);
    }
    
    @PatchMapping("/{id}/grade")
    @Operation(summary = "Grade a submission", description = "Teachers can grade student submissions")
    public ResponseEntity<AssignmentSubmissionResponse> gradeSubmission(
            @PathVariable UUID id,
            @Valid @RequestBody GradeSubmissionRequest request,
            Authentication authentication) {
        UUID teacherId = (UUID) authentication.getPrincipal();
        AssignmentSubmissionResponse response = submissionService.gradeSubmission(id, request, teacherId);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get submission by ID", description = "Retrieve a specific submission")
    public ResponseEntity<AssignmentSubmissionResponse> getSubmissionById(@PathVariable UUID id) {
        AssignmentSubmissionResponse response = submissionService.getSubmissionById(id);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/assignment/{assignmentId}")
    @Operation(summary = "List submissions by assignment", description = "Get all submissions for a specific assignment")
    public ResponseEntity<Page<AssignmentSubmissionResponse>> listSubmissionsByAssignment(
            @PathVariable UUID assignmentId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "submittedAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("ASC") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<AssignmentSubmissionResponse> response = submissionService.listSubmissionsByAssignment(assignmentId, pageable);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/student/{studentId}")
    @Operation(summary = "List submissions by student", description = "Get all submissions by a specific student")
    public ResponseEntity<Page<AssignmentSubmissionResponse>> listSubmissionsByStudent(
            @PathVariable UUID studentId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "submittedAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("ASC") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<AssignmentSubmissionResponse> response = submissionService.listSubmissionsByStudent(studentId, pageable);
        return ResponseEntity.ok(response);
    }
}
