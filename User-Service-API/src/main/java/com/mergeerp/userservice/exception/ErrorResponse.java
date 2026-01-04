package com.mergeerp.userservice.exception;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ErrorResponse {
    private Boolean success;
    private String message;
    private String error;
    private Integer status;
    private Instant timestamp;
    private Map<String, String> validationErrors;
}
