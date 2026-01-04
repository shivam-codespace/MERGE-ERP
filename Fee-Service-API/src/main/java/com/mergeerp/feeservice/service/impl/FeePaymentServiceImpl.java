package com.mergeerp.feeservice.service.impl;

import com.mergeerp.feeservice.dto.FeePaymentRequest;
import com.mergeerp.feeservice.dto.FeePaymentResponse;
import com.mergeerp.feeservice.dto.SchoolFeeDashboardResponse;
import com.mergeerp.feeservice.dto.StudentFeeDashboardResponse;
import com.mergeerp.feeservice.entity.FeeInvoice;
import com.mergeerp.feeservice.entity.FeePayment;
import com.mergeerp.feeservice.enums.PaymentStatus;
import com.mergeerp.feeservice.exception.FeeInvoiceNotFoundException;
import com.mergeerp.feeservice.exception.InvalidPaymentException;
import com.mergeerp.feeservice.mapper.FeePaymentMapper;
import com.mergeerp.feeservice.repository.FeeInvoiceRepository;
import com.mergeerp.feeservice.repository.FeePaymentRepository;
import com.mergeerp.feeservice.service.FeePaymentService;
import com.mergeerp.feeservice.util.FeeCalculator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class FeePaymentServiceImpl implements FeePaymentService {
    
    private final FeePaymentRepository feePaymentRepository;
    private final FeeInvoiceRepository feeInvoiceRepository;
    private final FeePaymentMapper feePaymentMapper;
    private final FeeCalculator feeCalculator;
    
    @Override
    public FeePaymentResponse recordPayment(FeePaymentRequest request, UUID schoolId) {
        log.info("Recording payment for invoice: {}, amount: {}", 
                request.getInvoiceId(), request.getAmountPaid());
        
        // Get invoice
        FeeInvoice invoice = feeInvoiceRepository.findById(request.getInvoiceId())
                .orElseThrow(() -> new FeeInvoiceNotFoundException(
                        "Invoice not found with ID: " + request.getInvoiceId()));
        
        // Validate payment amount
        if (request.getAmountPaid() <= 0) {
            throw new InvalidPaymentException("Payment amount must be greater than zero");
        }
        
        if (request.getAmountPaid() > invoice.getPendingAmount()) {
            throw new InvalidPaymentException(
                    "Payment amount cannot exceed pending amount: " + invoice.getPendingAmount());
        }
        
        // Create payment record
        FeePayment payment = FeePayment.builder()
                .invoiceId(request.getInvoiceId())
                .studentId(invoice.getStudentId())
                .schoolId(schoolId)
                .amountPaid(request.getAmountPaid())
                .paymentMode(request.getPaymentMode())
                .transactionId(request.getTransactionId())
                .paymentDate(request.getPaymentDate() != null ? request.getPaymentDate() : LocalDate.now())
                .remarks(request.getRemarks())
                .build();
        
        FeePayment savedPayment = feePaymentRepository.save(payment);
        
        // Update invoice
        invoice.setAmountPaid(invoice.getAmountPaid() + request.getAmountPaid());
        invoice.setPendingAmount(invoice.getAmountDue() - invoice.getAmountPaid());
        
        // Update payment status
        PaymentStatus newStatus = feeCalculator.calculatePaymentStatus(
                invoice.getAmountDue(), 
                invoice.getAmountPaid(), 
                invoice.getDueDate()
        );
        invoice.setPaymentStatus(newStatus);
        
        feeInvoiceRepository.save(invoice);
        
        log.info("Payment recorded successfully. Invoice status: {}", newStatus);
        
        return feePaymentMapper.toResponse(savedPayment);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<FeePaymentResponse> getPaymentsByInvoice(UUID invoiceId) {
        log.info("Fetching payments for invoice: {}", invoiceId);
        
        List<FeePayment> payments = feePaymentRepository.findByInvoiceId(invoiceId);
        return payments.stream()
                .map(feePaymentMapper::toResponse)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<FeePaymentResponse> getPaymentsByStudent(UUID studentId, Pageable pageable) {
        log.info("Fetching payments for student: {}", studentId);
        
        Page<FeePayment> payments = feePaymentRepository.findByStudentId(studentId, pageable);
        return payments.map(feePaymentMapper::toResponse);
    }
    
    @Override
    @Transactional(readOnly = true)
    public StudentFeeDashboardResponse getStudentDashboard(UUID studentId) {
        log.info("Generating dashboard for student: {}", studentId);
        
        // Count pending invoices
        Long pendingInvoices = feeInvoiceRepository.countPendingInvoicesByStudent(studentId);
        
        // Get last 5 payments
        List<FeePayment> recentPayments = feePaymentRepository
                .findByStudentIdOrderByPaymentDateDesc(studentId)
                .stream()
                .limit(5)
                .collect(Collectors.toList());
        
        List<FeePaymentResponse> recentPaymentResponses = recentPayments.stream()
                .map(feePaymentMapper::toResponse)
                .collect(Collectors.toList());
        
        // Calculate total pending amount
        List<FeeInvoice> unpaidInvoices = feeInvoiceRepository.findByStudentId(studentId, Pageable.unpaged())
                .getContent()
                .stream()
                .filter(inv -> inv.getPaymentStatus() != PaymentStatus.PAID)
                .collect(Collectors.toList());
        
        Double totalPending = unpaidInvoices.stream()
                .mapToDouble(FeeInvoice::getPendingAmount)
                .sum();
        
        // Determine overall status
        String overallStatus = unpaidInvoices.stream()
                .anyMatch(inv -> inv.getPaymentStatus() == PaymentStatus.OVERDUE) 
                ? "OVERDUE" : (pendingInvoices > 0 ? "PENDING" : "PAID");
        
        return StudentFeeDashboardResponse.builder()
                .studentId(studentId)
                .pendingInvoicesCount(pendingInvoices)
                .totalPendingAmount(totalPending)
                .recentPayments(recentPaymentResponses)
                .overallStatus(overallStatus)
                .build();
    }
    
    @Override
    @Transactional(readOnly = true)
    public SchoolFeeDashboardResponse getSchoolDashboard(UUID schoolId) {
        log.info("Generating dashboard for school: {}", schoolId);
        
        // Count total invoices
        Long totalInvoices = feeInvoiceRepository.countBySchoolId(schoolId);
        
        // Count by status
        Long paidInvoices = feeInvoiceRepository.countBySchoolIdAndPaymentStatus(schoolId, PaymentStatus.PAID);
        Long unpaidInvoices = feeInvoiceRepository.countBySchoolIdAndPaymentStatus(schoolId, PaymentStatus.UNPAID);
        Long overdueInvoices = feeInvoiceRepository.countOverdueInvoices(schoolId);
        
        // Calculate revenue
        Double totalRevenue = feeInvoiceRepository.sumAmountPaidBySchoolId(schoolId);
        Double pendingRevenue = feeInvoiceRepository.sumPendingAmountBySchoolId(schoolId);
        
        return SchoolFeeDashboardResponse.builder()
                .schoolId(schoolId)
                .totalInvoices(totalInvoices)
                .paidInvoices(paidInvoices)
                .unpaidInvoices(unpaidInvoices)
                .overdueInvoices(overdueInvoices)
                .totalRevenueCollected(totalRevenue != null ? totalRevenue : 0.0)
                .pendingRevenue(pendingRevenue != null ? pendingRevenue : 0.0)
                .build();
    }
}
