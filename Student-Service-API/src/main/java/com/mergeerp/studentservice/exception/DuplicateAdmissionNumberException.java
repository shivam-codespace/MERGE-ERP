package com.mergeerp.studentservice.exception;

/**
 * Exception thrown when duplicate admission number is detected
 * 
 * @author MergeERP Team
 * @version 1.0
 */
public class DuplicateAdmissionNumberException extends RuntimeException {
    
    public DuplicateAdmissionNumberException(String message) {
        super(message);
    }
    
    public DuplicateAdmissionNumberException(String message, Throwable cause) {
        super(message, cause);
    }
}
