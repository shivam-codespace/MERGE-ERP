package com.mergeerp.paymentservice.util;

import com.mergeerp.paymentservice.exception.PaymentException;
import com.mergeerp.paymentservice.exception.PaymentVerificationException;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.razorpay.Utils;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;

/**
 * Razorpay Utility Class
 * Handles Razorpay payment gateway integration
 */
@Component
public class RazorpayUtil {
    
    private static final Logger logger = LoggerFactory.getLogger(RazorpayUtil.class);
    
    @Value("${razorpay.key.id}")
    private String keyId;
    
    @Value("${razorpay.key.secret}")
    private String keySecret;
    
    @Value("${razorpay.webhook.secret}")
    private String webhookSecret;
    
    /**
     * Create Razorpay order
     */
    public String createOrder(BigDecimal amount, String currency, String receipt) {
        try {
            RazorpayClient client = new RazorpayClient(keyId, keySecret);
            
            JSONObject orderRequest = new JSONObject();
            orderRequest.put("amount", amount.multiply(new BigDecimal("100")).intValue()); // Convert to paise
            orderRequest.put("currency", currency);
            orderRequest.put("receipt", receipt);
            
            Order order = client.orders.create(orderRequest);
            logger.info("Razorpay order created: {}", order.get("id"));
            
            return order.get("id");
        } catch (RazorpayException e) {
            logger.error("Failed to create Razorpay order", e);
            throw new PaymentException("Failed to create payment order: " + e.getMessage(), e);
        }
    }
    
    /**
     * Verify Razorpay payment signature
     */
    public boolean verifyPaymentSignature(String orderId, String paymentId, String signature) {
        try {
            JSONObject attributes = new JSONObject();
            attributes.put("razorpay_order_id", orderId);
            attributes.put("razorpay_payment_id", paymentId);
            attributes.put("razorpay_signature", signature);
            
            return Utils.verifyPaymentSignature(attributes, keySecret);
        } catch (RazorpayException e) {
            logger.error("Payment signature verification failed", e);
            throw new PaymentVerificationException("Payment verification failed: " + e.getMessage(), e);
        }
    }
}
