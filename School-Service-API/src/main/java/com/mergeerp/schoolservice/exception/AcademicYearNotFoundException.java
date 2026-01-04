package com.mergeerp.schoolservice.exception;

/**
 * Exception thrown when academic year is not found
 * 
 * @author MergeERP Team
 * @version 1.0
 */
public class AcademicYearNotFoundException extends RuntimeException {
    
    public AcademicYearNotFoundException(String message) {
        super(message);
    }
}
