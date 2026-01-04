package com.mergeerp.paymentservice.exception;

/**
 * Resource Not Found Exception
 * Thrown when requested resource is not found
 */
public class ResourceNotFoundException extends RuntimeException {
    
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
