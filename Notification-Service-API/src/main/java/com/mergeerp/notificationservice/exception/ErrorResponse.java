package com.mergeerp.notificationservice.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Standardized error response with manual builder pattern
 * CRITICAL: Must use manual builder, not Lombok @Builder
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorResponse {
    
    private final LocalDateTime timestamp;
    private final int status;
    private final String error;
    private final String message;
    private final String path;
    private final String correlationId;
    private final Map<String, String> details;
    
    /**
     * Private constructor - use builder() method
     */
    private ErrorResponse(Builder builder) {
        this.timestamp = builder.timestamp;
        this.status = builder.status;
        this.error = builder.error;
        this.message = builder.message;
        this.path = builder.path;
        this.correlationId = builder.correlationId;
        this.details = builder.details;
    }
    
    /**
     * Create a new builder instance
     */
    public static Builder builder() {
        return new Builder();
    }
    
    /**
     * Manual builder class for ErrorResponse
     */
    public static class Builder {
        private LocalDateTime timestamp = LocalDateTime.now();
        private int status;
        private String error;
        private String message;
        private String path;
        private String correlationId;
        private Map<String, String> details = new HashMap<>();
        
        public Builder timestamp(LocalDateTime timestamp) {
            this.timestamp = timestamp;
            return this;
        }
        
        public Builder status(int status) {
            this.status = status;
            return this;
        }
        
        public Builder error(String error) {
            this.error = error;
            return this;
        }
        
        public Builder message(String message) {
            this.message = message;
            return this;
        }
        
        public Builder path(String path) {
            this.path = path;
            return this;
        }
        
        public Builder correlationId(String correlationId) {
            this.correlationId = correlationId;
            return this;
        }
        
        public Builder details(Map<String, String> details) {
            this.details = details;
            return this;
        }
        
        public Builder addDetail(String key, String value) {
            this.details.put(key, value);
            return this;
        }
        
        public ErrorResponse build() {
            return new ErrorResponse(this);
        }
    }
}
