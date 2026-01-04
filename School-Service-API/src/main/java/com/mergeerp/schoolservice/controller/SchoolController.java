package com.mergeerp.schoolservice.controller;

import com.mergeerp.schoolservice.dto.request.SchoolCreateRequest;
import com.mergeerp.schoolservice.dto.request.SchoolStatusUpdateRequest;
import com.mergeerp.schoolservice.dto.request.SchoolUpdateRequest;
import com.mergeerp.schoolservice.dto.response.ApiResponse;
import com.mergeerp.schoolservice.dto.response.PaginatedResponse;
import com.mergeerp.schoolservice.dto.response.SchoolDashboardResponse;
import com.mergeerp.schoolservice.dto.response.SchoolResponse;
import com.mergeerp.schoolservice.enums.SchoolStatus;
import com.mergeerp.schoolservice.enums.SchoolType;
import com.mergeerp.schoolservice.service.SchoolService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/schools")
@RequiredArgsConstructor
@Tag(name = "School Management", description = "APIs for managing schools")
@SecurityRequirement(name = "bearerAuth")
public class SchoolController {

    private final SchoolService schoolService;

    @PostMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Operation(
            summary = "Create school",
            description = "Create a new school. Only SUPER_ADMIN can create schools."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "201",
                    description = "School created successfully",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ApiResponse.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "success": true,
                                      "message": "School created successfully",
                                      "data": {
                                        "id": "550e8400-e29b-41d4-a716-446655440000",
                                        "schoolName": "Springfield International",
                                        "schoolType": "CBSE",
                                        "schoolCode": "SCH202400001",
                                        "status": "ACTIVE"
                                      },
                                      "timestamp": 1705315800000
                                    }
                                    """)
                    )
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid input"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Forbidden"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "School name already exists")
    })
    public ResponseEntity<ApiResponse<SchoolResponse>> createSchool(
            @Valid @RequestBody SchoolCreateRequest request,
            @RequestAttribute("userId") UUID createdBy) {
        
        SchoolResponse school = schoolService.createSchool(request, createdBy);
        ApiResponse<SchoolResponse> response = ApiResponse.success("School created successfully", school);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/{schoolId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    @Operation(
            summary = "Get school by ID",
            description = "Retrieve school details by ID. SUPER_ADMIN (any), SCHOOL_ADMIN (own school only)"
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "School retrieved successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "School not found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Forbidden")
    })
    public ResponseEntity<ApiResponse<SchoolResponse>> getSchoolById(
            @Parameter(description = "School ID", example = "550e8400-e29b-41d4-a716-446655440000")
            @PathVariable UUID schoolId,
            @RequestAttribute("role") String role,
            @RequestAttribute(value = "schoolId", required = false) UUID userSchoolId) {
        
        SchoolResponse school = schoolService.getSchoolById(schoolId, role, userSchoolId);
        ApiResponse<SchoolResponse> response = ApiResponse.success("School retrieved successfully", school);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    @Operation(
            summary = "List all schools",
            description = "Get paginated list of schools. SUPER_ADMIN sees all, SCHOOL_ADMIN sees only their school."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Schools retrieved successfully"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Forbidden")
    })
    public ResponseEntity<ApiResponse<PaginatedResponse<SchoolResponse>>> getAllSchools(
            @Parameter(description = "Page number (0-based)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size", example = "20")
            @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Status filter", example = "ACTIVE")
            @RequestParam(required = false) SchoolStatus status,
            @Parameter(description = "School type filter", example = "CBSE")
            @RequestParam(required = false) SchoolType schoolType,
            @Parameter(description = "City filter", example = "Noida")
            @RequestParam(required = false) String city,
            @Parameter(description = "Search by name/code/email", example = "Springfield")
            @RequestParam(required = false) String search,
            @Parameter(description = "Sort by (newest/oldest)", example = "newest")
            @RequestParam(defaultValue = "newest") String sortBy,
            @RequestAttribute("role") String role,
            @RequestAttribute(value = "schoolId", required = false) UUID userSchoolId) {
        
        PaginatedResponse<SchoolResponse> schools = schoolService.getAllSchools(
                page, size, role, userSchoolId, status, schoolType, city, search, sortBy
        );
        ApiResponse<PaginatedResponse<SchoolResponse>> response = 
                ApiResponse.success("Schools retrieved successfully", schools);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{schoolId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    @Operation(
            summary = "Update school details",
            description = "Update school details. SUPER_ADMIN (full), SCHOOL_ADMIN (own school, limited fields)"
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "School updated successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "School not found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Forbidden")
    })
    public ResponseEntity<ApiResponse<SchoolResponse>> updateSchool(
            @Parameter(description = "School ID", example = "550e8400-e29b-41d4-a716-446655440000")
            @PathVariable UUID schoolId,
            @Valid @RequestBody SchoolUpdateRequest request,
            @RequestAttribute("role") String role,
            @RequestAttribute(value = "schoolId", required = false) UUID userSchoolId) {
        
        SchoolResponse school = schoolService.updateSchool(schoolId, request, role, userSchoolId);
        ApiResponse<SchoolResponse> response = ApiResponse.success("School updated successfully", school);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{schoolId}/status")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Operation(
            summary = "Update school status",
            description = "Update school status. Only SUPER_ADMIN can change status."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Status updated successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "School not found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Forbidden")
    })
    public ResponseEntity<ApiResponse<SchoolResponse>> updateSchoolStatus(
            @Parameter(description = "School ID", example = "550e8400-e29b-41d4-a716-446655440000")
            @PathVariable UUID schoolId,
            @Valid @RequestBody SchoolStatusUpdateRequest request) {
        
        SchoolResponse school = schoolService.updateSchoolStatus(schoolId, request);
        ApiResponse<SchoolResponse> response = ApiResponse.success("School status updated successfully", school);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{schoolId}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Operation(
            summary = "Delete school (soft delete)",
            description = "Soft delete school. Only SUPER_ADMIN can delete schools."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "School deleted successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "School not found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Forbidden")
    })
    public ResponseEntity<ApiResponse<Void>> deleteSchool(
            @Parameter(description = "School ID", example = "550e8400-e29b-41d4-a716-446655440000")
            @PathVariable UUID schoolId) {
        
        schoolService.deleteSchool(schoolId);
        ApiResponse<Void> response = ApiResponse.success("School deleted successfully", null);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{schoolId}/assign-admin/{adminId}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Operation(
            summary = "Assign school admin to school",
            description = "Assign a school admin to a school. Only SUPER_ADMIN can assign admins."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Admin assigned successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "School not found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Forbidden")
    })
    public ResponseEntity<ApiResponse<SchoolResponse>> assignAdminToSchool(
            @Parameter(description = "School ID", example = "550e8400-e29b-41d4-a716-446655440000")
            @PathVariable UUID schoolId,
            @Parameter(description = "Admin ID", example = "550e8400-e29b-41d4-a716-446655440001")
            @PathVariable UUID adminId) {
        
        SchoolResponse school = schoolService.assignAdminToSchool(schoolId, adminId);
        ApiResponse<SchoolResponse> response = ApiResponse.success("Admin assigned successfully", school);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{schoolId}/dashboard")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    @Operation(
            summary = "Get school dashboard",
            description = "Get school dashboard data. SUPER_ADMIN (any), SCHOOL_ADMIN (own school only)"
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Dashboard data retrieved successfully",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(value = """
                                    {
                                      "success": true,
                                      "message": "Dashboard data retrieved successfully",
                                      "data": {
                                        "totalTeachers": 25,
                                        "totalStudents": 430,
                                        "totalParents": 380,
                                        "activeClasses": 18,
                                        "todayAttendance": "92%",
                                        "recentAnnouncements": [
                                          "Holiday on Friday",
                                          "New academic session begins next month"
                                        ]
                                      },
                                      "timestamp": 1705315800000
                                    }
                                    """)
                    )
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Forbidden"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "School not found")
    })
    public ResponseEntity<ApiResponse<SchoolDashboardResponse>> getSchoolDashboard(
            @Parameter(description = "School ID", example = "550e8400-e29b-41d4-a716-446655440000")
            @PathVariable UUID schoolId,
            @RequestAttribute("role") String role,
            @RequestAttribute(value = "schoolId", required = false) UUID userSchoolId) {
        
        SchoolDashboardResponse dashboard = schoolService.getSchoolDashboard(schoolId, role, userSchoolId);
        ApiResponse<SchoolDashboardResponse> response = 
                ApiResponse.success("Dashboard data retrieved successfully", dashboard);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/count/status/{status}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Operation(
            summary = "Get school count by status",
            description = "Get total number of schools by status (SUPER_ADMIN only)"
    )
    public ResponseEntity<ApiResponse<Long>> getSchoolCountByStatus(
            @Parameter(description = "School status", example = "ACTIVE")
            @PathVariable SchoolStatus status) {
        
        long count = schoolService.getSchoolCountByStatus(status);
        ApiResponse<Long> response = ApiResponse.success("School count retrieved successfully", count);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/count/type/{schoolType}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Operation(
            summary = "Get school count by type",
            description = "Get total number of schools by type (SUPER_ADMIN only)"
    )
    public ResponseEntity<ApiResponse<Long>> getSchoolCountByType(
            @Parameter(description = "School type", example = "CBSE")
            @PathVariable SchoolType schoolType) {
        
        long count = schoolService.getSchoolCountByType(schoolType);
        ApiResponse<Long> response = ApiResponse.success("School count retrieved successfully", count);
        return ResponseEntity.ok(response);
    }
}
