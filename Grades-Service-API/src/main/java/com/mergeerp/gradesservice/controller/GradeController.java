package com.mergeerp.gradesservice.controller;

import com.mergeerp.gradesservice.dto.*;
import com.mergeerp.gradesservice.service.GradeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/grades")
@RequiredArgsConstructor
@Tag(name = "Grades Management", description = "APIs for managing student grades")
@SecurityRequirement(name = "Bearer Authentication")
public class GradeController {

    private final GradeService gradeService;

    @PostMapping
    @Operation(summary = "Create a new grade record", 
               description = "Create a grade entry for a student. Teachers can create for their students, School Admins for their school, Super Admins for all.")
    public ResponseEntity<GradeResponse> createGrade(
            @Valid @RequestBody GradeCreateRequest request,
            @RequestHeader("Authorization") String token) {
        GradeResponse response = gradeService.createGrade(request, token.replace("Bearer ", ""));
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PutMapping("/{gradeId}")
    @Operation(summary = "Update an existing grade", 
               description = "Update grade marks and remarks. Teachers can update their own grades, School Admins can update grades in their school.")
    public ResponseEntity<GradeResponse> updateGrade(
            @PathVariable UUID gradeId,
            @Valid @RequestBody GradeUpdateRequest request,
            @RequestHeader("Authorization") String token) {
        GradeResponse response = gradeService.updateGrade(gradeId, request, token.replace("Bearer ", ""));
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{gradeId}")
    @Operation(summary = "Delete a grade (soft delete)", 
               description = "Soft delete a grade record. Only School Admins and Super Admins can delete grades.")
    public ResponseEntity<Void> deleteGrade(
            @PathVariable UUID gradeId,
            @RequestHeader("Authorization") String token) {
        gradeService.deleteGrade(gradeId, token.replace("Bearer ", ""));
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{gradeId}")
    @Operation(summary = "Get grade by ID", 
               description = "Retrieve a specific grade record. Access is role-based.")
    public ResponseEntity<GradeResponse> getGradeById(
            @PathVariable UUID gradeId,
            @RequestHeader("Authorization") String token) {
        GradeResponse response = gradeService.getGradeById(gradeId, token.replace("Bearer ", ""));
        return ResponseEntity.ok(response);
    }

    @GetMapping("/student/{studentId}")
    @Operation(summary = "Get all grades for a student", 
               description = "Retrieve all grades for a specific student with pagination. Students can view their own, parents their child's, teachers their assigned students.")
    public ResponseEntity<Page<GradeResponse>> getGradesByStudent(
            @PathVariable UUID studentId,
            @RequestHeader("Authorization") String token,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        Page<GradeResponse> response = gradeService.getGradesByStudent(
                studentId, token.replace("Bearer ", ""), pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "List all grades with filters", 
               description = "List grades with optional filters for school, class, exam, subject, teacher, and grade value. Supports pagination and sorting.")
    public ResponseEntity<Page<GradeResponse>> listGrades(
            @RequestParam(required = false) UUID schoolId,
            @RequestParam(required = false) UUID classId,
            @RequestParam(required = false) UUID examId,
            @RequestParam(required = false) UUID subjectId,
            @RequestParam(required = false) UUID teacherId,
            @RequestParam(required = false) String gradeValue,
            @RequestHeader("Authorization") String token,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        Page<GradeResponse> response = gradeService.listGrades(
                schoolId, classId, examId, subjectId, teacherId, gradeValue, 
                token.replace("Bearer ", ""), pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/student/{studentId}/dashboard")
    @Operation(summary = "Get student grade dashboard", 
               description = "Get comprehensive grade statistics for a student including overall percentage, grade distribution, and recent grades.")
    public ResponseEntity<GradeDashboardResponse> getStudentDashboard(
            @PathVariable UUID studentId,
            @RequestHeader("Authorization") String token) {
        GradeDashboardResponse response = gradeService.getStudentDashboard(
                studentId, token.replace("Bearer ", ""));
        return ResponseEntity.ok(response);
    }

    @GetMapping("/teacher/{teacherId}/dashboard")
    @Operation(summary = "Get teacher grade dashboard", 
               description = "Get comprehensive statistics for a teacher including total graded students, average class percentage, grade distribution, and recent graded students.")
    public ResponseEntity<TeacherDashboardResponse> getTeacherDashboard(
            @PathVariable UUID teacherId,
            @RequestHeader("Authorization") String token) {
        TeacherDashboardResponse response = gradeService.getTeacherDashboard(
                teacherId, token.replace("Bearer ", ""));
        return ResponseEntity.ok(response);
    }
}
