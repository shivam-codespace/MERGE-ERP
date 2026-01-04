package com.mergeerp.paymentservice.dto.response;

/**
 * Payment Verification Response DTO
 * Response after verifying payment
 */
public class PaymentVerificationResponse {
    
    private boolean verified;
    private String transactionId;
    private String status;
    private String message;
    private String receiptUrl;
    
    // Constructors
    public PaymentVerificationResponse() {}
    
    public PaymentVerificationResponse(boolean verified, String transactionId, 
                                      String status, String message) {
        this.verified = verified;
        this.transactionId = transactionId;
        this.status = status;
        this.message = message;
    }
    
    // Getters and Setters
    public boolean isVerified() { return verified; }
    public void setVerified(boolean verified) { this.verified = verified; }
    
    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    
    public String getReceiptUrl() { return receiptUrl; }
    public void setReceiptUrl(String receiptUrl) { this.receiptUrl = receiptUrl; }
}
