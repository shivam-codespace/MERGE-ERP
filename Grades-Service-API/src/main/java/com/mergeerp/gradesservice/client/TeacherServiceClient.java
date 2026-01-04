package com.mergeerp.gradesservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.List;
import java.util.UUID;

@FeignClient(name = "teacher-service", url = "${teacher.service.url}")
public interface TeacherServiceClient {

    @GetMapping("/api/v1/teachers/{teacherId}")
    TeacherResponse getTeacherById(
            @PathVariable("teacherId") UUID teacherId,
            @RequestHeader("Authorization") String token
    );

    @GetMapping("/api/v1/teachers/{teacherId}/assigned-students")
    List<UUID> getAssignedStudents(
            @PathVariable("teacherId") UUID teacherId,
            @RequestHeader("Authorization") String token
    );

    record TeacherResponse(
            UUID id,
            String name,
            UUID schoolId,
            List<UUID> assignedClasses
    ) {}
}
