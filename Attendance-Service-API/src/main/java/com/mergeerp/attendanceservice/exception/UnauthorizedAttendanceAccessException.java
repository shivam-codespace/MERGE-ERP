package com.mergeerp.attendanceservice.exception;

public class UnauthorizedAttendanceAccessException extends RuntimeException {
    public UnauthorizedAttendanceAccessException(String message) {
        super(message);
    }
}
