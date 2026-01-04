package com.mergeerp.gradesservice.dto;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GradeUpdateRequest {

    @PositiveOrZero(message = "Marks obtained must be zero or positive")
    private Double marksObtained;

    @Positive(message = "Total marks must be positive")
    private Double totalMarks;

    @Size(max = 500, message = "Remarks cannot exceed 500 characters")
    private String remarks;
}
