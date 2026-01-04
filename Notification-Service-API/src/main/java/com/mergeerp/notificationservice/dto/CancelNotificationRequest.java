package com.mergeerp.notificationservice.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * Request DTO for cancelling a pending/scheduled notification
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CancelNotificationRequest {
    
    /**
     * Notification ID to cancel (either this or idempotencyKey required)
     */
    private UUID notificationId;
    
    /**
     * Idempotency key to cancel (either this or notificationId required)
     */
    private String idempotencyKey;
    
    /**
     * Reason for cancellation
     */
    @NotBlank(message = "Cancellation reason is required")
    private String reason;
}
