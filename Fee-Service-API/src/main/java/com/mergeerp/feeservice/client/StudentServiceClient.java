package com.mergeerp.feeservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.UUID;

@FeignClient(name = "student-service", url = "${services.student.url}")
public interface StudentServiceClient {
    
    @GetMapping("/students/{id}")
    StudentResponse getStudent(@PathVariable("id") UUID id, @RequestHeader("Authorization") String token);
}

class StudentResponse {
    private UUID id;
    private String name;
    private UUID classId;
    private UUID schoolId;
    // Getters and setters
}
