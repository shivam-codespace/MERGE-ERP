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
public class StudentGradeResponse {

    private UUID id;
    private String subjectName;
    private String examName;
    private Double marksObtained;
    private Double totalMarks;
    private Double percentage;
    private String gradeValue;
    private String remarks;
    private LocalDateTime createdAt;
}
