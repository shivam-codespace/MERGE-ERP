package com.mergeerp.transportservice.exception;

import lombok.Getter;

import java.time.LocalDateTime;

/**
 * Error Response with Manual Builder
 * Standard error response structure for all exceptions
 */
@Getter
public class ErrorResponse {
    
    private final boolean success;
    private final String message;
    private final int status;
    private final LocalDateTime timestamp;
    private final String path;
    
    private ErrorResponse(Builder builder) {
        this.success = false;
        this.message = builder.message;
        this.status = builder.status;
        this.timestamp = builder.timestamp != null ? builder.timestamp : LocalDateTime.now();
        this.path = builder.path;
    }
    
    public static Builder builder() {
        return new Builder();
    }
    
    public static class Builder {
        private String message;
        private int status;
        private LocalDateTime timestamp;
        private String path;
        
        public Builder message(String message) {
            this.message = message;
            return this;
        }
        
        public Builder status(int status) {
            this.status = status;
            return this;
        }
        
        public Builder timestamp(LocalDateTime timestamp) {
            this.timestamp = timestamp;
            return this;
        }
        
        public Builder path(String path) {
            this.path = path;
            return this;
        }
        
        public ErrorResponse build() {
            return new ErrorResponse(this);
        }
    }
}
