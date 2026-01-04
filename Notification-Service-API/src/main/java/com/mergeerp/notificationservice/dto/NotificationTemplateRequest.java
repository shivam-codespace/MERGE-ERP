package com.mergeerp.notificationservice.dto;

import com.mergeerp.notificationservice.enums.NotificationType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * Request DTO for creating/updating notification templates
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationTemplateRequest {
    
    /**
     * School ID for school-specific templates (null for global templates)
     */
    private UUID schoolId;
    
    /**
     * Unique template code (required)
     * Must be uppercase with underscores, e.g., "ASSIGNMENT_CREATED"
     */
    @NotBlank(message = "Template code is required")
    @Pattern(regexp = "^[A-Z_]+$", message = "Template code must be uppercase with underscores")
    @Size(max = 100, message = "Template code must not exceed 100 characters")
    private String templateCode;
    
    /**
     * Human-readable title (required)
     */
    @NotBlank(message = "Title is required")
    @Size(max = 255, message = "Title must not exceed 255 characters")
    private String title;
    
    /**
     * Template description
     */
    @Size(max = 1000, message = "Description must not exceed 1000 characters")
    private String description;
    
    /**
     * Notification type (required)
     */
    @NotNull(message = "Type is required")
    private NotificationType type;
    
    /**
     * Subject template with placeholders (required)
     * Example: "New Assignment: {{assignmentTitle}}"
     */
    @NotBlank(message = "Subject template is required")
    @Size(max = 500, message = "Subject template must not exceed 500 characters")
    private String subjectTemplate;
    
    /**
     * Content template with placeholders (required)
     * Example: "Hello {{studentName}}, you have a new assignment..."
     */
    @NotBlank(message = "Content template is required")
    private String contentTemplate;
    
    /**
     * Variables schema as JSON string
     * Example: {"assignmentTitle": "string", "dueDate": "date"}
     */
    private String variablesSchema;
    
    /**
     * Locale/language code (default: "en")
     */
    @Builder.Default
    @Pattern(regexp = "^[a-z]{2}$", message = "Locale must be a 2-letter lowercase code")
    private String locale = "en";
    
    /**
     * Whether template is active (default: true)
     */
    @Builder.Default
    private Boolean isActive = true;
}
