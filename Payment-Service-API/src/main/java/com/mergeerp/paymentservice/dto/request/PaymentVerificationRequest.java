package com.mergeerp.paymentservice.dto.request;

import jakarta.validation.constraints.NotBlank;

/**
 * Payment Verification Request DTO
 * Used to verify payment after gateway callback
 */
public class PaymentVerificationRequest {
    
    @NotBlank(message = "Order ID is required")
    private String orderId;
    
    @NotBlank(message = "Payment ID is required")
    private String paymentId;
    
    @NotBlank(message = "Signature is required")
    private String signature;
    
    // Constructors
    public PaymentVerificationRequest() {}
    
    // Getters and Setters
    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }
    
    public String getPaymentId() { return paymentId; }
    public void setPaymentId(String paymentId) { this.paymentId = paymentId; }
    
    public String getSignature() { return signature; }
    public void setSignature(String signature) { this.signature = signature; }
}
