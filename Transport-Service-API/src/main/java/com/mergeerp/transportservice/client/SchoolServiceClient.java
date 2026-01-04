package com.mergeerp.transportservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.UUID;

/**
 * School Service Feign Client
 * Communicates with School Service for school information
 */
@FeignClient(name = "school-service", url = "${services.school.url}")
public interface SchoolServiceClient {
    
    @GetMapping("/schools/{id}")
    SchoolResponse getSchool(@PathVariable UUID id, @RequestHeader("Authorization") String token);
    
    record SchoolResponse(UUID id, String name, String address) {}
}
