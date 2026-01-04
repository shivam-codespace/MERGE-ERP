package com.mergeerp.teacherservice.controller;

import com.mergeerp.teacherservice.dto.request.TeacherCreateRequest;
import com.mergeerp.teacherservice.dto.request.TeacherStatusUpdateRequest;
import com.mergeerp.teacherservice.dto.request.TeacherUpdateRequest;
import com.mergeerp.teacherservice.dto.response.ApiResponse;
import com.mergeerp.teacherservice.dto.response.PaginatedResponse;
import com.mergeerp.teacherservice.dto.response.TeacherDashboardResponse;
import com.mergeerp.teacherservice.dto.response.TeacherResponse;
import com.mergeerp.teacherservice.enums.TeacherStatus;
import com.mergeerp.teacherservice.service.TeacherService;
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
@RequestMapping("/teachers")
@RequiredArgsConstructor
@Tag(name = "Teacher Management", description = "APIs for managing teachers")
@SecurityRequirement(name = "bearerAuth")
public class TeacherController {

    private final TeacherService teacherService;

    @PostMapping
    @PreAuthorize("hasRole('SCHOOL_ADMIN')")
    @Operation(
            summary = "Create teacher account",
            description = "Create a new teacher account. Only SCHOOL_ADMIN can create teachers for their school."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "201",
                    description = "Teacher created successfully",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ApiResponse.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "success": true,
                                      "message": "Teacher created successfully",
                                      "data": {
                                        "id": "550e8400-e29b-41d4-a716-446655440000",
                                        "firstName": "John",
                                        "lastName": "Doe",
                                        "fullName": "John Doe",
                                        "email": "john.doe@school.com",
                                        "phone": "+1234567890",
                                        "teacherCode": "TCH202400001",
                                        "status": "ACTIVE"
                                      },
                                      "timestamp": 1705315800000
                                    }
                                    """)
                    )
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid input"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Forbidden - Not a school admin"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Email or phone already exists")
    })
    public ResponseEntity<ApiResponse<TeacherResponse>> createTeacher(
            @Valid @RequestBody TeacherCreateRequest request,
            @RequestAttribute("userId") UUID createdBy,
            @RequestAttribute("schoolId") UUID schoolAdminSchoolId) {
        
        TeacherResponse teacher = teacherService.createTeacher(request, createdBy, schoolAdminSchoolId);
        ApiResponse<TeacherResponse> response = ApiResponse.success("Teacher created successfully", teacher);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/{teacherId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'TEACHER')")
    @Operation(
            summary = "Get teacher by ID",
            description = "Retrieve teacher details by ID. Access: SUPER_ADMIN (any), SCHOOL_ADMIN (own school), TEACHER (own profile)"
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Teacher retrieved successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Teacher not found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Forbidden")
    })
    public ResponseEntity<ApiResponse<TeacherResponse>> getTeacherById(
            @Parameter(description = "Teacher ID", example = "550e8400-e29b-41d4-a716-446655440000")
            @PathVariable UUID teacherId,
            @RequestAttribute("role") String role,
            @RequestAttribute("userId") UUID userId,
            @RequestAttribute(value = "schoolId", required = false) UUID userSchoolId) {
        
        TeacherResponse teacher = teacherService.getTeacherById(teacherId, role, userId, userSchoolId);
        ApiResponse<TeacherResponse> response = ApiResponse.success("Teacher retrieved successfully", teacher);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    @Operation(
            summary = "List all teachers",
            description = "Get paginated list of teachers. SUPER_ADMIN sees all, SCHOOL_ADMIN sees only their school's teachers."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Teachers retrieved successfully",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(value = """
                                    {
                                      "success": true,
                                      "message": "Teachers retrieved successfully",
                                      "data": {
                                        "content": [
                                          {
                                            "id": "550e8400-e29b-41d4-a716-446655440000",
                                            "fullName": "John Doe",
                                            "email": "john.doe@school.com",
                                            "teacherCode": "TCH202400001",
                                            "status": "ACTIVE"
                                          }
                                        ],
                                        "page": 0,
                                        "size": 20,
                                        "totalElements": 50,
                                        "totalPages": 3
                                      },
                                      "timestamp": 1705315800000
                                    }
                                    """)
                    )
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Forbidden")
    })
    public ResponseEntity<ApiResponse<PaginatedResponse<TeacherResponse>>> getAllTeachers(
            @Parameter(description = "Page number (0-based)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size", example = "20")
            @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "School ID filter (SUPER_ADMIN only)", example = "550e8400-e29b-41d4-a716-446655440001")
            @RequestParam(required = false) UUID schoolId,
            @Parameter(description = "Status filter", example = "ACTIVE")
            @RequestParam(required = false) TeacherStatus status,
            @Parameter(description = "Subject filter", example = "Mathematics")
            @RequestParam(required = false) String subject,
            @Parameter(description = "Search by name/email/phone", example = "John")
            @RequestParam(required = false) String search,
            @RequestAttribute("role") String role,
            @RequestAttribute(value = "schoolId", required = false) UUID userSchoolId) {
        
        PaginatedResponse<TeacherResponse> teachers = teacherService.getAllTeachers(
                page, size, role, userSchoolId, schoolId, status, subject, search
        );
        ApiResponse<PaginatedResponse<TeacherResponse>> response = 
                ApiResponse.success("Teachers retrieved successfully", teachers);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{teacherId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'TEACHER')")
    @Operation(
            summary = "Update teacher profile",
            description = "Update teacher profile. SUPER_ADMIN (full), SCHOOL_ADMIN (own school), TEACHER (own profile only)"
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Teacher updated successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Teacher not found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Forbidden")
    })
    public ResponseEntity<ApiResponse<TeacherResponse>> updateTeacher(
            @Parameter(description = "Teacher ID", example = "550e8400-e29b-41d4-a716-446655440000")
            @PathVariable UUID teacherId,
            @Valid @RequestBody TeacherUpdateRequest request,
            @RequestAttribute("role") String role,
            @RequestAttribute("userId") UUID userId,
            @RequestAttribute(value = "schoolId", required = false) UUID userSchoolId) {
        
        TeacherResponse teacher = teacherService.updateTeacher(teacherId, request, role, userId, userSchoolId);
        ApiResponse<TeacherResponse> response = ApiResponse.success("Teacher updated successfully", teacher);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{teacherId}/status")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    @Operation(
            summary = "Change teacher status",
            description = "Change teacher status. SUPER_ADMIN (any), SCHOOL_ADMIN (own school only)"
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Status updated successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Teacher not found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Forbidden")
    })
    public ResponseEntity<ApiResponse<TeacherResponse>> updateTeacherStatus(
            @Parameter(description = "Teacher ID", example = "550e8400-e29b-41d4-a716-446655440000")
            @PathVariable UUID teacherId,
            @Valid @RequestBody TeacherStatusUpdateRequest request,
            @RequestAttribute("role") String role,
            @RequestAttribute(value = "schoolId", required = false) UUID userSchoolId) {
        
        TeacherResponse teacher = teacherService.updateStatus(teacherId, request, role, userSchoolId);
        ApiResponse<TeacherResponse> response = ApiResponse.success("Teacher status updated successfully", teacher);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{teacherId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    @Operation(
            summary = "Delete teacher (soft delete)",
            description = "Soft delete teacher. SUPER_ADMIN (any), SCHOOL_ADMIN (own school only)"
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Teacher deleted successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Teacher not found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Forbidden")
    })
    public ResponseEntity<ApiResponse<Void>> deleteTeacher(
            @Parameter(description = "Teacher ID", example = "550e8400-e29b-41d4-a716-446655440000")
            @PathVariable UUID teacherId,
            @RequestAttribute("role") String role,
            @RequestAttribute(value = "schoolId", required = false) UUID userSchoolId) {
        
        teacherService.deleteTeacher(teacherId, role, userSchoolId);
        ApiResponse<Void> response = ApiResponse.success("Teacher deleted successfully", null);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{teacherId}/dashboard")
    @PreAuthorize("hasRole('TEACHER')")
    @Operation(
            summary = "Get teacher dashboard",
            description = "Get teacher dashboard data. Only the teacher can view their own dashboard."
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
                                        "classesAssigned": 4,
                                        "totalStudents": 160,
                                        "attendanceToday": "89%",
                                        "upcomingAssignments": 5,
                                        "recentGradesSubmitted": 12
                                      },
                                      "timestamp": 1705315800000
                                    }
                                    """)
                    )
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Forbidden"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Teacher not found")
    })
    public ResponseEntity<ApiResponse<TeacherDashboardResponse>> getTeacherDashboard(
            @Parameter(description = "Teacher ID", example = "550e8400-e29b-41d4-a716-446655440000")
            @PathVariable UUID teacherId,
            @RequestAttribute("userId") UUID requestingUserId) {
        
        TeacherDashboardResponse dashboard = teacherService.getTeacherDashboard(teacherId, requestingUserId);
        ApiResponse<TeacherDashboardResponse> response = 
                ApiResponse.success("Dashboard data retrieved successfully", dashboard);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/count/school/{schoolId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    @Operation(
            summary = "Get teacher count by school",
            description = "Get total number of teachers in a school"
    )
    public ResponseEntity<ApiResponse<Long>> getTeacherCountBySchool(
            @Parameter(description = "School ID", example = "550e8400-e29b-41d4-a716-446655440001")
            @PathVariable UUID schoolId) {
        
        long count = teacherService.getTeacherCountBySchool(schoolId);
        ApiResponse<Long> response = ApiResponse.success("Teacher count retrieved successfully", count);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/count/status/{status}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Operation(
            summary = "Get teacher count by status",
            description = "Get total number of teachers by status (SUPER_ADMIN only)"
    )
    public ResponseEntity<ApiResponse<Long>> getTeacherCountByStatus(
            @Parameter(description = "Teacher status", example = "ACTIVE")
            @PathVariable TeacherStatus status) {
        
        long count = teacherService.getTeacherCountByStatus(status);
        ApiResponse<Long> response = ApiResponse.success("Teacher count retrieved successfully", count);
        return ResponseEntity.ok(response);
    }
}
