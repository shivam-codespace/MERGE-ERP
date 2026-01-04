package com.mergeerp.paymentservice.service;

import com.mergeerp.paymentservice.dto.request.FeePaymentOrderRequest;
import com.mergeerp.paymentservice.dto.request.PaymentVerificationRequest;
import com.mergeerp.paymentservice.dto.response.FeePaymentResponse;
import com.mergeerp.paymentservice.dto.response.PaymentOrderResponse;
import com.mergeerp.paymentservice.dto.response.PaymentVerificationResponse;
import com.mergeerp.paymentservice.entity.FeePayment;

import java.util.List;
import java.util.UUID;

/**
 * Fee Payment Service Interface
 * Handles student fee payment operations
 */
public interface FeePaymentService {
    
    /**
     * Create fee payment order
     */
    PaymentOrderResponse createFeePaymentOrder(FeePaymentOrderRequest request);
    
    /**
     * Verify fee payment
     */
    PaymentVerificationResponse verifyFeePayment(PaymentVerificationRequest request);
    
    /**
     * Get fee payments for a student
     */
    List<FeePayment> getStudentFeePayments(UUID studentId);
    
    /**
     * Get fee payment by invoice number
     */
    FeePayment getFeePaymentByInvoice(String invoiceNumber);
    
    /**
     * Get fee payment by ID
     */
    FeePayment getFeePaymentById(UUID id);
}
