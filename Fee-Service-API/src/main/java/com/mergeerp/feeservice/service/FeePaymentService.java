package com.mergeerp.feeservice.service;

import com.mergeerp.feeservice.dto.FeePaymentRequest;
import com.mergeerp.feeservice.dto.FeePaymentResponse;
import com.mergeerp.feeservice.dto.SchoolFeeDashboardResponse;
import com.mergeerp.feeservice.dto.StudentFeeDashboardResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface FeePaymentService {
    
    FeePaymentResponse recordPayment(FeePaymentRequest request, UUID schoolId);
    
    List<FeePaymentResponse> getPaymentsByInvoice(UUID invoiceId);
    
    Page<FeePaymentResponse> getPaymentsByStudent(UUID studentId, Pageable pageable);
    
    StudentFeeDashboardResponse getStudentDashboard(UUID studentId);
    
    SchoolFeeDashboardResponse getSchoolDashboard(UUID schoolId);
}
