package com.mergeerp.documentservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.UUID;

@FeignClient(name = "school-service", url = "${school.service.url}")
public interface SchoolServiceClient {
    
    @GetMapping("/api/v1/schools/{id}")
    SchoolResponse getSchool(@PathVariable("id") UUID id, @RequestHeader("Authorization") String token);
}

class SchoolResponse {
    private UUID id;
    private String name;
    private String address;
    // Getters and setters
}
