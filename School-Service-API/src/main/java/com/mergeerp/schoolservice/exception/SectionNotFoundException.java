package com.mergeerp.schoolservice.exception;

/**
 * Exception thrown when section is not found
 * 
 * @author MergeERP Team
 * @version 1.0
 */
public class SectionNotFoundException extends RuntimeException {
    
    public SectionNotFoundException(String message) {
        super(message);
    }
}
