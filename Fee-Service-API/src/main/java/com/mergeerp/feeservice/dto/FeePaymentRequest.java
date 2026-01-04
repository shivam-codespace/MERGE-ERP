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
public class FeePaymentRequest {

    @NotNull(message = "Invoice ID is required")
    private UUID invoiceId;

    @NotNull(message = "Amount paid is required")
    @Positive(message = "Amount paid must be positive")
    private Double amountPaid;

    @NotBlank(message = "Payment mode is required")
    @Pattern(regexp = "CASH|UPI|CARD|NET_BANKING", message = "Payment mode must be CASH, UPI, CARD, or NET_BANKING")
    private String paymentMode;

    @Size(max = 100, message = "Transaction ID cannot exceed 100 characters")
    private String transactionId;

    @NotNull(message = "Payment date is required")
    @PastOrPresent(message = "Payment date cannot be in the future")
    private LocalDate paymentDate;

    @Size(max = 500, message = "Remarks cannot exceed 500 characters")
    private String remarks;
}
