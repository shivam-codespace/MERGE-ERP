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
public class FeePaymentResponse {

    private UUID id;
    private UUID invoiceId;
    private UUID studentId;
    private UUID schoolId;
    private Double amountPaid;
    private String paymentMode;
    private String transactionId;
    private LocalDate paymentDate;
    private String remarks;
    private LocalDateTime createdAt;
}
