package com.mergeerp.paymentservice.service.impl;

import com.mergeerp.paymentservice.dto.request.BulkSalaryPaymentRequest;
import com.mergeerp.paymentservice.dto.request.SalaryPaymentRequest;
import com.mergeerp.paymentservice.dto.response.SalaryPaymentResponse;
import com.mergeerp.paymentservice.entity.SalaryPayment;
import com.mergeerp.paymentservice.enums.SalaryStatus;
import com.mergeerp.paymentservice.exception.ResourceNotFoundException;
import com.mergeerp.paymentservice.repository.SalaryPaymentRepository;
import com.mergeerp.paymentservice.service.SalaryPaymentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Salary Payment Service Implementation
 * Implements employee salary payment logic
 */
@Service
@Transactional
public class SalaryPaymentServiceImpl implements SalaryPaymentService {
    
    private static final Logger logger = LoggerFactory.getLogger(SalaryPaymentServiceImpl.class);
    
    @Autowired
    private SalaryPaymentRepository salaryPaymentRepository;
    
    @Override
    public SalaryPaymentResponse paySingleSalary(SalaryPaymentRequest request) {
        logger.info("Processing salary payment for employee: {}", request.getEmployeeId());
        
        // Calculate net salary
        BigDecimal netSalary = request.getBasicSalary()
            .add(request.getAllowances() != null ? request.getAllowances() : BigDecimal.ZERO)
            .subtract(request.getDeductions() != null ? request.getDeductions() : BigDecimal.ZERO);
        
        // Create salary payment record
        SalaryPayment salaryPayment = new SalaryPayment();
        salaryPayment.setSchoolId(request.getSchoolId());
        salaryPayment.setEmployeeId(request.getEmployeeId());
        salaryPayment.setMonth(request.getMonth());
        salaryPayment.setYear(request.getYear());
        salaryPayment.setBasicSalary(request.getBasicSalary());
        salaryPayment.setAllowances(request.getAllowances());
        salaryPayment.setDeductions(request.getDeductions());
        salaryPayment.setNetSalary(netSalary);
        salaryPayment.setStatus(SalaryStatus.PAID);
        salaryPayment.setPaidDate(LocalDateTime.now());
        salaryPayment.setRemarks(request.getRemarks());
        salaryPayment.setCreatedAt(LocalDateTime.now());
        
        salaryPaymentRepository.save(salaryPayment);
        
        // Convert to response
        return convertToResponse(salaryPayment);
    }
    
    @Override
    public List<SalaryPaymentResponse> payBulkSalaries(BulkSalaryPaymentRequest request) {
        logger.info("Processing bulk salary payments for {} employees", request.getEmployeeIds().size());
        
        List<SalaryPaymentResponse> responses = new ArrayList<>();
        
        for (UUID employeeId : request.getEmployeeIds()) {
            try {
                // Check if salary already paid
                var existing = salaryPaymentRepository.findByEmployeeIdAndMonthAndYear(
                    employeeId, request.getMonth(), request.getYear()
                );
                
                if (existing.isPresent() && existing.get().getStatus() == SalaryStatus.PAID) {
                    logger.warn("Salary already paid for employee: {}", employeeId);
                    continue;
                }
                
                // Create salary payment (simplified - in real scenario, fetch employee details)
                SalaryPayment salaryPayment = new SalaryPayment();
                salaryPayment.setSchoolId(request.getSchoolId());
                salaryPayment.setEmployeeId(employeeId);
                salaryPayment.setMonth(request.getMonth());
                salaryPayment.setYear(request.getYear());
                salaryPayment.setBasicSalary(BigDecimal.ZERO); // Fetch from employee service
                salaryPayment.setNetSalary(BigDecimal.ZERO);
                salaryPayment.setStatus(SalaryStatus.PAID);
                salaryPayment.setPaidDate(LocalDateTime.now());
                salaryPayment.setCreatedAt(LocalDateTime.now());
                
                salaryPaymentRepository.save(salaryPayment);
                responses.add(convertToResponse(salaryPayment));
            } catch (Exception e) {
                logger.error("Failed to process salary for employee: {}", employeeId, e);
            }
        }
        
        return responses;
    }
    
    @Override
    public List<SalaryPayment> getSalaryHistory(UUID employeeId) {
        return salaryPaymentRepository.findByEmployeeId(employeeId);
    }
    
    @Override
    public List<SalaryPayment> getPendingSalaries(UUID schoolId) {
        return salaryPaymentRepository.findBySchoolIdAndStatus(schoolId, SalaryStatus.UNPAID);
    }
    
    @Override
    public SalaryPayment getSalaryPaymentById(UUID id) {
        return salaryPaymentRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Salary payment not found"));
    }
    
    private SalaryPaymentResponse convertToResponse(SalaryPayment payment) {
        SalaryPaymentResponse response = new SalaryPaymentResponse();
        response.setId(payment.getId());
        response.setEmployeeId(payment.getEmployeeId());
        response.setEmployeeName(payment.getEmployeeName());
        response.setMonth(payment.getMonth());
        response.setYear(payment.getYear());
        response.setNetSalary(payment.getNetSalary());
        response.setStatus(payment.getStatus());
        response.setPaidDate(payment.getPaidDate());
        response.setSalarySlipUrl(payment.getSalarySlipUrl());
        return response;
    }
}
