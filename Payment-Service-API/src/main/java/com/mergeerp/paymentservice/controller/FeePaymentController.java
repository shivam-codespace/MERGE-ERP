package com.mergeerp.paymentservice.controller;

import com.mergeerp.paymentservice.dto.request.FeePaymentOrderRequest;
import com.mergeerp.paymentservice.dto.request.PaymentVerificationRequest;
import com.mergeerp.paymentservice.dto.response.ApiResponse;
import com.mergeerp.paymentservice.dto.response.PaymentOrderResponse;
import com.mergeerp.paymentservice.dto.response.PaymentVerificationResponse;
import com.mergeerp.paymentservice.entity.FeePayment;
import com.mergeerp.paymentservice.service.FeePaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * Fee Payment Controller
 * Handles student fee payment endpoints
 */
@RestController
@RequestMapping("/api/v1/payment/fees")
@Tag(name = "Fee Payment", description = "Student fee payment APIs")
public class FeePaymentController {
    
    @Autowired
    private FeePaymentService feePaymentService;
    
    @PostMapping("/create-order")
    @Operation(summary = "Create fee payment order")
    public ResponseEntity<ApiResponse<PaymentOrderResponse>> createOrder(
            @Valid @RequestBody FeePaymentOrderRequest request) {
        PaymentOrderResponse response = feePaymentService.createFeePaymentOrder(request);
        return ResponseEntity.ok(ApiResponse.success("Fee payment order created", response));
    }
    
    @PostMapping("/verify")
    @Operation(summary = "Verify fee payment")
    public ResponseEntity<ApiResponse<PaymentVerificationResponse>> verifyPayment(
            @Valid @RequestBody PaymentVerificationRequest request) {
        PaymentVerificationResponse response = feePaymentService.verifyFeePayment(request);
        return ResponseEntity.ok(ApiResponse.success("Fee payment verified", response));
    }
    
    @GetMapping("/student/{studentId}")
    @Operation(summary = "Get student fee payments")
    public ResponseEntity<ApiResponse<List<FeePayment>>> getStudentFeePayments(
            @PathVariable UUID studentId) {
        List<FeePayment> payments = feePaymentService.getStudentFeePayments(studentId);
        return ResponseEntity.ok(ApiResponse.success("Fee payments retrieved", payments));
    }
    
    @GetMapping("/invoice/{invoiceNumber}")
    @Operation(summary = "Get fee payment by invoice")
    public ResponseEntity<ApiResponse<FeePayment>> getFeePaymentByInvoice(
            @PathVariable String invoiceNumber) {
        FeePayment payment = feePaymentService.getFeePaymentByInvoice(invoiceNumber);
        return ResponseEntity.ok(ApiResponse.success("Fee payment retrieved", payment));
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get fee payment by ID")
    public ResponseEntity<ApiResponse<FeePayment>> getFeePaymentById(
            @PathVariable UUID id) {
        FeePayment payment = feePaymentService.getFeePaymentById(id);
        return ResponseEntity.ok(ApiResponse.success("Fee payment retrieved", payment));
    }
}
