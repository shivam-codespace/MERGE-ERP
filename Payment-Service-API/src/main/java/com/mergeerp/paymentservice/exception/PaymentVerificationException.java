package com.mergeerp.paymentservice.exception;

/**
 * Payment Verification Exception
 * Thrown when payment verification fails
 */
public class PaymentVerificationException extends RuntimeException {
    
    public PaymentVerificationException(String message) {
        super(message);
    }
    
    public PaymentVerificationException(String message, Throwable cause) {
        super(message, cause);
    }
}
