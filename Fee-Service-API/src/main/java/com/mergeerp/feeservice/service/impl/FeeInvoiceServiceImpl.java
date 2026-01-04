package com.mergeerp.feeservice.service.impl;

import com.mergeerp.feeservice.dto.FeeInvoiceGenerateRequest;
import com.mergeerp.feeservice.dto.FeeInvoiceResponse;
import com.mergeerp.feeservice.entity.FeeInvoice;
import com.mergeerp.feeservice.entity.FeeStructure;
import com.mergeerp.feeservice.enums.FeeStructureStatus;
import com.mergeerp.feeservice.enums.PaymentStatus;
import com.mergeerp.feeservice.exception.DuplicateInvoiceException;
import com.mergeerp.feeservice.exception.FeeInvoiceNotFoundException;
import com.mergeerp.feeservice.exception.FeeStructureNotFoundException;
import com.mergeerp.feeservice.mapper.FeeInvoiceMapper;
import com.mergeerp.feeservice.repository.FeeInvoiceRepository;
import com.mergeerp.feeservice.repository.FeeStructureRepository;
import com.mergeerp.feeservice.service.FeeInvoiceService;
import com.mergeerp.feeservice.util.FeeCalculator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class FeeInvoiceServiceImpl implements FeeInvoiceService {
    
    private final FeeInvoiceRepository feeInvoiceRepository;
    private final FeeStructureRepository feeStructureRepository;
    private final FeeInvoiceMapper feeInvoiceMapper;
    private final FeeCalculator feeCalculator;
    
    @Override
    public FeeInvoiceResponse generateInvoice(FeeInvoiceGenerateRequest request, UUID schoolId) {
        log.info("Generating invoice for student: {}, month: {}, year: {}", 
                request.getStudentId(), request.getMonth(), request.getYear());
        
        // Check for duplicate invoice
        feeInvoiceRepository.findByStudentIdAndMonthAndYearAndBillingPeriod(
                request.getStudentId(), request.getMonth(), request.getYear(), request.getBillingPeriod())
                .ifPresent(existing -> {
                    throw new DuplicateInvoiceException(
                            "Invoice already exists for this student, month, year, and billing period");
                });
        
        // Get fee structure
        FeeStructure feeStructure = feeStructureRepository
                .findBySchoolIdAndClassIdAndAcademicYearAndStatus(
                        schoolId, request.getClassId(), request.getAcademicYear(), FeeStructureStatus.ACTIVE)
                .orElseThrow(() -> new FeeStructureNotFoundException(
                        "Fee structure not found for the given school, class, and academic year"));
        
        // Generate invoice number
        long invoiceCount = feeInvoiceRepository.countBySchoolId(schoolId) + 1;
        String invoiceNumber = feeCalculator.generateInvoiceNumber(
                schoolId, request.getYear(), request.getMonth(), invoiceCount);
        
        // Create invoice
        FeeInvoice invoice = FeeInvoice.builder()
                .invoiceNumber(invoiceNumber)
                .studentId(request.getStudentId())
                .schoolId(schoolId)
                .classId(request.getClassId())
                .feeStructureId(feeStructure.getId())
                .billingPeriod(request.getBillingPeriod())
                .month(request.getMonth())
                .year(request.getYear())
                .amountDue(feeStructure.getTotalFee())
                .amountPaid(0.0)
                .pendingAmount(feeStructure.getTotalFee())
                .dueDate(request.getDueDate() != null ? request.getDueDate() : LocalDate.now().plusDays(30))
                .paymentStatus(PaymentStatus.UNPAID)
                .comments(request.getComments())
                .build();
        
        FeeInvoice saved = feeInvoiceRepository.save(invoice);
        log.info("Invoice generated successfully: {}", saved.getInvoiceNumber());
        
        return feeInvoiceMapper.toResponse(saved);
    }
    
    @Override
    @Transactional(readOnly = true)
    public FeeInvoiceResponse getInvoiceById(UUID id) {
        log.info("Fetching invoice: {}", id);
        
        FeeInvoice invoice = feeInvoiceRepository.findById(id)
                .orElseThrow(() -> new FeeInvoiceNotFoundException("Invoice not found with ID: " + id));
        
        return feeInvoiceMapper.toResponse(invoice);
    }
    
    @Override
    @Transactional(readOnly = true)
    public FeeInvoiceResponse getInvoiceByNumber(String invoiceNumber) {
        log.info("Fetching invoice by number: {}", invoiceNumber);
        
        FeeInvoice invoice = feeInvoiceRepository.findByInvoiceNumber(invoiceNumber)
                .orElseThrow(() -> new FeeInvoiceNotFoundException(
                        "Invoice not found with number: " + invoiceNumber));
        
        return feeInvoiceMapper.toResponse(invoice);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<FeeInvoiceResponse> listInvoicesByStudent(UUID studentId, Pageable pageable) {
        log.info("Listing invoices for student: {}", studentId);
        
        Page<FeeInvoice> invoices = feeInvoiceRepository.findByStudentId(studentId, pageable);
        return invoices.map(feeInvoiceMapper::toResponse);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<FeeInvoiceResponse> listInvoicesBySchool(UUID schoolId, Pageable pageable) {
        log.info("Listing invoices for school: {}", schoolId);
        
        Page<FeeInvoice> invoices = feeInvoiceRepository.findBySchoolId(schoolId, pageable);
        return invoices.map(feeInvoiceMapper::toResponse);
    }
}
