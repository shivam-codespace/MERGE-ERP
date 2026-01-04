package com.mergeerp.paymentservice.controller;

import com.mergeerp.paymentservice.dto.request.PaymentVerificationRequest;
import com.mergeerp.paymentservice.dto.request.SubscriptionOrderRequest;
import com.mergeerp.paymentservice.dto.response.ApiResponse;
import com.mergeerp.paymentservice.dto.response.PaymentOrderResponse;
import com.mergeerp.paymentservice.dto.response.PaymentVerificationResponse;
import com.mergeerp.paymentservice.entity.Subscription;
import com.mergeerp.paymentservice.service.SubscriptionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * Subscription Controller
 * Handles school subscription payment endpoints
 */
@RestController
@RequestMapping("/api/v1/payment/subscription")
@Tag(name = "Subscription Payment", description = "School subscription payment APIs")
public class SubscriptionController {
    
    @Autowired
    private SubscriptionService subscriptionService;
    
    @PostMapping("/create-order")
    @Operation(summary = "Create subscription payment order")
    public ResponseEntity<ApiResponse<PaymentOrderResponse>> createOrder(
            @Valid @RequestBody SubscriptionOrderRequest request) {
        PaymentOrderResponse response = subscriptionService.createSubscriptionOrder(request);
        return ResponseEntity.ok(ApiResponse.success("Order created successfully", response));
    }
    
    @PostMapping("/verify")
    @Operation(summary = "Verify subscription payment")
    public ResponseEntity<ApiResponse<PaymentVerificationResponse>> verifyPayment(
            @Valid @RequestBody PaymentVerificationRequest request) {
        PaymentVerificationResponse response = subscriptionService.verifySubscriptionPayment(request);
        return ResponseEntity.ok(ApiResponse.success("Payment verified successfully", response));
    }
    
    @GetMapping("/history/{schoolId}")
    @Operation(summary = "Get subscription history")
    public ResponseEntity<ApiResponse<List<Subscription>>> getHistory(
            @PathVariable UUID schoolId) {
        List<Subscription> history = subscriptionService.getSubscriptionHistory(schoolId);
        return ResponseEntity.ok(ApiResponse.success("Subscription history retrieved", history));
    }
    
    @GetMapping("/active/{schoolId}")
    @Operation(summary = "Get active subscription")
    public ResponseEntity<ApiResponse<Subscription>> getActiveSubscription(
            @PathVariable UUID schoolId) {
        Subscription subscription = subscriptionService.getActiveSubscription(schoolId);
        return ResponseEntity.ok(ApiResponse.success("Active subscription retrieved", subscription));
    }
}
