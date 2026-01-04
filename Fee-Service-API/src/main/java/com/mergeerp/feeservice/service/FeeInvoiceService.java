package com.mergeerp.feeservice.service;

import com.mergeerp.feeservice.dto.FeeInvoiceGenerateRequest;
import com.mergeerp.feeservice.dto.FeeInvoiceResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface FeeInvoiceService {
    
    FeeInvoiceResponse generateInvoice(FeeInvoiceGenerateRequest request, UUID schoolId);
    
    FeeInvoiceResponse getInvoiceById(UUID id);
    
    FeeInvoiceResponse getInvoiceByNumber(String invoiceNumber);
    
    Page<FeeInvoiceResponse> listInvoicesByStudent(UUID studentId, Pageable pageable);
    
    Page<FeeInvoiceResponse> listInvoicesBySchool(UUID schoolId, Pageable pageable);
}
