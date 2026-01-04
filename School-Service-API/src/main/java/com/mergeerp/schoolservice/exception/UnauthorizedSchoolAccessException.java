package com.mergeerp.schoolservice.exception;

public class UnauthorizedSchoolAccessException extends RuntimeException {
    public UnauthorizedSchoolAccessException(String message) {
        super(message);
    }
}
