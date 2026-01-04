package com.mergeerp.feeservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SchoolFeeDashboardResponse {

    private Long totalInvoices;
    private Long paidInvoices;
    private Long unpaidInvoices;
    private Long overdueInvoices;
    private Double totalRevenueCollected;
    private Double pendingRevenue;
}
