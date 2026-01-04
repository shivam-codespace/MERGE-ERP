package com.mergeerp.teacherservice.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Teacher dashboard response")
public class TeacherDashboardResponse {

    @Schema(description = "Number of classes assigned", example = "4")
    private Integer classesAssigned;

    @Schema(description = "Total number of students", example = "160")
    private Integer totalStudents;

    @Schema(description = "Today's attendance percentage", example = "89%")
    private String attendanceToday;

    @Schema(description = "Number of upcoming assignments", example = "5")
    private Integer upcomingAssignments;

    @Schema(description = "Number of recent grades submitted", example = "12")
    private Integer recentGradesSubmitted;
}
