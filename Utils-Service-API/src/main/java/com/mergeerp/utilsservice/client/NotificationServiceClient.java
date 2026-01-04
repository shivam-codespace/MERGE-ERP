package com.mergeerp.utilsservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

@FeignClient(name = "notification-service", url = "${notification.service.url:http://localhost:9085}")
public interface NotificationServiceClient {
    
    @PostMapping("/api/v1/notifications/send")
    Map<String, Object> sendNotification(@RequestBody Map<String, Object> notificationRequest);
}
