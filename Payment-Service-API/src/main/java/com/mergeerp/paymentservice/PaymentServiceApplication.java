package com.mergeerp.paymentservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * Payment Service Application
 * Main entry point for the Payment Service microservice
 * 
 * Handles:
 * - School subscription payments
 * - Employee salary payments
 * - Student fee payments
 * - Payment gateway integration (Razorpay & Stripe)
 */
@SpringBootApplication
@EnableDiscoveryClient
public class PaymentServiceApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(PaymentServiceApplication.class, args);
    }
}
