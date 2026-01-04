package com.mergeerp.parentservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;
import java.util.UUID;

/**
 * Request DTO for sending notifications
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationRequest {
    
    private UUID recipientId;
    private String recipientEmail;
    private String notificationType; // EMAIL, SMS, IN_APP
    private String subject;
    private String message;
    private Map<String, Object> templateData;
}
