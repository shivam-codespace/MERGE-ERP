package com.mergeerp.paymentservice.service.impl;

import com.mergeerp.paymentservice.dto.request.FeePaymentOrderRequest;
import com.mergeerp.paymentservice.dto.request.PaymentVerificationRequest;
import com.mergeerp.paymentservice.dto.response.FeePaymentResponse;
import com.mergeerp.paymentservice.dto.response.PaymentOrderResponse;
import com.mergeerp.paymentservice.dto.response.PaymentVerificationResponse;
import com.mergeerp.paymentservice.entity.FeePayment;
import com.mergeerp.paymentservice.entity.PaymentTransaction;
import com.mergeerp.paymentservice.enums.*;
import com.mergeerp.paymentservice.exception.PaymentException;
import com.mergeerp.paymentservice.exception.ResourceNotFoundException;
import com.mergeerp.paymentservice.repository.FeePaymentRepository;
import com.mergeerp.paymentservice.repository.PaymentTransactionRepository;
import com.mergeerp.paymentservice.service.FeePaymentService;
import com.mergeerp.paymentservice.util.RazorpayUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Fee Payment Service Implementation
 * Implements student fee payment logic
 */
@Service
@Transactional
public class FeePaymentServiceImpl implements FeePaymentService {
    
    private static final Logger logger = LoggerFactory.getLogger(FeePaymentServiceImpl.class);
    
    @Autowired
    private FeePaymentRepository feePaymentRepository;
    
    @Autowired
    private PaymentTransactionRepository transactionRepository;
    
    @Autowired
    private RazorpayUtil razorpayUtil;
    
    @Value("${payment.gateway.default}")
    private String defaultGateway;
    
    @Override
    public PaymentOrderResponse createFeePaymentOrder(FeePaymentOrderRequest request) {
        logger.info("Creating fee payment order for student: {}", request.getStudentId());
        
        try {
            // Calculate final amount
            BigDecimal finalAmount = request.getTotalAmount()
                .subtract(request.getDiscount() != null ? request.getDiscount() : BigDecimal.ZERO)
                .add(request.getLateFee() != null ? request.getLateFee() : BigDecimal.ZERO);
            
            // Create payment order
            String orderId = razorpayUtil.createOrder(
                finalAmount,
                request.getCurrency(),
                "FEE_" + UUID.randomUUID().toString()
            );
            
            // Create fee payment record
            FeePayment feePayment = new FeePayment();
            feePayment.setInvoiceNumber("INV-" + System.currentTimeMillis());
            feePayment.setSchoolId(request.getSchoolId());
            feePayment.setStudentId(request.getStudentId());
            feePayment.setParentId(request.getParentId());
            feePayment.setFeeType(request.getFeeType());
            feePayment.setAcademicYear(request.getAcademicYear());
            feePayment.setTerm(request.getTerm());
            feePayment.setTotalAmount(request.getTotalAmount());
            feePayment.setDiscount(request.getDiscount());
            feePayment.setLateFee(request.getLateFee());
            feePayment.setPaidAmount(BigDecimal.ZERO);
            feePayment.setDueAmount(finalAmount);
            feePayment.setStatus(PaymentStatus.PENDING);
            feePayment.setCreatedAt(LocalDateTime.now());
            
            feePaymentRepository.save(feePayment);
            
            // Create transaction record
            PaymentTransaction transaction = new PaymentTransaction();
            transaction.setTransactionId(UUID.randomUUID().toString());
            transaction.setOrderId(orderId);
            transaction.setPaymentMethod(PaymentMethod.RAZORPAY);
            transaction.setPaymentStatus(PaymentStatus.PENDING);
            transaction.setAmount(finalAmount);
            transaction.setCurrency(request.getCurrency());
            transaction.setDashboardType(DashboardType.PARENT);
            transaction.setPurpose(PaymentPurpose.FEES);
            transaction.setSchoolId(request.getSchoolId());
            transaction.setStudentId(request.getStudentId());
            transaction.setParentId(request.getParentId());
            transaction.setCreatedAt(LocalDateTime.now());
            
            transactionRepository.save(transaction);
            
            return new PaymentOrderResponse(
                orderId,
                transaction.getTransactionId(),
                finalAmount,
                request.getCurrency(),
                "PENDING",
                defaultGateway
            );
        } catch (Exception e) {
            logger.error("Failed to create fee payment order", e);
            throw new PaymentException("Failed to create fee payment order: " + e.getMessage());
        }
    }
    
    @Override
    public PaymentVerificationResponse verifyFeePayment(PaymentVerificationRequest request) {
        logger.info("Verifying fee payment for order: {}", request.getOrderId());
        
        try {
            // Verify signature
            boolean verified = razorpayUtil.verifyPaymentSignature(
                request.getOrderId(),
                request.getPaymentId(),
                request.getSignature()
            );
            
            if (!verified) {
                throw new PaymentException("Payment signature verification failed");
            }
            
            // Find transaction
            PaymentTransaction transaction = transactionRepository.findByOrderId(request.getOrderId())
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found"));
            
            // Update transaction
            transaction.setPaymentStatus(PaymentStatus.SUCCESS);
            transaction.setSignature(request.getSignature());
            transaction.setUpdatedAt(LocalDateTime.now());
            transactionRepository.save(transaction);
            
            // Update fee payment
            List<FeePayment> feePayments = feePaymentRepository.findByStudentId(transaction.getStudentId());
            if (!feePayments.isEmpty()) {
                FeePayment feePayment = feePayments.get(0); // Get latest
                feePayment.setStatus(PaymentStatus.SUCCESS);
                feePayment.setPaidAmount(transaction.getAmount());
                feePayment.setDueAmount(BigDecimal.ZERO);
                feePayment.setPaidDate(LocalDateTime.now());
                feePayment.setTransactionId(transaction.getId());
                feePaymentRepository.save(feePayment);
            }
            
            return new PaymentVerificationResponse(
                true,
                transaction.getTransactionId(),
                "SUCCESS",
                "Fee payment successful"
            );
        } catch (Exception e) {
            logger.error("Fee payment verification failed", e);
            throw new PaymentException("Payment verification failed: " + e.getMessage());
        }
    }
    
    @Override
    public List<FeePayment> getStudentFeePayments(UUID studentId) {
        return feePaymentRepository.findByStudentId(studentId);
    }
    
    @Override
    public FeePayment getFeePaymentByInvoice(String invoiceNumber) {
        return feePaymentRepository.findByInvoiceNumber(invoiceNumber)
            .orElseThrow(() -> new ResourceNotFoundException("Fee payment not found"));
    }
    
    @Override
    public FeePayment getFeePaymentById(UUID id) {
        return feePaymentRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Fee payment not found"));
    }
}
