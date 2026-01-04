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
public class GradeDashboardResponse {

    private Double overallPercentage;
    private Map<String, Long> gradeDistribution;
    private List<RecentGrade> recentGrades;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class RecentGrade {
        private String subject;
        private Double percentage;
        private String gradeValue;
    }
}
