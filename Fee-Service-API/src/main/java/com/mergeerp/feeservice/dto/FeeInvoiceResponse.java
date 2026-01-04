package com.mergeerp.feeservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FeeInvoiceResponse {

    private UUID id;
    private String invoiceNumber;
    private UUID studentId;
    private UUID schoolId;
    private UUID classId;
    private UUID feeStructureId;
    private String billingPeriod;
    private Integer month;
    private Integer year;
    private Double amountDue;
    private Double amountPaid;
    private Double pendingAmount;
    private LocalDate dueDate;
    private String paymentStatus;
    private String comments;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
