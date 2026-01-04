package com.mergeerp.transportservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.List;
import java.util.UUID;

/**
 * User Service Feign Client
 * Communicates with User Service for student/parent/teacher information
 */
@FeignClient(name = "user-service", url = "${services.user.url}")
public interface UserServiceClient {
    
    @GetMapping("/students/{id}")
    StudentResponse getStudent(@PathVariable UUID id, @RequestHeader("Authorization") String token);
    
    @GetMapping("/teachers/{id}")
    TeacherResponse getTeacher(@PathVariable UUID id, @RequestHeader("Authorization") String token);
    
    @GetMapping("/parents/{id}/children")
    List<UUID> getParentChildren(@PathVariable UUID id, @RequestHeader("Authorization") String token);
    
    record StudentResponse(UUID id, String name, UUID schoolId, UUID classId) {}
    record TeacherResponse(UUID id, String name, UUID schoolId, List<UUID> classIds) {}
}
