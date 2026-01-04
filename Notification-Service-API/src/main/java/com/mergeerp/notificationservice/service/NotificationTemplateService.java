package com.mergeerp.notificationservice.service;

import com.mergeerp.notificationservice.dto.NotificationTemplateRequest;
import com.mergeerp.notificationservice.dto.NotificationTemplateResponse;
import com.mergeerp.notificationservice.enums.NotificationType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

/**
 * Service interface for notification template management
 * 
 * @author MergeERP Team
 * @version 1.0
 */
public interface NotificationTemplateService {
    
    /**
     * Create a new notification template
     * 
     * @param request Template creation request
     * @param createdBy User ID who is creating the template
     * @return Created template response
     */
    NotificationTemplateResponse createTemplate(NotificationTemplateRequest request, UUID createdBy);
    
    /**
     * Update an existing notification template
     * 
     * @param id Template ID
     * @param request Template update request
     * @param updatedBy User ID who is updating the template
     * @return Updated template response
     */
    NotificationTemplateResponse updateTemplate(UUID id, NotificationTemplateRequest request, UUID updatedBy);
    
    /**
     * Delete (soft delete) a notification template
     * 
     * @param id Template ID
     * @param userId User ID performing the deletion
     */
    void deleteTemplate(UUID id, UUID userId);
    
    /**
     * Get template by ID
     * 
     * @param id Template ID
     * @return Template response
     */
    NotificationTemplateResponse getTemplateById(UUID id);
    
    /**
     * Get template by template code
     * 
     * @param templateCode Template code
     * @param schoolId School ID (null for global templates)
     * @return Template response
     */
    NotificationTemplateResponse getTemplateByCode(String templateCode, UUID schoolId);
    
    /**
     * List templates with filters
     * 
     * @param schoolId School ID filter (null for global templates)
     * @param type Notification type filter
     * @param isActive Active status filter
     * @param pageable Pagination parameters
     * @return Page of template responses
     */
    Page<NotificationTemplateResponse> listTemplates(
            UUID schoolId, 
            NotificationType type, 
            Boolean isActive, 
            Pageable pageable);
}
