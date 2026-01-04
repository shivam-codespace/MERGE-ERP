package com.mergeerp.utilsservice.controller;

import com.mergeerp.utilsservice.dto.ApiResponse;
import com.mergeerp.utilsservice.dto.request.*;
import com.mergeerp.utilsservice.dto.response.DocumentResponse;
import com.mergeerp.utilsservice.service.DocumentGenerationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/utils")
@RequiredArgsConstructor
@Tag(name = "Document Generation", description = "Document generation APIs for various school documents")
public class DocumentController {
    
    private final DocumentGenerationService documentGenerationService;
    
    // Admit Card Endpoints
    @PostMapping("/exam/admit-card/generate")
    @Operation(summary = "Generate admit card", description = "Generate exam admit card with QR/Barcode")
    public ResponseEntity<ApiResponse<DocumentResponse>> generateAdmitCard(
            @Valid @RequestBody ExamCardRequest request,
            @RequestHeader("X-User-Id") UUID userId) {
        
        DocumentResponse response = documentGenerationService.generateAdmitCard(request, userId);
        return ResponseEntity.ok(ApiResponse.success("Admit card generated successfully", response));
    }
    
    @GetMapping("/exam/admit-card/download/{examId}/{studentId}")
    @Operation(summary = "Download admit card", description = "Download generated admit card")
    public ResponseEntity<byte[]> downloadAdmitCard(
            @PathVariable UUID examId,
            @PathVariable UUID studentId) {
        
        // Implementation would fetch the document and return it
        throw new UnsupportedOperationException("Use /documents/{documentId}/download endpoint");
    }
    
    // Fee Slip Endpoints
    @PostMapping("/fees/slip/generate")
    @Operation(summary = "Generate fee slip", description = "Generate fee slip with payment details")
    public ResponseEntity<ApiResponse<DocumentResponse>> generateFeeSlip(
            @Valid @RequestBody FeeSlipRequest request,
            @RequestHeader("X-User-Id") UUID userId) {
        
        DocumentResponse response = documentGenerationService.generateFeeSlip(request, userId);
        return ResponseEntity.ok(ApiResponse.success("Fee slip generated successfully", response));
    }
    
    @GetMapping("/fees/slip/download/{studentId}")
    @Operation(summary = "Download fee slip", description = "Download generated fee slip")
    public ResponseEntity<byte[]> downloadFeeSlip(@PathVariable UUID studentId) {
        throw new UnsupportedOperationException("Use /documents/{documentId}/download endpoint");
    }
    
    // ID Card Endpoints
    @PostMapping("/id-card/generate")
    @Operation(summary = "Generate ID card", description = "Generate student ID card with photo and QR code")
    public ResponseEntity<ApiResponse<DocumentResponse>> generateIdCard(
            @Valid @RequestBody IdCardRequest request,
            @RequestHeader("X-User-Id") UUID userId) {
        
        DocumentResponse response = documentGenerationService.generateIdCard(request, userId);
        return ResponseEntity.ok(ApiResponse.success("ID card generated successfully", response));
    }
    
    @GetMapping("/id-card/download/{studentId}")
    @Operation(summary = "Download ID card", description = "Download generated ID card")
    public ResponseEntity<byte[]> downloadIdCard(@PathVariable UUID studentId) {
        throw new UnsupportedOperationException("Use /documents/{documentId}/download endpoint");
    }
    
    // Report Card Endpoints
    @PostMapping("/result/generate")
    @Operation(summary = "Generate report card", description = "Generate student report card with marks and grades")
    public ResponseEntity<ApiResponse<DocumentResponse>> generateReportCard(
            @Valid @RequestBody ResultGenerationRequest request,
            @RequestHeader("X-User-Id") UUID userId) {
        
        DocumentResponse response = documentGenerationService.generateReportCard(request, userId);
        return ResponseEntity.ok(ApiResponse.success("Report card generated successfully", response));
    }
    
    @GetMapping("/result/download/{examId}/{studentId}")
    @Operation(summary = "Download report card", description = "Download generated report card")
    public ResponseEntity<byte[]> downloadReportCard(
            @PathVariable UUID examId,
            @PathVariable UUID studentId) {
        throw new UnsupportedOperationException("Use /documents/{documentId}/download endpoint");
    }
    
    // Attendance Export Endpoints
    @PostMapping("/attendance/export")
    @Operation(summary = "Export attendance", description = "Export attendance report in PDF or Excel")
    public ResponseEntity<ApiResponse<DocumentResponse>> exportAttendance(
            @Valid @RequestBody AttendanceExportRequest request,
            @RequestHeader("X-User-Id") UUID userId) {
        
        DocumentResponse response = documentGenerationService.exportAttendance(request, userId);
        return ResponseEntity.ok(ApiResponse.success("Attendance exported successfully", response));
    }
    
    @GetMapping("/attendance/export/download/{classId}/{month}")
    @Operation(summary = "Download attendance report", description = "Download attendance report")
    public ResponseEntity<byte[]> downloadAttendanceReport(
            @PathVariable UUID classId,
            @PathVariable String month) {
        throw new UnsupportedOperationException("Use /documents/{documentId}/download endpoint");
    }
    
    // Generic Document Download
    @GetMapping("/documents/{documentId}/download")
    @Operation(summary = "Download document", description = "Download any generated document by ID")
    public ResponseEntity<byte[]> downloadDocument(@PathVariable UUID documentId) {
        
        byte[] document = documentGenerationService.downloadDocument(documentId);
        
        return ResponseEntity.ok()
            .contentType(MediaType.APPLICATION_PDF)
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"document.pdf\"")
            .body(document);
    }
}
