package com.mergeerp.authservice.exception;

import java.time.Instant;
import java.util.Map;

public class ErrorResponse {

    private Boolean success;
    private String message;
    private String error;
    private Integer status;
    private Instant timestamp;
    private Map<String, String> validationErrors;

    // ============================
    //        CONSTRUCTORS
    // ============================
    public ErrorResponse() {
    }

    public ErrorResponse(Boolean success, String message, String error, Integer status,
                         Instant timestamp, Map<String, String> validationErrors) {
        this.success = success;
        this.message = message;
        this.error = error;
        this.status = status;
        this.timestamp = timestamp;
        this.validationErrors = validationErrors;
    }

    // ============================
    //        GETTERS & SETTERS
    // ============================
    public Boolean getSuccess() {
        return success;
    }

    public void setSuccess(Boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }

    public Map<String, String> getValidationErrors() {
        return validationErrors;
    }

    public void setValidationErrors(Map<String, String> validationErrors) {
        this.validationErrors = validationErrors;
    }

    // ============================
    //        MANUAL BUILDER
    // ============================
    public static class Builder {
        private Boolean success;
        private String message;
        private String error;
        private Integer status;
        private Instant timestamp;
        private Map<String, String> validationErrors;

        public Builder success(Boolean success) {
            this.success = success;
            return this;
        }

        public Builder message(String message) {
            this.message = message;
            return this;
        }

        public Builder error(String error) {
            this.error = error;
            return this;
        }

        public Builder status(Integer status) {
            this.status = status;
            return this;
        }

        public Builder timestamp(Instant timestamp) {
            this.timestamp = timestamp;
            return this;
        }

        public Builder validationErrors(Map<String, String> validationErrors) {
            this.validationErrors = validationErrors;
            return this;
        }

        public ErrorResponse build() {
            return new ErrorResponse(success, message, error, status, timestamp, validationErrors);
        }
    }

    public static Builder builder() {
        return new Builder();
    }
}
