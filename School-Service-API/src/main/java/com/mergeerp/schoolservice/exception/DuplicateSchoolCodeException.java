package com.mergeerp.schoolservice.exception;

public class DuplicateSchoolCodeException extends RuntimeException {
    public DuplicateSchoolCodeException(String message) {
        super(message);
    }
}
