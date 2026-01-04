package com.mergeerp.paymentservice.dto.response;

import java.math.BigDecimal;

/**
 * Payment Order Response DTO
 * Response after creating payment order
 */
public class PaymentOrderResponse {
    
    private String orderId;
    private String transactionId;
    private BigDecimal amount;
    private String currency;
    private String status;
    private String paymentGateway;
    private String message;
    
    // Constructors
    public PaymentOrderResponse() {}
    
    public PaymentOrderResponse(String orderId, String transactionId, BigDecimal amount, 
                                String currency, String status, String paymentGateway) {
        this.orderId = orderId;
        this.transactionId = transactionId;
        this.amount = amount;
        this.currency = currency;
        this.status = status;
        this.paymentGateway = paymentGateway;
    }
    
    // Getters and Setters
    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }
    
    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }
    
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public String getPaymentGateway() { return paymentGateway; }
    public void setPaymentGateway(String paymentGateway) { this.paymentGateway = paymentGateway; }
    
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
