package com.mergeerp.paymentservice.service;

import com.mergeerp.paymentservice.dto.request.PaymentVerificationRequest;
import com.mergeerp.paymentservice.dto.request.SubscriptionOrderRequest;
import com.mergeerp.paymentservice.dto.response.PaymentOrderResponse;
import com.mergeerp.paymentservice.dto.response.PaymentVerificationResponse;
import com.mergeerp.paymentservice.entity.Subscription;

import java.util.List;
import java.util.UUID;

/**
 * Subscription Service Interface
 * Handles school subscription payment operations
 */
public interface SubscriptionService {
    
    /**
     * Create subscription payment order
     */
    PaymentOrderResponse createSubscriptionOrder(SubscriptionOrderRequest request);
    
    /**
     * Verify subscription payment
     */
    PaymentVerificationResponse verifySubscriptionPayment(PaymentVerificationRequest request);
    
    /**
     * Get subscription history for a school
     */
    List<Subscription> getSubscriptionHistory(UUID schoolId);
    
    /**
     * Get active subscription for a school
     */
    Subscription getActiveSubscription(UUID schoolId);
}
