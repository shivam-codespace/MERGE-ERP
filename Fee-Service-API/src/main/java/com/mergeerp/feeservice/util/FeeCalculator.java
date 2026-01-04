package com.mergeerp.feeservice.util;

import com.mergeerp.feeservice.entity.FeeInvoice;
import com.mergeerp.feeservice.entity.FeeStructure;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.UUID;

@Component
public class FeeCalculator {

    public Double calculateTotalFee(FeeStructure structure) {
        return structure.getTuitionFee() +
               structure.getTransportFee() +
               structure.getExamFee() +
               structure.getLabFee() +
               structure.getSportsFee() +
               structure.getOtherFee();
    }

    public FeeInvoice.PaymentStatus calculatePaymentStatus(FeeInvoice invoice) {
        if (invoice.getPendingAmount() == 0) {
            return FeeInvoice.PaymentStatus.PAID;
        } else if (invoice.getAmountPaid() > 0 && invoice.getPendingAmount() > 0) {
            if (invoice.getDueDate().isBefore(LocalDate.now())) {
                return FeeInvoice.PaymentStatus.OVERDUE;
            }
            return FeeInvoice.PaymentStatus.PARTIAL;
        } else if (invoice.getDueDate().isBefore(LocalDate.now()) && invoice.getPendingAmount() > 0) {
            return FeeInvoice.PaymentStatus.OVERDUE;
        } else {
            return FeeInvoice.PaymentStatus.UNPAID;
        }
    }

    public String generateInvoiceNumber(UUID schoolId, Integer year, Integer month, Long count) {
        return String.format("SCH-%s-INV-%04d%02d-%04d", 
            schoolId.toString().substring(0, 8), 
            year, 
            month, 
            count);
    }
}
