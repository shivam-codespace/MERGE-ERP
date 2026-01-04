package com.mergeerp.paymentservice.enums;

/**
 * Salary Status Enum
 * Represents the payment status of employee salary
 */
public enum SalaryStatus {
    UNPAID,         // Salary not yet paid
    PAID,           // Salary paid successfully
    PARTIAL,        // Partial salary paid
    PROCESSING,     // Salary payment in progress
    FAILED,         // Salary payment failed
    ON_HOLD         // Salary payment on hold
}
