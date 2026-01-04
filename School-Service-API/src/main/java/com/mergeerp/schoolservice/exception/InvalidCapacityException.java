package com.mergeerp.schoolservice.exception;

/**
 * Exception thrown when capacity validation fails
 * 
 * @author MergeERP Team
 * @version 1.0
 */
public class InvalidCapacityException extends RuntimeException {
    
    public InvalidCapacityException(String message) {
        super(message);
    }
}
