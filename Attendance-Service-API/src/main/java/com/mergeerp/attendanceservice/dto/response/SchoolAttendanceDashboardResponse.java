package com.mergeerp.attendanceservice.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SchoolAttendanceDashboardResponse {
    
    private UUID schoolId;
    private LocalDate today;
    private Long totalStudents;
    private Long presentToday;
    private Long absentToday;
    private Double todayAttendancePercentage;
    private Double weeklyAveragePercentage;
    private Double monthlyAveragePercentage;
    private Long totalClassesMarked;
    private Long pendingClasses;
}
