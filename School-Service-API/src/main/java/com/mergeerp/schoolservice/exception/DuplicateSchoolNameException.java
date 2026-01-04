package com.mergeerp.schoolservice.exception;

public class DuplicateSchoolNameException extends RuntimeException {
    public DuplicateSchoolNameException(String message) {
        super(message);
    }
}
