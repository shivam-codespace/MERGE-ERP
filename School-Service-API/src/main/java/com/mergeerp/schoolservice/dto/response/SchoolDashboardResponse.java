package com.mergeerp.schoolservice.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "School dashboard response")
public class SchoolDashboardResponse {

    @Schema(description = "Total teachers", example = "25")
    private Integer totalTeachers;

    @Schema(description = "Total students", example = "430")
    private Integer totalStudents;

    @Schema(description = "Total parents", example = "380")
    private Integer totalParents;

    @Schema(description = "Active classes", example = "18")
    private Integer activeClasses;

    @Schema(description = "Today's attendance", example = "92%")
    private String todayAttendance;

    @Schema(description = "Recent announcements")
    private List<String> recentAnnouncements;
}
