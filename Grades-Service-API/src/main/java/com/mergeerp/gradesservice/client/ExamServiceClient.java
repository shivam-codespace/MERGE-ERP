package com.mergeerp.gradesservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.UUID;

@FeignClient(name = "exam-service", url = "${exam.service.url}")
public interface ExamServiceClient {

    @GetMapping("/api/v1/exams/{examId}")
    ExamResponse getExamById(
            @PathVariable("examId") UUID examId,
            @RequestHeader("Authorization") String token
    );

    record ExamResponse(
            UUID id,
            String name,
            UUID schoolId
    ) {}
}
