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
public class TeacherAttendanceDashboardResponse {
    
    private UUID teacherId;
    private LocalDate today;
    private Integer totalClassesAssigned;
    private Integer classesMarkedToday;
    private Integer pendingClasses;
    private List<ClassAttendanceSummary> classSummaries;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ClassAttendanceSummary {
        private UUID classId;
        private UUID sectionId;
        private String className;
        private String sectionName;
        private Boolean markedToday;
        private Long totalStudents;
        private Long presentCount;
        private Double attendancePercentage;
    }
}
