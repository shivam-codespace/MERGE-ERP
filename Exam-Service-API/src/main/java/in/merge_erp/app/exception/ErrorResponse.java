package in.merge_erp.app.exception;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErrorResponse {
    private boolean success;
    private String message;
    private String error;
    private Integer status;
    private Instant timestamp;
    private Map<String, String> validationErrors;
    
    public static ErrorResponse of(String message, String error, Integer status) {
        return ErrorResponse.builder()
                .success(false)
                .message(message)
                .error(error)
                .status(status)
                .timestamp(Instant.now())
                .build();
    }
    
    public static ErrorResponse withValidationErrors(String message, Map<String, String> errors, Integer status) {
        return ErrorResponse.builder()
                .success(false)
                .message(message)
                .error("Validation Failed")
                .status(status)
                .timestamp(Instant.now())
                .validationErrors(errors)
                .build();
    }
}
