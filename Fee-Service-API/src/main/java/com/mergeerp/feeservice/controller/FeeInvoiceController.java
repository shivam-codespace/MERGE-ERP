package com.mergeerp.feeservice.controller;

import com.mergeerp.feeservice.dto.ApiResponse;
import com.mergeerp.feeservice.dto.FeeInvoiceGenerateRequest;
import com.mergeerp.feeservice.dto.FeeInvoiceResponse;
import com.mergeerp.feeservice.service.FeeInvoiceService;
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

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/fees/invoice")
@RequiredArgsConstructor
@Tag(name = "Fee Invoice Management", description = "APIs for managing fee invoices")
@SecurityRequirement(name = "bearerAuth")
@CrossOrigin(origins = "*")
public class FeeInvoiceController {
    
    private final FeeInvoiceService feeInvoiceService;
    
    @PostMapping("/generate")
    @PreAuthorize("hasAnyRole('ROLE_SUPER_ADMIN', 'ROLE_SCHOOL_ADMIN')")
    @Operation(summary = "Generate invoice", description = "Generate a new fee invoice for a student")
    public ResponseEntity<ApiResponse<FeeInvoiceResponse>> generateInvoice(
            @Valid @RequestBody FeeInvoiceGenerateRequest request,
            Authentication authentication) {
        
        Map<String, Object> principal = (Map<String, Object>) authentication.getPrincipal();
        UUID schoolId = UUID.fromString(principal.get("schoolId").toString());
        
        FeeInvoiceResponse response = feeInvoiceService.generateInvoice(request, schoolId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Invoice generated successfully", response));
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get invoice", description = "Get invoice by ID")
    public ResponseEntity<ApiResponse<FeeInvoiceResponse>> getInvoice(@PathVariable UUID id) {
        FeeInvoiceResponse response = feeInvoiceService.getInvoiceById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    @GetMapping("/number/{invoiceNumber}")
    @Operation(summary = "Get invoice by number", description = "Get invoice by invoice number")
    public ResponseEntity<ApiResponse<FeeInvoiceResponse>> getInvoiceByNumber(
            @PathVariable String invoiceNumber) {
        FeeInvoiceResponse response = feeInvoiceService.getInvoiceByNumber(invoiceNumber);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    @GetMapping("/student/{studentId}")
    @Operation(summary = "List student invoices", description = "List all invoices for a student")
    public ResponseEntity<ApiResponse<Page<FeeInvoiceResponse>>> listStudentInvoices(
            @PathVariable UUID studentId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir) {
        
        Sort sort = sortDir.equalsIgnoreCase("ASC") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<FeeInvoiceResponse> response = feeInvoiceService.listInvoicesByStudent(studentId, pageable);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    @GetMapping("/school")
    @PreAuthorize("hasAnyRole('ROLE_SUPER_ADMIN', 'ROLE_SCHOOL_ADMIN')")
    @Operation(summary = "List school invoices", description = "List all invoices for a school")
    public ResponseEntity<ApiResponse<Page<FeeInvoiceResponse>>> listSchoolInvoices(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir,
            Authentication authentication) {
        
        Map<String, Object> principal = (Map<String, Object>) authentication.getPrincipal();
        UUID schoolId = UUID.fromString(principal.get("schoolId").toString());
        
        Sort sort = sortDir.equalsIgnoreCase("ASC") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<FeeInvoiceResponse> response = feeInvoiceService.listInvoicesBySchool(schoolId, pageable);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
