package com.mergeerp.attendanceservice.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentAttendanceDashboardResponse {
    
    private UUID studentId;
    private LocalDate today;
    private String todayStatus;
    private Long totalDaysThisMonth;
    private Long presentDaysThisMonth;
    private Long absentDaysThisMonth;
    private Double monthlyAttendancePercentage;
    private Double yearlyAttendancePercentage;
    private List<AttendanceResponse> recentAttendance;
}
