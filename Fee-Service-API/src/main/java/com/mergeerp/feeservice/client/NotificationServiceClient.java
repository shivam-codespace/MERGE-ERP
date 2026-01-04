package com.mergeerp.feeservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "notification-service", url = "${services.notification.url}")
public interface NotificationServiceClient {
    
    @PostMapping("/notifications/send")
    void sendNotification(@RequestBody NotificationRequest request, @RequestHeader("Authorization") String token);
}

class NotificationRequest {
    private String recipientId;
    private String subject;
    private String message;
    private String type;
    // Getters and setters
}
