package com.mergeerp.documentservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.List;
import java.util.UUID;

@FeignClient(name = "user-service", url = "${user.service.url}")
public interface UserServiceClient {
    
    @GetMapping("/api/v1/students/{id}")
    StudentResponse getStudent(@PathVariable("id") UUID id, @RequestHeader("Authorization") String token);
    
    @GetMapping("/api/v1/teachers/{id}")
    TeacherResponse getTeacher(@PathVariable("id") UUID id, @RequestHeader("Authorization") String token);
    
    @GetMapping("/api/v1/parents/{id}/children")
    List<UUID> getParentChildren(@PathVariable("id") UUID id, @RequestHeader("Authorization") String token);
}

class StudentResponse {
    private UUID id;
    private String name;
    private UUID classId;
    // Getters and setters
}

class TeacherResponse {
    private UUID id;
    private String name;
    // Getters and setters
}
