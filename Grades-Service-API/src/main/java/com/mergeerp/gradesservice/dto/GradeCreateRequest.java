package com.mergeerp.gradesservice.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GradeCreateRequest {

    @NotNull(message = "Student ID is required")
    private UUID studentId;

    @NotNull(message = "Exam ID is required")
    private UUID examId;

    @NotNull(message = "Subject ID is required")
    private UUID subjectId;

    @NotNull(message = "Teacher ID is required")
    private UUID teacherId;

    @NotNull(message = "School ID is required")
    private UUID schoolId;

    @NotNull(message = "Marks obtained is required")
    @PositiveOrZero(message = "Marks obtained must be zero or positive")
    private Double marksObtained;

    @NotNull(message = "Total marks is required")
    @Positive(message = "Total marks must be positive")
    private Double totalMarks;

    @Size(max = 500, message = "Remarks cannot exceed 500 characters")
    private String remarks;
}
