package com.mergeerp.gradesservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TeacherDashboardResponse {

    private Long totalGradedStudents;
    private Double averageClassPercentage;
    private Map<String, Long> gradeDistribution;
    private List<RecentGraded> recentGraded;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class RecentGraded {
        private String studentName;
        private String subject;
        private Double percentage;
        private String gradeValue;
    }
}
