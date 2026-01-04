package com.mergeerp.gradesservice.exception;

public class DuplicateGradeEntryException extends RuntimeException {
    public DuplicateGradeEntryException(String message) {
        super(message);
    }
}
