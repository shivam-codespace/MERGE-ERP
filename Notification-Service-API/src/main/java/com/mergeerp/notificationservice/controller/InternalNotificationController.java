package com.mergeerp.notificationservice.controller;

import com.mergeerp.notificationservice.dto.NotificationResponse;
import com.mergeerp.notificationservice.dto.SendNotificationRequest;
import com.mergeerp.notificationservice.dto.SuccessResponse;
import com.mergeerp.notificationservice.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * Internal notification controller for Feign clients
 * No authentication required - for internal service-to-service communication
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@RestController
@RequestMapping("/internal/notifications")
@RequiredArgsConstructor
@Tag(name = "Internal Notifications", description = "Internal APIs for service-to-service communication")
public class InternalNotificationController {
    
    private final NotificationService notificationService;
    
    @PostMapping("/send")
    @Operation(summary = "Send notification (Internal)", 
               description = "Send notification from internal services without authentication")
    public ResponseEntity<SuccessResponse<NotificationResponse>> sendNotification(
            @Valid @RequestBody SendNotificationRequest request,
            @RequestHeader(value = "X-Service-Name", required = false) String serviceName,
            @RequestHeader(value = "X-School-Id", required = false) UUID schoolId,
            @RequestHeader(value = "X-User-Id", required = false) UUID userId) {
        
        // Use system user if not provided
        UUID senderId = userId != null ? userId : UUID.fromString("00000000-0000-0000-0000-000000000000");
        UUID effectiveSchoolId = schoolId != null ? schoolId : request.getRecipientId(); // Fallback
        
        NotificationResponse response = notificationService.send(request, senderId, effectiveSchoolId);
        
        SuccessResponse<NotificationResponse> successResponse = SuccessResponse.<NotificationResponse>builder()
                .status(HttpStatus.CREATED.value())
                .message("Notification sent successfully from " + (serviceName != null ? serviceName : "internal service"))
                .data(response)
                .correlationId(response.getCorrelationId())
                .build();
        
        return new ResponseEntity<>(successResponse, HttpStatus.CREATED);
    }
}
