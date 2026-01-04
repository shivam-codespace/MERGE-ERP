package com.mergeerp.feeservice.controller;

import com.mergeerp.feeservice.dto.ApiResponse;
import com.mergeerp.feeservice.dto.FeePaymentRequest;
import com.mergeerp.feeservice.dto.FeePaymentResponse;
import com.mergeerp.feeservice.service.FeePaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/fees/payment")
@RequiredArgsConstructor
@Tag(name = "Fee Payment Management", description = "APIs for managing fee payments")
@SecurityRequirement(name = "bearerAuth")
@CrossOrigin(origins = "*")
public class FeePaymentController {
    
    private final FeePaymentService feePaymentService;
    
    @PostMapping
    @PreAuthorize("hasAnyRole('ROLE_SUPER_ADMIN', 'ROLE_SCHOOL_ADMIN')")
    @Operation(summary = "Record payment", description = "Record a fee payment")
    public ResponseEntity<ApiResponse<FeePaymentResponse>> recordPayment(
            @Valid @RequestBody FeePaymentRequest request,
            Authentication authentication) {
        
        Map<String, Object> principal = (Map<String, Object>) authentication.getPrincipal();
        UUID schoolId = UUID.fromString(principal.get("schoolId").toString());
        
        FeePaymentResponse response = feePaymentService.recordPayment(request, schoolId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Payment recorded successfully", response));
    }
    
    @GetMapping("/invoice/{invoiceId}")
    @Operation(summary = "Get invoice payments", description = "Get all payments for an invoice")
    public ResponseEntity<ApiResponse<List<FeePaymentResponse>>> getInvoicePayments(
            @PathVariable UUID invoiceId) {
        List<FeePaymentResponse> response = feePaymentService.getPaymentsByInvoice(invoiceId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    @GetMapping("/student/{studentId}")
    @Operation(summary = "Get student payments", description = "Get all payments for a student")
    public ResponseEntity<ApiResponse<Page<FeePaymentResponse>>> getStudentPayments(
            @PathVariable UUID studentId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "paymentDate") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir) {
        
        Sort sort = sortDir.equalsIgnoreCase("ASC") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<FeePaymentResponse> response = feePaymentService.getPaymentsByStudent(studentId, pageable);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
