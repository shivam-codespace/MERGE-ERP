package com.mergeerp.parentservice.client;

import com.mergeerp.parentservice.dto.NotificationRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * Feign client for Notification-Service integration
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@FeignClient(name = "notification-service", url = "${notification.service.url:http://localhost:9079}")
public interface NotificationServiceClient {
    
    /**
     * Send a notification via Notification-Service
     */
    @PostMapping("/api/notifications/send")
    void sendNotification(@RequestBody NotificationRequest request);
}
