package com.mergeerp.gradesservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GradeResponse {

    private UUID id;
    private UUID studentId;
    private UUID examId;
    private UUID subjectId;
    private UUID teacherId;
    private UUID schoolId;
    private Double marksObtained;
    private Double totalMarks;
    private Double percentage;
    private String gradeValue;
    private String remarks;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private UUID createdBy;
}
