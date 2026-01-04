package com.mergeerp.paymentservice.enums;

/**
 * Payment Purpose Enum
 * Defines the purpose/reason for the payment transaction
 */
public enum PaymentPurpose {
    PLAN_UPGRADE,       // School admin subscription plan upgrade
    SALARY,             // Employee salary payment
    FEES,               // Student fees payment
    REFUND,             // Refund transaction
    PENALTY,            // Late fee or penalty
    OTHER               // Other miscellaneous payments
}
