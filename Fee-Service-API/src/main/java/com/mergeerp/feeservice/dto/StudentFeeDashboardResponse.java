package com.mergeerp.feeservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentFeeDashboardResponse {

    private Integer pendingInvoices;
    private Double totalPendingAmount;
    private List<LastPayment> lastPayments;
    private String overallStatus;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class LastPayment {
        private Double amountPaid;
        private LocalDate date;
        private String paymentMode;
    }
}
