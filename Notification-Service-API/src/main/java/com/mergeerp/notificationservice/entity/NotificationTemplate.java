package com.mergeerp.notificationservice.entity;

import com.mergeerp.notificationservice.enums.NotificationType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Reusable notification templates with variable substitution support
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@Entity
@Table(name = "notification_templates", indexes = {
    @Index(name = "idx_template_school_id", columnList = "school_id"),
    @Index(name = "idx_template_type", columnList = "type"),
    @Index(name = "idx_template_is_active", columnList = "is_active"),
    @Index(name = "idx_template_code", columnList = "template_code")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationTemplate {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    /**
     * School ID for school-specific templates (null for global templates)
     */
    @Column(name = "school_id")
    private UUID schoolId;
    
    /**
     * Unique template code for programmatic reference
     * Example: "ASSIGNMENT_CREATED", "EXAM_REMINDER"
     */
    @Column(name = "template_code", nullable = false, unique = true, length = 100)
    private String templateCode;
    
    /**
     * Human-readable template title
     */
    @Column(nullable = false, length = 255)
    private String title;
    
    /**
     * Template description
     */
    @Column(columnDefinition = "TEXT")
    private String description;
    
    /**
     * Notification type this template is for
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private NotificationType type;
    
    /**
     * Subject template with variable placeholders
     * Example: "New Assignment: {{assignmentTitle}}"
     */
    @Column(nullable = false, length = 500)
    private String subjectTemplate;
    
    /**
     * Message body template with variable placeholders
     * Supports HTML for email, plain text for SMS
     * Example: "Hello {{studentName}}, you have a new assignment..."
     */
    @Column(name = "content_template", columnDefinition = "TEXT", nullable = false)
    private String contentTemplate;
    
    /**
     * Template variables as JSON schema
     * Example: {"assignmentTitle": "string", "dueDate": "date"}
     */
    @Column(name = "variables_schema", columnDefinition = "TEXT")
    private String variablesSchema;
    
    /**
     * Locale/language code (e.g., "en", "hi", "es")
     */
    @Column(length = 10)
    @Builder.Default
    private String locale = "en";
    
    /**
     * Template version for versioning support
     */
    @Column(nullable = false)
    @Builder.Default
    private Integer version = 1;
    
    /**
     * Whether this template is active and can be used
     */
    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;
    
    /**
     * Whether this is a system template (cannot be deleted)
     */
    @Column(name = "is_system", nullable = false)
    @Builder.Default
    private Boolean isSystem = false;
    
    /**
     * Timestamp when template was created
     */
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    /**
     * Timestamp when template was last updated
     */
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    /**
     * User ID who created this template
     */
    @Column(name = "created_by")
    private UUID createdBy;
    
    /**
     * User ID who last updated this template
     */
    @Column(name = "updated_by")
    private UUID updatedBy;
}
