package com.mergeerp.paymentservice.controller;

import com.mergeerp.paymentservice.dto.request.BulkSalaryPaymentRequest;
import com.mergeerp.paymentservice.dto.request.SalaryPaymentRequest;
import com.mergeerp.paymentservice.dto.response.ApiResponse;
import com.mergeerp.paymentservice.dto.response.SalaryPaymentResponse;
import com.mergeerp.paymentservice.entity.SalaryPayment;
import com.mergeerp.paymentservice.service.SalaryPaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * Salary Payment Controller
 * Handles employee salary payment endpoints
 */
@RestController
@RequestMapping("/api/v1/payment/salary")
@Tag(name = "Salary Payment", description = "Employee salary payment APIs")
public class SalaryPaymentController {
    
    @Autowired
    private SalaryPaymentService salaryPaymentService;
    
    @PostMapping("/pay-one")
    @Operation(summary = "Pay single employee salary")
    public ResponseEntity<ApiResponse<SalaryPaymentResponse>> paySingleSalary(
            @Valid @RequestBody SalaryPaymentRequest request) {
        SalaryPaymentResponse response = salaryPaymentService.paySingleSalary(request);
        return ResponseEntity.ok(ApiResponse.success("Salary paid successfully", response));
    }
    
    @PostMapping("/pay-bulk")
    @Operation(summary = "Pay bulk employee salaries")
    public ResponseEntity<ApiResponse<List<SalaryPaymentResponse>>> payBulkSalaries(
            @Valid @RequestBody BulkSalaryPaymentRequest request) {
        List<SalaryPaymentResponse> responses = salaryPaymentService.payBulkSalaries(request);
        return ResponseEntity.ok(ApiResponse.success("Bulk salaries processed", responses));
    }
    
    @GetMapping("/history/{employeeId}")
    @Operation(summary = "Get salary payment history")
    public ResponseEntity<ApiResponse<List<SalaryPayment>>> getSalaryHistory(
            @PathVariable UUID employeeId) {
        List<SalaryPayment> history = salaryPaymentService.getSalaryHistory(employeeId);
        return ResponseEntity.ok(ApiResponse.success("Salary history retrieved", history));
    }
    
    @GetMapping("/list-pending")
    @Operation(summary = "Get pending salary payments")
    public ResponseEntity<ApiResponse<List<SalaryPayment>>> getPendingSalaries(
            @RequestParam UUID schoolId) {
        List<SalaryPayment> pending = salaryPaymentService.getPendingSalaries(schoolId);
        return ResponseEntity.ok(ApiResponse.success("Pending salaries retrieved", pending));
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get salary payment by ID")
    public ResponseEntity<ApiResponse<SalaryPayment>> getSalaryPaymentById(
            @PathVariable UUID id) {
        SalaryPayment payment = salaryPaymentService.getSalaryPaymentById(id);
        return ResponseEntity.ok(ApiResponse.success("Salary payment retrieved", payment));
    }
}
