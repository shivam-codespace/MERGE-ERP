package com.mergeerp.paymentservice.enums;

/**
 * Payment Status Enum
 * Represents the current status of a payment transaction
 */
public enum PaymentStatus {
    PENDING,        // Payment initiated but not completed
    SUCCESS,        // Payment completed successfully
    FAILED,         // Payment failed
    REFUNDED,       // Payment refunded
    CANCELLED,      // Payment cancelled by user
    PROCESSING,     // Payment is being processed
    EXPIRED         // Payment link/order expired
}
