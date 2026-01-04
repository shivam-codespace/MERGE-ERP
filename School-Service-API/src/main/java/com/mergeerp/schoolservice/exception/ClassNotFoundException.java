package com.mergeerp.schoolservice.exception;

/**
 * Exception thrown when class is not found
 * 
 * @author MergeERP Team
 * @version 1.0
 */
public class ClassNotFoundException extends RuntimeException {
    
    public ClassNotFoundException(String message) {
        super(message);
    }
}
