package com.mergeerp.transportservice.controller;

import com.mergeerp.transportservice.dto.request.StudentTransportAssignmentRequest;
import com.mergeerp.transportservice.dto.response.ApiResponse;
import com.mergeerp.transportservice.dto.response.MyRouteResponse;
import com.mergeerp.transportservice.dto.response.StudentTransportAssignmentResponse;
import com.mergeerp.transportservice.enums.TransportStatus;
import com.mergeerp.transportservice.service.TransportAssignmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * Transport Assignment Controller
 * REST API endpoints for student transport assignments
 */
@RestController
@RequestMapping("/transport/assignments")
@RequiredArgsConstructor
@Tag(name = "Transport Assignment", description = "APIs for managing student transport assignments")
@SecurityRequirement(name = "bearerAuth")
public class TransportAssignmentController {
    
    private final TransportAssignmentService assignmentService;
    
    @PostMapping
    @PreAuthorize("hasAnyRole('TRANSPORT_MANAGER', 'TEACHER', 'SCHOOL_ADMIN')")
    @Operation(summary = "Assign student to route", description = "Assign a student to a transport route")
    public ResponseEntity<ApiResponse<StudentTransportAssignmentResponse>> assignStudent(
            @Valid @RequestBody StudentTransportAssignmentRequest request,
            @RequestAttribute("userId") UUID userId) {
        
        StudentTransportAssignmentResponse assignment = assignmentService.assignStudent(request, userId);
        return new ResponseEntity<>(
                ApiResponse.success("Student assigned successfully", assignment),
                HttpStatus.CREATED
        );
    }
    
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('TRANSPORT_MANAGER', 'TEACHER', 'SCHOOL_ADMIN')")
    @Operation(summary = "Update assignment", description = "Update student transport assignment")
    public ResponseEntity<ApiResponse<StudentTransportAssignmentResponse>> updateAssignment(
            @PathVariable UUID id,
            @Valid @RequestBody StudentTransportAssignmentRequest request,
            @RequestAttribute("userId") UUID userId) {
        
        StudentTransportAssignmentResponse assignment = assignmentService.updateAssignment(id, request, userId);
        return ResponseEntity.ok(ApiResponse.success("Assignment updated successfully", assignment));
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'TRANSPORT_MANAGER', 'TEACHER')")
    @Operation(summary = "Get assignment by ID", description = "Retrieve assignment details by ID")
    public ResponseEntity<ApiResponse<StudentTransportAssignmentResponse>> getAssignmentById(
            @PathVariable UUID id) {
        
        StudentTransportAssignmentResponse assignment = assignmentService.getAssignmentById(id);
        return ResponseEntity.ok(ApiResponse.success("Assignment retrieved successfully", assignment));
    }
    
    @GetMapping("/student/{studentId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'TRANSPORT_MANAGER', 'TEACHER')")
    @Operation(summary = "Get student assignment", description = "Get active assignment for a student")
    public ResponseEntity<ApiResponse<StudentTransportAssignmentResponse>> getAssignmentByStudent(
            @PathVariable UUID studentId) {
        
        StudentTransportAssignmentResponse assignment = assignmentService.getAssignmentByStudent(studentId);
        return ResponseEntity.ok(ApiResponse.success("Student assignment retrieved successfully", assignment));
    }
    
    @GetMapping("/route/{routeId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'TRANSPORT_MANAGER', 'TEACHER')")
    @Operation(summary = "List students on route", description = "Get all students assigned to a route")
    public ResponseEntity<ApiResponse<Page<StudentTransportAssignmentResponse>>> listAssignmentsByRoute(
            @PathVariable UUID routeId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<StudentTransportAssignmentResponse> assignments = assignmentService.listAssignmentsByRoute(routeId, pageable);
        return ResponseEntity.ok(ApiResponse.success("Route assignments retrieved successfully", assignments));
    }
    
    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    @Operation(summary = "List all assignments", description = "Get paginated list of all assignments")
    public ResponseEntity<ApiResponse<Page<StudentTransportAssignmentResponse>>> listAllAssignments(
            @RequestParam(required = false) UUID schoolId,
            @RequestParam(required = false) UUID routeId,
            @RequestParam(required = false) TransportStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<StudentTransportAssignmentResponse> assignments = assignmentService.listAllAssignments(
                schoolId, routeId, status, pageable);
        return ResponseEntity.ok(ApiResponse.success("Assignments retrieved successfully", assignments));
    }
    
    @GetMapping("/my-route")
    @PreAuthorize("hasAnyRole('STUDENT', 'PARENT')")
    @Operation(summary = "Get my route", description = "Get transport route details for student/parent")
    public ResponseEntity<ApiResponse<MyRouteResponse>> getMyRoute(
            @RequestAttribute("userId") UUID userId,
            @RequestAttribute("role") String role) {
        
        MyRouteResponse myRoute = assignmentService.getMyRoute(userId, role);
        return ResponseEntity.ok(ApiResponse.success("Route details retrieved successfully", myRoute));
    }
}
