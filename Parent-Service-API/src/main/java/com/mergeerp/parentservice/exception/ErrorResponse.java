package com.mergeerp.parentservice.exception;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ErrorResponse {
    
    private boolean success;
    private String message;
    private String error;
    private int status;
    private LocalDateTime timestamp;
    private Map<String, String> validationErrors;
    
    public ErrorResponse(boolean success, String message, String error, int status, LocalDateTime timestamp) {
        this.success = success;
        this.message = message;
        this.error = error;
        this.status = status;
        this.timestamp = timestamp;
    }
}
