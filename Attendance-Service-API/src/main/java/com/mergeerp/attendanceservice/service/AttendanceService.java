package com.mergeerp.attendanceservice.service;

import com.mergeerp.attendanceservice.dto.request.AttendanceMarkRequest;
import com.mergeerp.attendanceservice.dto.request.AttendanceUpdateRequest;
import com.mergeerp.attendanceservice.dto.response.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface AttendanceService {
    
    AttendanceMarkResponse markAttendance(AttendanceMarkRequest request, UUID teacherId, UUID schoolId);
    
    AttendanceResponse updateAttendance(UUID attendanceId, AttendanceUpdateRequest request, UUID teacherId);
    
    List<AttendanceResponse> getAttendanceByStudent(UUID studentId, LocalDate fromDate, LocalDate toDate, 
                                                     String role, UUID requestingUserId, UUID requestingSchoolId);
    
    List<AttendanceResponse> getClassAttendance(UUID classId, UUID sectionId, LocalDate date, 
                                                 String role, UUID requestingUserId, UUID requestingSchoolId);
    
    AttendanceDailyReportResponse getDailyReport(UUID schoolId, LocalDate date, 
                                                  String role, UUID requestingSchoolId);
    
    AttendanceMonthlyStudentReportResponse getMonthlyStudentReport(UUID studentId, int month, int year, 
                                                                    String role, UUID requestingUserId);
    
    AttendanceMonthlyClassReportResponse getMonthlyClassReport(UUID classId, UUID sectionId, 
                                                                int month, int year);
    
    SchoolAttendanceDashboardResponse getSchoolDashboard(UUID schoolId, String role, UUID requestingSchoolId);
    
    TeacherAttendanceDashboardResponse getTeacherDashboard(UUID teacherId, UUID requestingUserId);
    
    StudentAttendanceDashboardResponse getStudentDashboard(UUID studentId, String role, UUID requestingUserId);
}
