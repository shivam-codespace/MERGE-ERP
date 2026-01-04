package com.mergeerp.paymentservice.service;

import com.mergeerp.paymentservice.dto.request.BulkSalaryPaymentRequest;
import com.mergeerp.paymentservice.dto.request.SalaryPaymentRequest;
import com.mergeerp.paymentservice.dto.response.SalaryPaymentResponse;
import com.mergeerp.paymentservice.entity.SalaryPayment;

import java.util.List;
import java.util.UUID;

/**
 * Salary Payment Service Interface
 * Handles employee salary payment operations
 */
public interface SalaryPaymentService {
    
    /**
     * Process single employee salary payment
     */
    SalaryPaymentResponse paySingleSalary(SalaryPaymentRequest request);
    
    /**
     * Process bulk salary payments
     */
    List<SalaryPaymentResponse> payBulkSalaries(BulkSalaryPaymentRequest request);
    
    /**
     * Get salary payment history for an employee
     */
    List<SalaryPayment> getSalaryHistory(UUID employeeId);
    
    /**
     * Get pending salary payments for a school
     */
    List<SalaryPayment> getPendingSalaries(UUID schoolId);
    
    /**
     * Get salary payment by ID
     */
    SalaryPayment getSalaryPaymentById(UUID id);
}
