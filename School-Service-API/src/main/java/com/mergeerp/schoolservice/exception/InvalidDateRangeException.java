package com.mergeerp.schoolservice.exception;

/**
 * Exception thrown when date range is invalid
 * 
 * @author MergeERP Team
 * @version 1.0
 */
public class InvalidDateRangeException extends RuntimeException {
    
    public InvalidDateRangeException(String message) {
        super(message);
    }
}
