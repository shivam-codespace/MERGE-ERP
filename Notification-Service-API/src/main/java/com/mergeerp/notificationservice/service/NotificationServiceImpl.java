package com.mergeerp.notificationservice.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mergeerp.notificationservice.dto.*;
import com.mergeerp.notificationservice.entity.Notification;
import com.mergeerp.notificationservice.entity.NotificationTemplate;
import com.mergeerp.notificationservice.enums.NotificationPriority;
import com.mergeerp.notificationservice.enums.NotificationStatus;
import com.mergeerp.notificationservice.enums.NotificationType;
import com.mergeerp.notificationservice.exception.BusinessException;
import com.mergeerp.notificationservice.exception.ResourceNotFoundException;
import com.mergeerp.notificationservice.exception.UnauthorizedAccessException;
import com.mergeerp.notificationservice.repository.NotificationRepository;
import com.mergeerp.notificationservice.repository.NotificationTemplateRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Implementation of NotificationService with idempotency support
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationServiceImpl implements NotificationService {
    
    private final NotificationRepository notificationRepository;
    private final NotificationTemplateRepository templateRepository;
    private final TemplateRenderingService templateRenderingService;
    private final NotificationWorkerService workerService;
    private final ObjectMapper objectMapper;
    
    @Override
    @Transactional
    public NotificationResponse send(SendNotificationRequest request, UUID senderId, UUID schoolId) {
        log.info("Sending notification to recipient: {} by sender: {}", request.getRecipientId(), senderId);
        
        // Generate idempotency key if not provided
        String idempotencyKey = request.getIdempotencyKey();
        if (idempotencyKey == null) {
            idempotencyKey = generateIdempotencyKey(schoolId, request.getRecipientId(), 
                    request.getTemplateCode(), request.getType());
            request.setIdempotencyKey(idempotencyKey);
        }
        
        // Check for existing notification with same idempotency key
        Optional<Notification> existing = notificationRepository.findByIdempotencyKey(idempotencyKey);
        if (existing.isPresent()) {
            log.info("Notification already exists with idempotency key: {}", idempotencyKey);
            return mapToResponse(existing.get());
        }
        
        // Prepare subject and message
        String subject = request.getSubject();
        String message = request.getMessage();
        UUID templateId = null;
        
        // Render from template if template code provided
        if (request.getTemplateCode() != null) {
            NotificationTemplate template = templateRepository
                    .findBestMatchingTemplate(request.getTemplateCode(), schoolId)
                    .orElseThrow(() -> new BusinessException(
                            "Template not found: " + request.getTemplateCode()));
            
            templateId = template.getId();
            Map<String, String> rendered = templateRenderingService.renderTemplate(
                    template, request.getTemplateVariables());
            subject = rendered.get("subject");
            message = rendered.get("content");
        }
        
        // Validate subject and message
        if (subject == null || subject.isBlank()) {
            throw new BusinessException("Subject is required");
        }
        if (message == null || message.isBlank()) {
            throw new BusinessException("Message is required");
        }
        
        // Generate correlation ID if not provided
        String correlationId = request.getCorrelationId();
        if (correlationId == null) {
            correlationId = UUID.randomUUID().toString();
        }
        
        // Convert metadata to JSON
        String metadataJson = null;
        if (request.getMetadata() != null) {
            try {
                metadataJson = objectMapper.writeValueAsString(request.getMetadata());
            } catch (Exception e) {
                log.warn("Failed to serialize metadata: {}", e.getMessage());
            }
        }
        
        // Create notification
        Notification notification = Notification.builder()
                .schoolId(schoolId)
                .recipientId(request.getRecipientId())
                .templateId(templateId)
                .type(request.getType())
                .subject(subject)
                .message(message)
                .status(request.getScheduledAt() != null ? NotificationStatus.SCHEDULED : NotificationStatus.PENDING)
                .priority(request.getPriority() != null ? request.getPriority() : NotificationPriority.MEDIUM)
                .idempotencyKey(idempotencyKey)
                .scheduledAt(request.getScheduledAt())
                .metadata(metadataJson)
                .correlationId(correlationId)
                .recipientEmail(request.getRecipientEmail())
                .recipientPhone(request.getRecipientPhone())
                .recipientDeviceToken(request.getRecipientDeviceToken())
                .createdBy(senderId)
                .build();
        
        notification = notificationRepository.save(notification);
        log.info("Notification created with ID: {}", notification.getId());
        
        // Trigger async delivery if immediate (not scheduled)
        if (request.getScheduledAt() == null) {
            workerService.processNotification(notification.getId());
        }
        
        return mapToResponse(notification);
    }
    
    @Override
    @Transactional
    public NotificationResponse schedule(ScheduleNotificationRequest request, UUID senderId, UUID schoolId) {
        log.info("Scheduling notification for: {} by sender: {}", request.getScheduledAt(), senderId);
        
        // Convert to SendNotificationRequest
        SendNotificationRequest sendRequest = SendNotificationRequest.builder()
                .recipientId(request.getRecipientId())
                .templateCode(request.getTemplateCode())
                .type(request.getType())
                .subject(request.getSubject())
                .message(request.getMessage())
                .templateVariables(request.getTemplateVariables())
                .priority(request.getPriority())
                .scheduledAt(request.getScheduledAt())
                .idempotencyKey(request.getIdempotencyKey())
                .metadata(request.getMetadata())
                .correlationId(request.getCorrelationId())
                .build();
        
        return send(sendRequest, senderId, schoolId);
    }
    
    @Override
    @Transactional
    public BulkNotificationResponse bulkSend(BulkSendRequest request, UUID senderId, UUID schoolId) {
        log.info("Sending bulk notification to {} recipients by sender: {}", 
                request.getRecipientIds().size(), senderId);
        
        // This is a simplified implementation
        // In production, you would create individual notifications asynchronously
        // and track them in the BulkNotification entity
        
        throw new BusinessException("Bulk send not yet implemented - use individual sends");
    }
    
    @Override
    @Transactional
    public void cancel(CancelNotificationRequest request, UUID userId, UUID schoolId) {
        log.info("Cancelling notification by user: {}", userId);
        
        Notification notification = null;
        
        if (request.getNotificationId() != null) {
            notification = notificationRepository.findById(request.getNotificationId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Notification not found with ID: " + request.getNotificationId()));
        } else if (request.getIdempotencyKey() != null) {
            notification = notificationRepository.findByIdempotencyKey(request.getIdempotencyKey())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Notification not found with idempotency key: " + request.getIdempotencyKey()));
        } else {
            throw new BusinessException("Either notificationId or idempotencyKey is required");
        }
        
        // Check tenant scoping
        if (notification.getSchoolId() != null && !notification.getSchoolId().equals(schoolId)) {
            throw new UnauthorizedAccessException("Cannot cancel notification from different school");
        }
        
        // Check if notification can be cancelled
        if (notification.getStatus() == NotificationStatus.SENT) {
            throw new BusinessException("Cannot cancel already sent notification");
        }
        if (notification.getStatus() == NotificationStatus.CANCELLED) {
            throw new BusinessException("Notification is already cancelled");
        }
        
        // Cancel notification
        notification.setStatus(NotificationStatus.CANCELLED);
        notification.setErrorMessage("Cancelled by user: " + request.getReason());
        notificationRepository.save(notification);
        
        log.info("Notification cancelled: {}", notification.getId());
    }
    
    @Override
    @Transactional(readOnly = true)
    public NotificationStatusResponse getStatus(UUID id, UUID userId, String role, UUID schoolId) {
        log.debug("Getting notification status: {} by user: {}", id, userId);
        
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found with ID: " + id));
        
        // Access control
        validateAccess(notification, userId, role, schoolId);
        
        return NotificationStatusResponse.builder()
                .id(notification.getId())
                .status(notification.getStatus().name())
                .type(notification.getType().name())
                .retryCount(notification.getRetryCount())
                .sentAt(notification.getSentAt())
                .nextRetryAt(notification.getNextRetryAt())
                .errorMessage(notification.getErrorMessage())
                .provider(notification.getProvider())
                .providerMessageId(notification.getProviderMessageId())
                .createdAt(notification.getCreatedAt())
                .correlationId(notification.getCorrelationId())
                .build();
    }
    
    @Override
    @Transactional(readOnly = true)
    public NotificationResponse getById(UUID id, UUID userId, String role, UUID schoolId) {
        log.debug("Getting notification: {} by user: {}", id, userId);
        
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found with ID: " + id));
        
        // Access control
        validateAccess(notification, userId, role, schoolId);
        
        return mapToResponse(notification);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<NotificationResponse> list(
            UUID recipientId, UUID schoolId, NotificationStatus status, NotificationType type,
            LocalDateTime startDate, LocalDateTime endDate, UUID userId, String role, Pageable pageable) {
        
        log.debug("Listing notifications for user: {} with role: {}", userId, role);
        
        // Apply role-based filtering
        UUID effectiveRecipientId = recipientId;
        UUID effectiveSchoolId = schoolId;
        
        if ("STUDENT".equals(role) || "PARENT".equals(role)) {
            // Students and parents can only see their own notifications
            effectiveRecipientId = userId;
        } else if ("TEACHER".equals(role)) {
            // Teachers can see notifications they sent or received
            // For simplicity, we'll filter by school
            effectiveSchoolId = schoolId;
        } else if ("SCHOOL_ADMIN".equals(role)) {
            // School admins can see all notifications in their school
            effectiveSchoolId = schoolId;
        }
        // SUPER_ADMIN can see all
        
        Page<Notification> notifications = notificationRepository.searchNotifications(
                effectiveRecipientId, effectiveSchoolId, status, type, startDate, endDate, pageable);
        
        return notifications.map(this::mapToResponse);
    }
    
    @Override
    @Transactional
    public int retryFailed() {
        log.info("Retrying failed notifications");
        
        // This will be handled by the scheduled job in NotificationWorkerService
        return 0;
    }
    
    @Override
    @Transactional
    public int retryDLQ() {
        log.info("Retrying DLQ notifications");
        
        // Find DLQ notifications and reset them to PENDING
        Page<Notification> dlqNotifications = notificationRepository.findByStatus(
                NotificationStatus.DLQ, Pageable.ofSize(100));
        
        int count = 0;
        for (Notification notification : dlqNotifications) {
            notification.setStatus(NotificationStatus.PENDING);
            notification.setRetryCount(0);
            notification.setNextRetryAt(null);
            notification.setErrorMessage(null);
            notificationRepository.save(notification);
            
            // Trigger async processing
            workerService.processNotification(notification.getId());
            count++;
        }
        
        log.info("Retried {} DLQ notifications", count);
        return count;
    }
    
    private void validateAccess(Notification notification, UUID userId, String role, UUID schoolId) {
        if ("SUPER_ADMIN".equals(role)) {
            return; // Super admin can access all
        }
        
        if ("SCHOOL_ADMIN".equals(role)) {
            if (notification.getSchoolId() != null && !notification.getSchoolId().equals(schoolId)) {
                throw new UnauthorizedAccessException("Cannot access notification from different school");
            }
            return;
        }
        
        if ("TEACHER".equals(role)) {
            if (notification.getSchoolId() != null && !notification.getSchoolId().equals(schoolId)) {
                throw new UnauthorizedAccessException("Cannot access notification from different school");
            }
            if (!notification.getCreatedBy().equals(userId) && !notification.getRecipientId().equals(userId)) {
                throw new UnauthorizedAccessException("Cannot access notification you didn't send or receive");
            }
            return;
        }
        
        if ("STUDENT".equals(role) || "PARENT".equals(role)) {
            if (!notification.getRecipientId().equals(userId)) {
                throw new UnauthorizedAccessException("Cannot access notifications for other users");
            }
            return;
        }
        
        throw new UnauthorizedAccessException("Insufficient permissions");
    }
    
    private String generateIdempotencyKey(UUID schoolId, UUID recipientId, String templateCode, NotificationType type) {
        return String.format("%s:%s:%s:%s:%d",
                schoolId != null ? schoolId : "global",
                recipientId,
                templateCode != null ? templateCode : type.name(),
                type.name(),
                System.currentTimeMillis());
    }
    
    private NotificationResponse mapToResponse(Notification notification) {
        return NotificationResponse.builder()
                .id(notification.getId())
                .schoolId(notification.getSchoolId())
                .recipientId(notification.getRecipientId())
                .templateId(notification.getTemplateId())
                .type(notification.getType().name())
                .subject(notification.getSubject())
                .message(notification.getMessage())
                .status(notification.getStatus().name())
                .priority(notification.getPriority().name())
                .sentAt(notification.getSentAt())
                .retryCount(notification.getRetryCount())
                .nextRetryAt(notification.getNextRetryAt())
                .errorMessage(notification.getErrorMessage())
                .idempotencyKey(notification.getIdempotencyKey())
                .provider(notification.getProvider())
                .providerMessageId(notification.getProviderMessageId())
                .scheduledAt(notification.getScheduledAt())
                .createdAt(notification.getCreatedAt())
                .updatedAt(notification.getUpdatedAt())
                .createdBy(notification.getCreatedBy())
                .correlationId(notification.getCorrelationId())
                .build();
    }
}
