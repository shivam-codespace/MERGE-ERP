package com.mergeerp.attendanceservice.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AttendanceMonthlyClassReportResponse {
    
    private UUID classId;
    private UUID sectionId;
    private Integer month;
    private Integer year;
    private Integer totalDays;
    private Long totalStudents;
    private Double averageAttendancePercentage;
    private List<StudentMonthlyAttendance> studentAttendances;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class StudentMonthlyAttendance {
        private UUID studentId;
        private Long presentDays;
        private Long absentDays;
        private Long lateDays;
        private Long halfDays;
        private Double attendancePercentage;
    }
}
