package com.mergeerp.paymentservice.util;

import com.mergeerp.paymentservice.exception.PaymentException;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import com.stripe.param.PaymentIntentCreateParams;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.math.BigDecimal;

/**
 * Stripe Utility Class
 * Handles Stripe payment gateway integration
 */
@Component
public class StripeUtil {
    
    private static final Logger logger = LoggerFactory.getLogger(StripeUtil.class);
    
    @Value("${stripe.api.key}")
    private String apiKey;
    
    @Value("${stripe.webhook.secret}")
    private String webhookSecret;
    
    @PostConstruct
    public void init() {
        Stripe.apiKey = apiKey;
    }
    
    /**
     * Create Stripe payment intent
     */
    public String createPaymentIntent(BigDecimal amount, String currency) {
        try {
            PaymentIntentCreateParams params = PaymentIntentCreateParams.builder()
                .setAmount(amount.multiply(new BigDecimal("100")).longValue()) // Convert to cents
                .setCurrency(currency.toLowerCase())
                .build();
            
            PaymentIntent intent = PaymentIntent.create(params);
            logger.info("Stripe payment intent created: {}", intent.getId());
            
            return intent.getId();
        } catch (StripeException e) {
            logger.error("Failed to create Stripe payment intent", e);
            throw new PaymentException("Failed to create payment: " + e.getMessage(), e);
        }
    }
    
    /**
     * Retrieve payment intent
     */
    public PaymentIntent retrievePaymentIntent(String paymentIntentId) {
        try {
            return PaymentIntent.retrieve(paymentIntentId);
        } catch (StripeException e) {
            logger.error("Failed to retrieve payment intent", e);
            throw new PaymentException("Failed to retrieve payment: " + e.getMessage(), e);
        }
    }
}
