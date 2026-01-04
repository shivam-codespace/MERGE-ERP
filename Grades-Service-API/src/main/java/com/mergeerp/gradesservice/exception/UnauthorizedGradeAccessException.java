package com.mergeerp.gradesservice.exception;

public class UnauthorizedGradeAccessException extends RuntimeException {
    public UnauthorizedGradeAccessException(String message) {
        super(message);
    }
}
