package com.mergeerp.utilsservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@FeignClient(name = "student-service", url = "${student.service.url:http://localhost:9074}")
public interface StudentServiceClient {
    
    @GetMapping("/api/v1/students/{id}")
    Map<String, Object> getStudentById(@PathVariable UUID id);
    
    @GetMapping("/api/v1/students")
    Map<String, Object> getStudentsByClass(
        @RequestParam UUID schoolId,
        @RequestParam UUID classId,
        @RequestParam(required = false) String section
    );
    
    @GetMapping("/api/v1/students/bulk")
    List<Map<String, Object>> getStudentsByIds(@RequestParam List<UUID> ids);
}
