package com.mergeerp.paymentservice.enums;

/**
 * Dashboard Type Enum
 * Identifies which dashboard/user type initiated the payment
 */
public enum DashboardType {
    ADMIN,          // School Admin Dashboard
    EMPLOYEE,       // Teacher/Employee Dashboard
    PARENT,         // Parent Dashboard
    STUDENT,        // Student Dashboard
    SYSTEM          // System-initiated payment
}
