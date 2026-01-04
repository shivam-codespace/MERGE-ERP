package com.mergeerp.documentservice.controller;

import com.mergeerp.documentservice.dto.request.DocumentAssignmentRequest;
import com.mergeerp.documentservice.dto.response.ApiResponse;
import com.mergeerp.documentservice.dto.response.DocumentAssignmentResponse;
import com.mergeerp.documentservice.service.DocumentAssignmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/documents/assign")
@RequiredArgsConstructor
@Tag(name = "Document Assignment", description = "APIs for assigning documents")
@SecurityRequirement(name = "bearerAuth")
@CrossOrigin(origins = "*")
public class DocumentAssignmentController {
    
    private final DocumentAssignmentService assignmentService;
    
    @PostMapping
    @PreAuthorize("hasAnyRole('ROLE_SUPER_ADMIN', 'ROLE_SCHOOL_ADMIN', 'ROLE_TEACHER')")
    @Operation(summary = "Assign document", description = "Assign document to students/class")
    public ResponseEntity<ApiResponse<DocumentAssignmentResponse>> assignDocument(
            @Valid @RequestBody DocumentAssignmentRequest request,
            Authentication authentication) {
        
        Map<String, Object> principal = (Map<String, Object>) authentication.getPrincipal();
        UUID userId = UUID.fromString(principal.get("userId").toString());
        
        DocumentAssignmentResponse response = assignmentService.assignDocument(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Document assigned successfully", response));
    }
    
    @GetMapping("/student/{studentId}")
    @Operation(summary = "List assigned to student", description = "Get documents assigned to a student")
    public ResponseEntity<ApiResponse<List<DocumentAssignmentResponse>>> listAssignedToStudent(
            @PathVariable UUID studentId) {
        
        List<DocumentAssignmentResponse> response = assignmentService.listAssignedToStudent(studentId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    @GetMapping("/class/{classId}")
    @PreAuthorize("hasAnyRole('ROLE_SUPER_ADMIN', 'ROLE_SCHOOL_ADMIN', 'ROLE_TEACHER')")
    @Operation(summary = "List assigned to class", description = "Get documents assigned to a class")
    public ResponseEntity<ApiResponse<List<DocumentAssignmentResponse>>> listAssignedToClass(
            @PathVariable UUID classId) {
        
        List<DocumentAssignmentResponse> response = assignmentService.listAssignedToClass(classId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
