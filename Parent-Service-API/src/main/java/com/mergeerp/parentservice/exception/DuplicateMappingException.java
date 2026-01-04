package com.mergeerp.parentservice.exception;

/**
 * Exception thrown when attempting to create a duplicate parent-student mapping
 * 
 * @author MergeERP Team
 * @version 1.0
 */
public class DuplicateMappingException extends RuntimeException {
    
    public DuplicateMappingException(String message) {
        super(message);
    }
    
    public DuplicateMappingException(String message, Throwable cause) {
        super(message, cause);
    }
}
