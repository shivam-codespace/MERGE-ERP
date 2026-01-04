package com.mergeerp.feeservice.dto;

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
public class FeeStructureCreateRequest {

    @NotNull(message = "School ID is required")
    private UUID schoolId;

    @NotNull(message = "Class ID is required")
    private UUID classId;

    @NotBlank(message = "Academic year is required")
    @Pattern(regexp = "\\d{4}-\\d{4}", message = "Academic year must be in format YYYY-YYYY (e.g., 2024-2025)")
    private String academicYear;

    @NotNull(message = "Tuition fee is required")
    @PositiveOrZero(message = "Tuition fee must be zero or positive")
    private Double tuitionFee;

    @NotNull(message = "Transport fee is required")
    @PositiveOrZero(message = "Transport fee must be zero or positive")
    private Double transportFee;

    @NotNull(message = "Exam fee is required")
    @PositiveOrZero(message = "Exam fee must be zero or positive")
    private Double examFee;

    @NotNull(message = "Lab fee is required")
    @PositiveOrZero(message = "Lab fee must be zero or positive")
    private Double labFee;

    @NotNull(message = "Sports fee is required")
    @PositiveOrZero(message = "Sports fee must be zero or positive")
    private Double sportsFee;

    @NotNull(message = "Other fee is required")
    @PositiveOrZero(message = "Other fee must be zero or positive")
    private Double otherFee;
}
