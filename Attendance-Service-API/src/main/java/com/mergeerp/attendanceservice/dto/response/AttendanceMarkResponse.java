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
public class AttendanceMarkResponse {
    
    private UUID classId;
    private UUID sectionId;
    private LocalDate date;
    private Integer totalStudents;
    private Integer markedCount;
    private String message;
    private List<AttendanceResponse> attendanceRecords;
}
