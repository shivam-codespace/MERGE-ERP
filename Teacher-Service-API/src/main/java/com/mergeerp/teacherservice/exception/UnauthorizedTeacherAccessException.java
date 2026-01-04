package com.mergeerp.teacherservice.exception;

public class UnauthorizedTeacherAccessException extends RuntimeException {
    public UnauthorizedTeacherAccessException(String message) {
        super(message);
    }
}
