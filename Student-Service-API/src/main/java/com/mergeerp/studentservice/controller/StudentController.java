package com.mergeerp.studentservice.controller;

import com.mergeerp.studentservice.dto.request.CreateStudentRequest;
import com.mergeerp.studentservice.dto.request.UpdateStudentRequest;
import com.mergeerp.studentservice.dto.response.ApiResponse;
import com.mergeerp.studentservice.dto.response.PaginatedResponse;
import com.mergeerp.studentservice.dto.response.StudentResponse;
import com.mergeerp.studentservice.service.StudentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/students")
@RequiredArgsConstructor
@Tag(name = "Student Management APIs", description = "CRUD APIs for managing students")
public class StudentController {

    private final StudentService studentService;

    @PostMapping("/create")
    @Operation(
            summary = "Create student profile",
            description = "Create a new student profile. Only SUPERADMIN and ADMIN roles can create students."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "201",
                    description = "Student created successfully",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ApiResponse.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "success": true,
                                      "message": "Student created successfully",
                                      "data": {
                                        "id": "550e8400-e29b-41d4-a716-446655440000",
                                        "userId": "550e8400-e29b-41d4-a716-446655440001",
                                        "enrollmentNumber": "STU2024001",
                                        "classId": "550e8400-e29b-41d4-a716-446655440002",
                                        "sectionId": "550e8400-e29b-41d4-a716-446655440003",
                                        "schoolId": "550e8400-e29b-41d4-a716-446655440004",
                                        "rollNumber": "001",
                                        "guardianId": "550e8400-e29b-41d4-a716-446655440005",
                                        "admissionDate": "2024-04-01",
                                        "academicYear": "2024-2025",
                                        "fullName": "John Doe",
                                        "email": "john.doe@student.greenwood.edu"
                                      },
                                      "timestamp": 1705315800000
                                    }
                                    """)
                    )
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid input"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Student already exists"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Insufficient permissions")
    })
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Student creation details",
            required = true,
            content = @Content(
                    mediaType = "application/json",
                    examples = @ExampleObject(value = """
                            {
                              "userId": "550e8400-e29b-41d4-a716-446655440001",
                              "enrollmentNumber": "STU2024001",
                              "classId": "550e8400-e29b-41d4-a716-446655440002",
                              "sectionId": "550e8400-e29b-41d4-a716-446655440003",
                              "schoolId": "550e8400-e29b-41d4-a716-446655440004",
                              "guardianId": "550e8400-e29b-41d4-a716-446655440005",
                              "rollNumber": "001",
                              "admissionDate": "2024-04-01",
                              "academicYear": "2024-2025"
                            }
                            """)
            )
    )
    public ResponseEntity<ApiResponse<StudentResponse>> createStudent(
            @Valid @RequestBody CreateStudentRequest request) {
        StudentResponse student = studentService.createStudent(request);
        ApiResponse<StudentResponse> response = ApiResponse.success("Student created successfully", student);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PutMapping("/{id}/update")
    @Operation(
            summary = "Update student profile",
            description = "Update an existing student profile. Only SUPERADMIN and ADMIN roles can update students."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Student updated successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Student not found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Insufficient permissions")
    })
    public ResponseEntity<ApiResponse<StudentResponse>> updateStudent(
            @Parameter(description = "Student ID", example = "550e8400-e29b-41d4-a716-446655440000")
            @PathVariable UUID id,
            @Valid @RequestBody UpdateStudentRequest request) {
        StudentResponse student = studentService.updateStudent(id, request);
        ApiResponse<StudentResponse> response = ApiResponse.success("Student updated successfully", student);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Get student by ID",
            description = "Retrieve student details by ID. Access control: SUPERADMIN (any), ADMIN (own school), TEACHER (own class), PARENT (own child), STUDENT (own profile)"
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Student retrieved successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Student not found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Insufficient permissions")
    })
    public ResponseEntity<ApiResponse<StudentResponse>> getStudentById(
            @Parameter(description = "Student ID", example = "550e8400-e29b-41d4-a716-446655440000")
            @PathVariable UUID id) {
        StudentResponse student = studentService.getStudentById(id);
        ApiResponse<StudentResponse> response = ApiResponse.success("Student retrieved successfully", student);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/enrollment/{enrollmentNumber}")
    @Operation(
            summary = "Get student by enrollment number",
            description = "Retrieve student details by enrollment number"
    )
    public ResponseEntity<ApiResponse<StudentResponse>> getStudentByEnrollmentNumber(
            @Parameter(description = "Enrollment number", example = "STU2024001")
            @PathVariable String enrollmentNumber) {
        StudentResponse student = studentService.getStudentByEnrollmentNumber(enrollmentNumber);
        ApiResponse<StudentResponse> response = ApiResponse.success("Student retrieved successfully", student);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/user/{userId}")
    @Operation(
            summary = "Get student by user ID",
            description = "Retrieve student details by user profile ID"
    )
    public ResponseEntity<ApiResponse<StudentResponse>> getStudentByUserId(
            @Parameter(description = "User ID", example = "550e8400-e29b-41d4-a716-446655440001")
            @PathVariable UUID userId) {
        StudentResponse student = studentService.getStudentByUserId(userId);
        ApiResponse<StudentResponse> response = ApiResponse.success("Student retrieved successfully", student);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/list")
    @Operation(
            summary = "List students with filters",
            description = "Get paginated list of students with optional filters. Smart filtering based on user role."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Students retrieved successfully",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(value = """
                                    {
                                      "success": true,
                                      "message": "Students retrieved successfully",
                                      "data": {
                                        "content": [
                                          {
                                            "id": "550e8400-e29b-41d4-a716-446655440000",
                                            "enrollmentNumber": "STU2024001",
                                            "fullName": "John Doe",
                                            "className": "Class 10-A"
                                          }
                                        ],
                                        "page": 0,
                                        "size": 20,
                                        "totalElements": 100,
                                        "totalPages": 5
                                      },
                                      "timestamp": 1705315800000
                                    }
                                    """)
                    )
            )
    })
    public ResponseEntity<ApiResponse<PaginatedResponse<StudentResponse>>> listStudents(
            @Parameter(description = "Page number (0-based)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size", example = "20")
            @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "School ID filter", example = "550e8400-e29b-41d4-a716-446655440004")
            @RequestParam(required = false) UUID schoolId,
            @Parameter(description = "Class ID filter", example = "550e8400-e29b-41d4-a716-446655440002")
            @RequestParam(required = false) UUID classId,
            @Parameter(description = "Section ID filter", example = "550e8400-e29b-41d4-a716-446655440003")
            @RequestParam(required = false) UUID sectionId) {
        
        PaginatedResponse<StudentResponse> students = studentService.listStudents(
                page, size, classId, schoolId, sectionId);
        ApiResponse<PaginatedResponse<StudentResponse>> response = 
                ApiResponse.success("Students retrieved successfully", students);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/guardian/{guardianId}")
    @Operation(
            summary = "Get students by guardian",
            description = "Return all students for a specific parent/guardian"
    )
    public ResponseEntity<ApiResponse<PaginatedResponse<StudentResponse>>> getStudentsByGuardian(
            @Parameter(description = "Guardian ID", example = "550e8400-e29b-41d4-a716-446655440005")
            @PathVariable UUID guardianId,
            @Parameter(description = "Page number (0-based)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size", example = "20")
            @RequestParam(defaultValue = "20") int size) {
        
        PaginatedResponse<StudentResponse> students = studentService.listStudentsByGuardian(
                guardianId, page, size);
        ApiResponse<PaginatedResponse<StudentResponse>> response = 
                ApiResponse.success("Students retrieved successfully", students);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/search")
    @Operation(
            summary = "Search students",
            description = "Search students by enrollment number, roll number, or academic year"
    )
    public ResponseEntity<ApiResponse<PaginatedResponse<StudentResponse>>> searchStudents(
            @Parameter(description = "Search query", example = "STU2024")
            @RequestParam String query,
            @Parameter(description = "Page number (0-based)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size", example = "20")
            @RequestParam(defaultValue = "20") int size) {
        
        PaginatedResponse<StudentResponse> students = studentService.searchStudents(query, page, size);
        ApiResponse<PaginatedResponse<StudentResponse>> response = 
                ApiResponse.success("Search results retrieved successfully", students);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(
            summary = "Delete student",
            description = "Delete a student profile. Only SUPERADMIN and ADMIN roles can delete students."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Student deleted successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Student not found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Insufficient permissions")
    })
    public ResponseEntity<ApiResponse<Void>> deleteStudent(
            @Parameter(description = "Student ID", example = "550e8400-e29b-41d4-a716-446655440000")
            @PathVariable UUID id) {
        studentService.deleteStudent(id);
        ApiResponse<Void> response = ApiResponse.success("Student deleted successfully", null);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/count/school/{schoolId}")
    @Operation(
            summary = "Get student count by school",
            description = "Get total number of students in a school"
    )
    public ResponseEntity<ApiResponse<Long>> getStudentCountBySchool(
            @Parameter(description = "School ID", example = "550e8400-e29b-41d4-a716-446655440004")
            @PathVariable UUID schoolId) {
        long count = studentService.getStudentCountBySchool(schoolId);
        ApiResponse<Long> response = ApiResponse.success("Student count retrieved successfully", count);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/count/class/{classId}")
    @Operation(
            summary = "Get student count by class",
            description = "Get total number of students in a class"
    )
    public ResponseEntity<ApiResponse<Long>> getStudentCountByClass(
            @Parameter(description = "Class ID", example = "550e8400-e29b-41d4-a716-446655440002")
            @PathVariable UUID classId) {
        long count = studentService.getStudentCountByClass(classId);
        ApiResponse<Long> response = ApiResponse.success("Student count retrieved successfully", count);
        return ResponseEntity.ok(response);
    }
}
