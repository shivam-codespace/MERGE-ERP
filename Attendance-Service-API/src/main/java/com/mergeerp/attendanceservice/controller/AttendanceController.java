package com.mergeerp.attendanceservice.controller;

import com.mergeerp.attendanceservice.dto.request.AttendanceMarkRequest;
import com.mergeerp.attendanceservice.dto.request.AttendanceUpdateRequest;
import com.mergeerp.attendanceservice.dto.response.*;
import com.mergeerp.attendanceservice.service.AttendanceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/attendance")
@RequiredArgsConstructor
@Tag(name = "Attendance Management", description = "APIs for managing student attendance")
@SecurityRequirement(name = "bearerAuth")
public class AttendanceController {
    
    private final AttendanceService attendanceService;
    
    @PostMapping("/mark")
    @PreAuthorize("hasRole('ROLE_TEACHER')")
    @Operation(summary = "Mark attendance", description = "Teachers can mark attendance for their classes")
    public ResponseEntity<ApiResponse<AttendanceMarkResponse>> markAttendance(
            @Valid @RequestBody AttendanceMarkRequest request,
            Authentication authentication) {
        
        Map<String, Object> principal = (Map<String, Object>) authentication.getPrincipal();
        UUID teacherId = UUID.fromString(principal.get("teacherId").toString());
        UUID schoolId = UUID.fromString(principal.get("schoolId").toString());
        
        AttendanceMarkResponse response = attendanceService.markAttendance(request, teacherId, schoolId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Attendance marked successfully", response));
    }
    
    @PutMapping("/{attendanceId}")
    @PreAuthorize("hasRole('ROLE_TEACHER')")
    @Operation(summary = "Update attendance", description = "Teachers can update attendance records they created")
    public ResponseEntity<ApiResponse<AttendanceResponse>> updateAttendance(
            @PathVariable UUID attendanceId,
            @Valid @RequestBody AttendanceUpdateRequest request,
            Authentication authentication) {
        
        Map<String, Object> principal = (Map<String, Object>) authentication.getPrincipal();
        UUID teacherId = UUID.fromString(principal.get("teacherId").toString());
        
        AttendanceResponse response = attendanceService.updateAttendance(attendanceId, request, teacherId);
        return ResponseEntity.ok(ApiResponse.success("Attendance updated successfully", response));
    }

    @GetMapping("/student/{studentId}")
    @PreAuthorize("hasAnyRole('ROLE_SUPER_ADMIN', 'ROLE_SCHOOL_ADMIN', 'ROLE_TEACHER', 'ROLE_STUDENT', 'ROLE_PARENT')")
    @Operation(summary = "Get student attendance", description = "Get attendance records for a specific student")
    public ResponseEntity<ApiResponse<List<AttendanceResponse>>> getAttendanceByStudent(
            @PathVariable UUID studentId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            Authentication authentication) {
        
        Map<String, Object> principal = (Map<String, Object>) authentication.getPrincipal();
        String role = principal.get("role").toString();
        UUID requestingUserId = UUID.fromString(principal.get("userId").toString());
        UUID requestingSchoolId = principal.get("schoolId") != null ? 
                UUID.fromString(principal.get("schoolId").toString()) : null;
        
        List<AttendanceResponse> response = attendanceService.getAttendanceByStudent(
                studentId, fromDate, toDate, role, requestingUserId, requestingSchoolId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    @GetMapping("/class/{classId}/section/{sectionId}")
    @PreAuthorize("hasAnyRole('ROLE_SUPER_ADMIN', 'ROLE_SCHOOL_ADMIN', 'ROLE_TEACHER')")
    @Operation(summary = "Get class attendance", description = "Get attendance for a specific class/section on a date")
    public ResponseEntity<ApiResponse<List<AttendanceResponse>>> getClassAttendance(
            @PathVariable UUID classId,
            @PathVariable UUID sectionId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            Authentication authentication) {
        
        Map<String, Object> principal = (Map<String, Object>) authentication.getPrincipal();
        String role = principal.get("role").toString();
        UUID requestingUserId = UUID.fromString(principal.get("userId").toString());
        UUID requestingSchoolId = principal.get("schoolId") != null ? 
                UUID.fromString(principal.get("schoolId").toString()) : null;
        
        List<AttendanceResponse> response = attendanceService.getClassAttendance(
                classId, sectionId, date, role, requestingUserId, requestingSchoolId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    @GetMapping("/report/daily")
    @PreAuthorize("hasAnyRole('ROLE_SUPER_ADMIN', 'ROLE_SCHOOL_ADMIN')")
    @Operation(summary = "Get daily report", description = "Get daily attendance report for a school")
    public ResponseEntity<ApiResponse<AttendanceDailyReportResponse>> getDailyReport(
            @RequestParam UUID schoolId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            Authentication authentication) {
        
        Map<String, Object> principal = (Map<String, Object>) authentication.getPrincipal();
        String role = principal.get("role").toString();
        UUID requestingSchoolId = principal.get("schoolId") != null ? 
                UUID.fromString(principal.get("schoolId").toString()) : null;
        
        AttendanceDailyReportResponse response = attendanceService.getDailyReport(
                schoolId, date, role, requestingSchoolId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/report/student/{studentId}/month/{month}/year/{year}")
    @PreAuthorize("hasAnyRole('ROLE_SUPER_ADMIN', 'ROLE_SCHOOL_ADMIN', 'ROLE_TEACHER', 'ROLE_STUDENT', 'ROLE_PARENT')")
    @Operation(summary = "Get monthly student report", description = "Get monthly attendance report for a student")
    public ResponseEntity<ApiResponse<AttendanceMonthlyStudentReportResponse>> getMonthlyStudentReport(
            @PathVariable UUID studentId,
            @PathVariable int month,
            @PathVariable int year,
            Authentication authentication) {
        
        Map<String, Object> principal = (Map<String, Object>) authentication.getPrincipal();
        String role = principal.get("role").toString();
        UUID requestingUserId = UUID.fromString(principal.get("userId").toString());
        
        AttendanceMonthlyStudentReportResponse response = attendanceService.getMonthlyStudentReport(
                studentId, month, year, role, requestingUserId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    @GetMapping("/report/class/{classId}/section/{sectionId}/{month}/{year}")
    @PreAuthorize("hasAnyRole('ROLE_SUPER_ADMIN', 'ROLE_SCHOOL_ADMIN', 'ROLE_TEACHER')")
    @Operation(summary = "Get monthly class report", description = "Get monthly attendance report for a class")
    public ResponseEntity<ApiResponse<AttendanceMonthlyClassReportResponse>> getMonthlyClassReport(
            @PathVariable UUID classId,
            @PathVariable UUID sectionId,
            @PathVariable int month,
            @PathVariable int year) {
        
        AttendanceMonthlyClassReportResponse response = attendanceService.getMonthlyClassReport(
                classId, sectionId, month, year);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    @GetMapping("/dashboard/school/{schoolId}")
    @PreAuthorize("hasAnyRole('ROLE_SUPER_ADMIN', 'ROLE_SCHOOL_ADMIN')")
    @Operation(summary = "Get school dashboard", description = "Get attendance dashboard for a school")
    public ResponseEntity<ApiResponse<SchoolAttendanceDashboardResponse>> getSchoolDashboard(
            @PathVariable UUID schoolId,
            Authentication authentication) {
        
        Map<String, Object> principal = (Map<String, Object>) authentication.getPrincipal();
        String role = principal.get("role").toString();
        UUID requestingSchoolId = principal.get("schoolId") != null ? 
                UUID.fromString(principal.get("schoolId").toString()) : null;
        
        SchoolAttendanceDashboardResponse response = attendanceService.getSchoolDashboard(
                schoolId, role, requestingSchoolId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    @GetMapping("/dashboard/teacher/{teacherId}")
    @PreAuthorize("hasRole('ROLE_TEACHER')")
    @Operation(summary = "Get teacher dashboard", description = "Get attendance dashboard for a teacher")
    public ResponseEntity<ApiResponse<TeacherAttendanceDashboardResponse>> getTeacherDashboard(
            @PathVariable UUID teacherId,
            Authentication authentication) {
        
        Map<String, Object> principal = (Map<String, Object>) authentication.getPrincipal();
        UUID requestingUserId = UUID.fromString(principal.get("userId").toString());
        
        TeacherAttendanceDashboardResponse response = attendanceService.getTeacherDashboard(
                teacherId, requestingUserId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    @GetMapping("/dashboard/student/{studentId}")
    @PreAuthorize("hasAnyRole('ROLE_STUDENT', 'ROLE_PARENT')")
    @Operation(summary = "Get student dashboard", description = "Get attendance dashboard for a student")
    public ResponseEntity<ApiResponse<StudentAttendanceDashboardResponse>> getStudentDashboard(
            @PathVariable UUID studentId,
            Authentication authentication) {
        
        Map<String, Object> principal = (Map<String, Object>) authentication.getPrincipal();
        String role = principal.get("role").toString();
        UUID requestingUserId = UUID.fromString(principal.get("userId").toString());
        
        StudentAttendanceDashboardResponse response = attendanceService.getStudentDashboard(
                studentId, role, requestingUserId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
