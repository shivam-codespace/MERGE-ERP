package com.mergeerp.notificationservice.service;

import com.mergeerp.notificationservice.dto.NotificationTemplateRequest;
import com.mergeerp.notificationservice.dto.NotificationTemplateResponse;
import com.mergeerp.notificationservice.entity.NotificationTemplate;
import com.mergeerp.notificationservice.enums.NotificationType;
import com.mergeerp.notificationservice.exception.BusinessException;
import com.mergeerp.notificationservice.exception.DuplicateResourceException;
import com.mergeerp.notificationservice.exception.TemplateNotFoundException;
import com.mergeerp.notificationservice.exception.UnauthorizedAccessException;
import com.mergeerp.notificationservice.repository.NotificationTemplateRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Implementation of NotificationTemplateService
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationTemplateServiceImpl implements NotificationTemplateService {
    
    private final NotificationTemplateRepository templateRepository;
    private final TemplateRenderingService templateRenderingService;
    
    @Override
    @Transactional
    public NotificationTemplateResponse createTemplate(NotificationTemplateRequest request, UUID createdBy) {
        log.info("Creating notification template: {} by user: {}", request.getTemplateCode(), createdBy);
        
        // Check for duplicate template code
        if (templateRepository.existsByTemplateCode(request.getTemplateCode())) {
            throw new DuplicateResourceException(
                "Template with code '" + request.getTemplateCode() + "' already exists");
        }
        
        // Validate template syntax
        if (!templateRenderingService.validateTemplate(request.getSubjectTemplate())) {
            throw new BusinessException("Invalid subject template syntax");
        }
        if (!templateRenderingService.validateTemplate(request.getContentTemplate())) {
            throw new BusinessException("Invalid content template syntax");
        }
        
        NotificationTemplate template = NotificationTemplate.builder()
                .schoolId(request.getSchoolId())
                .templateCode(request.getTemplateCode())
                .title(request.getTitle())
                .description(request.getDescription())
                .type(request.getType())
                .subjectTemplate(request.getSubjectTemplate())
                .contentTemplate(request.getContentTemplate())
                .variablesSchema(request.getVariablesSchema())
                .locale(request.getLocale())
                .isActive(request.getIsActive())
                .isSystem(false)
                .version(1)
                .createdBy(createdBy)
                .build();
        
        template = templateRepository.save(template);
        log.info("Template created successfully with ID: {}", template.getId());
        
        return mapToResponse(template);
    }
    
    @Override
    @Transactional
    public NotificationTemplateResponse updateTemplate(UUID id, NotificationTemplateRequest request, UUID updatedBy) {
        log.info("Updating notification template: {} by user: {}", id, updatedBy);
        
        NotificationTemplate template = templateRepository.findById(id)
                .orElseThrow(() -> new TemplateNotFoundException("Template not found with ID: " + id));
        
        // Prevent updating system templates
        if (template.getIsSystem()) {
            throw new BusinessException("Cannot update system templates");
        }
        
        // Check for duplicate template code (excluding current template)
        if (!template.getTemplateCode().equals(request.getTemplateCode())) {
            if (templateRepository.existsByTemplateCode(request.getTemplateCode())) {
                throw new DuplicateResourceException(
                    "Template with code '" + request.getTemplateCode() + "' already exists");
            }
        }
        
        // Validate template syntax
        if (!templateRenderingService.validateTemplate(request.getSubjectTemplate())) {
            throw new BusinessException("Invalid subject template syntax");
        }
        if (!templateRenderingService.validateTemplate(request.getContentTemplate())) {
            throw new BusinessException("Invalid content template syntax");
        }
        
        // Update fields
        template.setTemplateCode(request.getTemplateCode());
        template.setTitle(request.getTitle());
        template.setDescription(request.getDescription());
        template.setType(request.getType());
        template.setSubjectTemplate(request.getSubjectTemplate());
        template.setContentTemplate(request.getContentTemplate());
        template.setVariablesSchema(request.getVariablesSchema());
        template.setLocale(request.getLocale());
        template.setIsActive(request.getIsActive());
        template.setUpdatedBy(updatedBy);
        template.setVersion(template.getVersion() + 1);
        
        template = templateRepository.save(template);
        log.info("Template updated successfully: {}", id);
        
        return mapToResponse(template);
    }
    
    @Override
    @Transactional
    public void deleteTemplate(UUID id, UUID userId) {
        log.info("Deleting notification template: {} by user: {}", id, userId);
        
        NotificationTemplate template = templateRepository.findById(id)
                .orElseThrow(() -> new TemplateNotFoundException("Template not found with ID: " + id));
        
        // Prevent deleting system templates
        if (template.getIsSystem()) {
            throw new BusinessException("Cannot delete system templates");
        }
        
        // Soft delete by setting isActive to false
        template.setIsActive(false);
        template.setUpdatedBy(userId);
        templateRepository.save(template);
        
        log.info("Template soft deleted successfully: {}", id);
    }
    
    @Override
    @Transactional(readOnly = true)
    public NotificationTemplateResponse getTemplateById(UUID id) {
        log.debug("Fetching template by ID: {}", id);
        
        NotificationTemplate template = templateRepository.findById(id)
                .orElseThrow(() -> new TemplateNotFoundException("Template not found with ID: " + id));
        
        return mapToResponse(template);
    }
    
    @Override
    @Transactional(readOnly = true)
    public NotificationTemplateResponse getTemplateByCode(String templateCode, UUID schoolId) {
        log.debug("Fetching template by code: {} for school: {}", templateCode, schoolId);
        
        NotificationTemplate template = templateRepository
                .findBestMatchingTemplate(templateCode, schoolId)
                .orElseThrow(() -> new TemplateNotFoundException(
                    "Template not found with code: " + templateCode));
        
        return mapToResponse(template);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<NotificationTemplateResponse> listTemplates(
            UUID schoolId, NotificationType type, Boolean isActive, Pageable pageable) {
        
        log.debug("Listing templates - schoolId: {}, type: {}, isActive: {}", schoolId, type, isActive);
        
        Page<NotificationTemplate> templates;
        
        if (schoolId != null && type != null) {
            templates = templateRepository.findBySchoolIdAndType(schoolId, type, pageable);
        } else if (schoolId != null) {
            templates = templateRepository.findBySchoolIdAndIsActive(schoolId, isActive != null ? isActive : true, pageable);
        } else if (type != null) {
            templates = templateRepository.findByType(type, pageable);
        } else {
            templates = templateRepository.findByIsActive(isActive != null ? isActive : true, pageable);
        }
        
        return templates.map(this::mapToResponse);
    }
    
    private NotificationTemplateResponse mapToResponse(NotificationTemplate template) {
        return NotificationTemplateResponse.builder()
                .id(template.getId())
                .schoolId(template.getSchoolId())
                .templateCode(template.getTemplateCode())
                .title(template.getTitle())
                .description(template.getDescription())
                .type(template.getType().name())
                .subjectTemplate(template.getSubjectTemplate())
                .contentTemplate(template.getContentTemplate())
                .variablesSchema(template.getVariablesSchema())
                .locale(template.getLocale())
                .version(template.getVersion())
                .isActive(template.getIsActive())
                .isSystem(template.getIsSystem())
                .createdAt(template.getCreatedAt())
                .updatedAt(template.getUpdatedAt())
                .createdBy(template.getCreatedBy())
                .updatedBy(template.getUpdatedBy())
                .build();
    }
}
