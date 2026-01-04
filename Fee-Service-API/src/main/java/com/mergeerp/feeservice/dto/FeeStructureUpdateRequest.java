package com.mergeerp.feeservice.dto;

import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FeeStructureUpdateRequest {

    @PositiveOrZero(message = "Tuition fee must be zero or positive")
    private Double tuitionFee;

    @PositiveOrZero(message = "Transport fee must be zero or positive")
    private Double transportFee;

    @PositiveOrZero(message = "Exam fee must be zero or positive")
    private Double examFee;

    @PositiveOrZero(message = "Lab fee must be zero or positive")
    private Double labFee;

    @PositiveOrZero(message = "Sports fee must be zero or positive")
    private Double sportsFee;

    @PositiveOrZero(message = "Other fee must be zero or positive")
    private Double otherFee;
}
