package com.mergeerp.paymentservice.service.impl;

import com.mergeerp.paymentservice.dto.request.PaymentVerificationRequest;
import com.mergeerp.paymentservice.dto.request.SubscriptionOrderRequest;
import com.mergeerp.paymentservice.dto.response.PaymentOrderResponse;
import com.mergeerp.paymentservice.dto.response.PaymentVerificationResponse;
import com.mergeerp.paymentservice.entity.PaymentTransaction;
import com.mergeerp.paymentservice.entity.Subscription;
import com.mergeerp.paymentservice.enums.*;
import com.mergeerp.paymentservice.exception.PaymentException;
import com.mergeerp.paymentservice.exception.ResourceNotFoundException;
import com.mergeerp.paymentservice.repository.PaymentTransactionRepository;
import com.mergeerp.paymentservice.repository.SubscriptionRepository;
import com.mergeerp.paymentservice.service.SubscriptionService;
import com.mergeerp.paymentservice.util.RazorpayUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Subscription Service Implementation
 * Implements school subscription payment logic
 */
@Service
@Transactional
public class SubscriptionServiceImpl implements SubscriptionService {
    
    private static final Logger logger = LoggerFactory.getLogger(SubscriptionServiceImpl.class);
    
    @Autowired
    private SubscriptionRepository subscriptionRepository;
    
    @Autowired
    private PaymentTransactionRepository transactionRepository;
    
    @Autowired
    private RazorpayUtil razorpayUtil;
    
    @Value("${payment.gateway.default}")
    private String defaultGateway;
    
    @Override
    public PaymentOrderResponse createSubscriptionOrder(SubscriptionOrderRequest request) {
        logger.info("Creating subscription order for school: {}", request.getSchoolId());
        
        try {
            // Create payment order with gateway
            String orderId = razorpayUtil.createOrder(
                request.getPlanAmount(),
                request.getCurrency(),
                "SUB_" + UUID.randomUUID().toString()
            );
            
            // Create payment transaction record
            PaymentTransaction transaction = new PaymentTransaction();
            transaction.setTransactionId(UUID.randomUUID().toString());
            transaction.setOrderId(orderId);
            transaction.setPaymentMethod(PaymentMethod.RAZORPAY);
            transaction.setPaymentStatus(PaymentStatus.PENDING);
            transaction.setAmount(request.getPlanAmount());
            transaction.setCurrency(request.getCurrency());
            transaction.setDashboardType(DashboardType.ADMIN);
            transaction.setPurpose(PaymentPurpose.PLAN_UPGRADE);
            transaction.setSchoolId(request.getSchoolId());
            transaction.setCreatedAt(LocalDateTime.now());
            
            transactionRepository.save(transaction);
            
            return new PaymentOrderResponse(
                orderId,
                transaction.getTransactionId(),
                request.getPlanAmount(),
                request.getCurrency(),
                "PENDING",
                defaultGateway
            );
        } catch (Exception e) {
            logger.error("Failed to create subscription order", e);
            throw new PaymentException("Failed to create subscription order: " + e.getMessage());
        }
    }
    
    @Override
    public PaymentVerificationResponse verifySubscriptionPayment(PaymentVerificationRequest request) {
        logger.info("Verifying subscription payment for order: {}", request.getOrderId());
        
        try {
            // Verify payment signature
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
            
            // Update transaction status
            transaction.setPaymentStatus(PaymentStatus.SUCCESS);
            transaction.setSignature(request.getSignature());
            transaction.setUpdatedAt(LocalDateTime.now());
            transactionRepository.save(transaction);
            
            // Create/Update subscription
            Subscription subscription = new Subscription();
            subscription.setSchoolId(transaction.getSchoolId());
            subscription.setPlanType(SubscriptionPlanType.PREMIUM); // Get from request metadata
            subscription.setPlanName("Premium Plan");
            subscription.setPlanAmount(transaction.getAmount());
            subscription.setStartDate(LocalDate.now());
            subscription.setExpiryDate(LocalDate.now().plusMonths(12));
            subscription.setStatus("ACTIVE");
            subscription.setTransactionId(transaction.getId());
            subscription.setCreatedAt(LocalDateTime.now());
            
            subscriptionRepository.save(subscription);
            
            return new PaymentVerificationResponse(
                true,
                transaction.getTransactionId(),
                "SUCCESS",
                "Subscription activated successfully"
            );
        } catch (Exception e) {
            logger.error("Payment verification failed", e);
            throw new PaymentException("Payment verification failed: " + e.getMessage());
        }
    }
    
    @Override
    public List<Subscription> getSubscriptionHistory(UUID schoolId) {
        return subscriptionRepository.findBySchoolId(schoolId);
    }
    
    @Override
    public Subscription getActiveSubscription(UUID schoolId) {
        return subscriptionRepository.findBySchoolIdAndStatus(schoolId, "ACTIVE")
            .orElseThrow(() -> new ResourceNotFoundException("No active subscription found"));
    }
}
