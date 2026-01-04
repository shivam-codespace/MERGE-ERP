package com.mergeerp.gradesservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.UUID;

@FeignClient(name = "student-service", url = "${student.service.url}")
public interface StudentServiceClient {

    @GetMapping("/api/v1/students/{studentId}")
    StudentResponse getStudentById(
            @PathVariable("studentId") UUID studentId,
            @RequestHeader("Authorization") String token
    );

    record StudentResponse(
            UUID id,
            String name,
            UUID schoolId,
            UUID classId
    ) {}
}
