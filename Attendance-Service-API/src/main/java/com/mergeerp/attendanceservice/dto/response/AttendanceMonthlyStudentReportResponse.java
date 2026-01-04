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
public class AttendanceMonthlyStudentReportResponse {
    
    private UUID studentId;
    private Integer month;
    private Integer year;
    private Integer totalDays;
    private Long presentDays;
    private Long absentDays;
    private Long lateDays;
    private Long halfDays;
    private Double attendancePercentage;
    private List<AttendanceResponse> dailyRecords;
}
