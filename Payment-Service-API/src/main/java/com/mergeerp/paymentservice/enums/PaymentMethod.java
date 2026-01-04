package com.mergeerp.paymentservice.enums;

/**
 * Payment Method Enum
 * Defines the payment gateway or method used
 */
public enum PaymentMethod {
    RAZORPAY,       // Razorpay payment gateway
    STRIPE,         // Stripe payment gateway
    BANK_TRANSFER,  // Direct bank transfer
    CASH,           // Cash payment
    CHEQUE,         // Cheque payment
    UPI,            // UPI payment
    WALLET,         // Digital wallet
    OTHER           // Other payment methods
}
