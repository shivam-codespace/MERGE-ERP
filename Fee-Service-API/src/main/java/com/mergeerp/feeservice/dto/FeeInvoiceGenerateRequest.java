package com.mergeerp.feeservice.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FeeInvoiceGenerateRequest {

    @NotNull(message = "Student ID is required")
    private UUID studentId;

    @NotNull(message = "Class ID is required")
    private UUID classId;

    @NotNull(message = "School ID is required")
    private UUID schoolId;

    @NotNull(message = "Fee structure ID is required")
    private UUID feeStructureId;

    @NotBlank(message = "Billing period is required")
    @Pattern(regexp = "MONTHLY|QUARTERLY|YEARLY", message = "Billing period must be MONTHLY, QUARTERLY, or YEARLY")
    private String billingPeriod;

    @NotNull(message = "Month is required")
    @Min(value = 1, message = "Month must be between 1 and 12")
    @Max(value = 12, message = "Month must be between 1 and 12")
    private Integer month;

    @NotNull(message = "Year is required")
    @Min(value = 2000, message = "Year must be 2000 or later")
    private Integer year;

    @NotNull(message = "Due date is required")
    @Future(message = "Due date must be in the future")
    private LocalDate dueDate;

    @Size(max = 500, message = "Comments cannot exceed 500 characters")
    private String comments;
}
