package com.mergeerp.notificationservice.controller;

import com.mergeerp.notificationservice.dto.*;
import com.mergeerp.notificationservice.enums.NotificationStatus;
import com.mergeerp.notificationservice.enums.NotificationType;
import com.mergeerp.notificationservice.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Main notification controller
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
@Tag(name = "Notifications", description = "Notification management APIs")
@SecurityRequirement(name = "Bearer Authentication")
public class NotificationController {
    
    private final NotificationService notificationService;
    
    @PostMapping("/send")
    @Operation(summary = "Send a notification", description = "Send immediate or scheduled notification with idempotency support")
    public ResponseEntity<SuccessResponse<NotificationResponse>> sendNotification(
            @Valid @RequestBody SendNotificationRequest request,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
            HttpServletRequest httpRequest) {
        
        UUID userId = (UUID) httpRequest.getAttribute("userId");
        UUID schoolId = (UUID) httpRequest.getAttribute("schoolId");
        
        // Set idempotency key from header if not in body
        if (request.getIdempotencyKey() == null && idempotencyKey != null) {
            request.setIdempotencyKey(idempotencyKey);
        }
        
        NotificationResponse response = notificationService.send(request, userId, schoolId);
        
        SuccessResponse<NotificationResponse> successResponse = SuccessResponse.<NotificationResponse>builder()
                .status(HttpStatus.CREATED.value())
                .message("Notification sent successfully")
                .data(response)
                .correlationId(response.getCorrelationId())
                .build();
        
        return new ResponseEntity<>(successResponse, HttpStatus.CREATED);
    }
    
    @PostMapping("/schedule")
    @Operation(summary = "Schedule a notification", description = "Schedule notification for future delivery")
    public ResponseEntity<SuccessResponse<NotificationResponse>> scheduleNotification(
            @Valid @RequestBody ScheduleNotificationRequest request,
            HttpServletRequest httpRequest) {
        
        UUID userId = (UUID) httpRequest.getAttribute("userId");
        UUID schoolId = (UUID) httpRequest.getAttribute("schoolId");
        
        NotificationResponse response = notificationService.schedule(request, userId, schoolId);
        
        SuccessResponse<NotificationResponse> successResponse = SuccessResponse.<NotificationResponse>builder()
                .status(HttpStatus.CREATED.value())
                .message("Notification scheduled successfully")
                .data(response)
                .correlationId(response.getCorrelationId())
                .build();
        
        return new ResponseEntity<>(successResponse, HttpStatus.CREATED);
    }
    
    @PostMapping("/bulk-send")
    @Operation(summary = "Send bulk notifications", description = "Send notifications to multiple recipients")
    public ResponseEntity<SuccessResponse<BulkNotificationResponse>> bulkSend(
            @Valid @RequestBody BulkSendRequest request,
            HttpServletRequest httpRequest) {
        
        UUID userId = (UUID) httpRequest.getAttribute("userId");
        UUID schoolId = (UUID) httpRequest.getAttribute("schoolId");
        
        BulkNotificationResponse response = notificationService.bulkSend(request, userId, schoolId);
        
        SuccessResponse<BulkNotificationResponse> successResponse = SuccessResponse.<BulkNotificationResponse>builder()
                .status(HttpStatus.CREATED.value())
                .message("Bulk notifications sent successfully")
                .data(response)
                .build();
        
        return new ResponseEntity<>(successResponse, HttpStatus.CREATED);
    }
    
    @PostMapping("/cancel")
    @Operation(summary = "Cancel a notification", description = "Cancel pending or scheduled notification")
    public ResponseEntity<SuccessResponse<String>> cancelNotification(
            @Valid @RequestBody CancelNotificationRequest request,
            HttpServletRequest httpRequest) {
        
        UUID userId = (UUID) httpRequest.getAttribute("userId");
        UUID schoolId = (UUID) httpRequest.getAttribute("schoolId");
        
        notificationService.cancel(request, userId, schoolId);
        
        SuccessResponse<String> successResponse = SuccessResponse.<String>builder()
                .status(HttpStatus.OK.value())
                .message("Notification cancelled successfully")
                .data("Notification has been cancelled")
                .build();
        
        return ResponseEntity.ok(successResponse);
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get notification by ID", description = "Retrieve notification details with access control")
    public ResponseEntity<SuccessResponse<NotificationResponse>> getNotification(
            @Parameter(description = "Notification ID") @PathVariable UUID id,
            HttpServletRequest httpRequest) {
        
        UUID userId = (UUID) httpRequest.getAttribute("userId");
        String role = (String) httpRequest.getAttribute("role");
        UUID schoolId = (UUID) httpRequest.getAttribute("schoolId");
        
        NotificationResponse response = notificationService.getById(id, userId, role, schoolId);
        
        SuccessResponse<NotificationResponse> successResponse = SuccessResponse.<NotificationResponse>builder()
                .status(HttpStatus.OK.value())
                .message("Notification retrieved successfully")
                .data(response)
                .build();
        
        return ResponseEntity.ok(successResponse);
    }
    
    @GetMapping("/{id}/status")
    @Operation(summary = "Get notification status", description = "Get lightweight notification status")
    public ResponseEntity<SuccessResponse<NotificationStatusResponse>> getStatus(
            @Parameter(description = "Notification ID") @PathVariable UUID id,
            HttpServletRequest httpRequest) {
        
        UUID userId = (UUID) httpRequest.getAttribute("userId");
        String role = (String) httpRequest.getAttribute("role");
        UUID schoolId = (UUID) httpRequest.getAttribute("schoolId");
        
        NotificationStatusResponse response = notificationService.getStatus(id, userId, role, schoolId);
        
        SuccessResponse<NotificationStatusResponse> successResponse = SuccessResponse.<NotificationStatusResponse>builder()
                .status(HttpStatus.OK.value())
                .message("Status retrieved successfully")
                .data(response)
                .build();
        
        return ResponseEntity.ok(successResponse);
    }
    
    @GetMapping
    @Operation(summary = "List notifications", description = "List notifications with filters and role-based access control")
    public ResponseEntity<SuccessResponse<Page<NotificationResponse>>> listNotifications(
            @Parameter(description = "Recipient ID filter") @RequestParam(required = false) UUID recipientId,
            @Parameter(description = "Status filter") @RequestParam(required = false) NotificationStatus status,
            @Parameter(description = "Type filter") @RequestParam(required = false) NotificationType type,
            @Parameter(description = "Start date filter") @RequestParam(required = false) 
                @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @Parameter(description = "End date filter") @RequestParam(required = false) 
                @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @PageableDefault(size = 20) Pageable pageable,
            HttpServletRequest httpRequest) {
        
        UUID userId = (UUID) httpRequest.getAttribute("userId");
        String role = (String) httpRequest.getAttribute("role");
        UUID schoolId = (UUID) httpRequest.getAttribute("schoolId");
        
        Page<NotificationResponse> response = notificationService.list(
                recipientId, schoolId, status, type, startDate, endDate, userId, role, pageable);
        
        SuccessResponse<Page<NotificationResponse>> successResponse = SuccessResponse.<Page<NotificationResponse>>builder()
                .status(HttpStatus.OK.value())
                .message("Notifications retrieved successfully")
                .data(response)
                .build();
        
        return ResponseEntity.ok(successResponse);
    }
    
    @PostMapping("/retry-failed")
    @Operation(summary = "Retry failed notifications", description = "Retry all failed notifications (Admin only)")
    public ResponseEntity<SuccessResponse<String>> retryFailed() {
        int count = notificationService.retryFailed();
        
        SuccessResponse<String> successResponse = SuccessResponse.<String>builder()
                .status(HttpStatus.OK.value())
                .message("Failed notifications retry initiated")
                .data(count + " notifications will be retried")
                .build();
        
        return ResponseEntity.ok(successResponse);
    }
    
    @PostMapping("/retry-dlq")
    @Operation(summary = "Retry DLQ notifications", description = "Retry notifications in Dead Letter Queue (Admin only)")
    public ResponseEntity<SuccessResponse<String>> retryDLQ() {
        int count = notificationService.retryDLQ();
        
        SuccessResponse<String> successResponse = SuccessResponse.<String>builder()
                .status(HttpStatus.OK.value())
                .message("DLQ notifications retry initiated")
                .data(count + " notifications retried from DLQ")
                .build();
        
        return ResponseEntity.ok(successResponse);
    }
}
