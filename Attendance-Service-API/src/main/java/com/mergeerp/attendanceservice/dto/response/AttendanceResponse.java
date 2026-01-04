package com.mergeerp.attendanceservice.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AttendanceResponse {
    
    private UUID attendanceId;
    private UUID studentId;
    private UUID teacherId;
    private UUID classId;
    private UUID sectionId;
    private UUID schoolId;
    private LocalDate date;
    private String status;
    private String remarks;
    private Boolean correction;
    private Instant createdAt;
    private Instant updatedAt;
}
