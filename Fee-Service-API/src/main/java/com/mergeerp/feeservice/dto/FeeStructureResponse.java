package com.mergeerp.feeservice.dto;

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
public class FeeStructureResponse {

    private UUID id;
    private UUID schoolId;
    private UUID classId;
    private String academicYear;
    private Double tuitionFee;
    private Double transportFee;
    private Double examFee;
    private Double labFee;
    private Double sportsFee;
    private Double otherFee;
    private Double totalFee;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private UUID createdBy;
}
