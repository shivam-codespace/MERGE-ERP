package com.mergeerp.utilsservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Map;
import java.util.UUID;

@FeignClient(name = "school-service", url = "${school.service.url:http://localhost:9072}")
public interface SchoolServiceClient {
    
    @GetMapping("/api/v1/schools/{id}")
    Map<String, Object> getSchoolById(@PathVariable UUID id);
    
    @GetMapping("/api/v1/schools/{schoolId}/classes/{classId}")
    Map<String, Object> getClassById(
        @PathVariable UUID schoolId,
        @PathVariable UUID classId
    );
}
