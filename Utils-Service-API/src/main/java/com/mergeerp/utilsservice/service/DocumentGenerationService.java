package com.mergeerp.utilsservice.service;

import com.mergeerp.utilsservice.dto.request.*;
import com.mergeerp.utilsservice.dto.response.DocumentResponse;

import java.util.UUID;

public interface DocumentGenerationService {
    DocumentResponse generateAdmitCard(ExamCardRequest request, UUID userId);
    DocumentResponse generateFeeSlip(FeeSlipRequest request, UUID userId);
    DocumentResponse generateIdCard(IdCardRequest request, UUID userId);
    DocumentResponse generateReportCard(ResultGenerationRequest request, UUID userId);
    DocumentResponse exportAttendance(AttendanceExportRequest request, UUID userId);
    byte[] downloadDocument(UUID documentId);
}
