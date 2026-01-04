package com.mergeerp.schoolservice.exception;

/**
 * Exception thrown when duplicate academic year is detected
 * 
 * @author MergeERP Team
 * @version 1.0
 */
public class DuplicateAcademicYearException extends RuntimeException {
    
    public DuplicateAcademicYearException(String message) {
        super(message);
    }
}
