package com.mergeerp.attendanceservice.dto.request;

import com.mergeerp.attendanceservice.enums.AttendanceStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StudentAttendanceRequest {
    
    @NotNull(message = "Student ID is required")
    private UUID studentId;
    
    @NotNull(message = "Attendance status is required")
    private AttendanceStatus status;
    
    private String remarks;
}
