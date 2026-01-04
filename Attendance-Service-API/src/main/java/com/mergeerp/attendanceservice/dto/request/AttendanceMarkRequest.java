package com.mergeerp.attendanceservice.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AttendanceMarkRequest {
    
    @NotNull(message = "Class ID is required")
    private UUID classId;
    
    @NotNull(message = "Section ID is required")
    private UUID sectionId;
    
    @NotNull(message = "Date is required")
    @PastOrPresent(message = "Date cannot be in the future")
    private LocalDate date;
    
    @NotEmpty(message = "Student attendance list cannot be empty")
    @Valid
    private List<StudentAttendanceRequest> students;
}
