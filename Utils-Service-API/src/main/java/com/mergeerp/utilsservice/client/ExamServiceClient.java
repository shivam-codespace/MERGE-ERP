package com.mergeerp.utilsservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;
import java.util.UUID;

@FeignClient(name = "exam-service", url = "${exam.service.url:http://localhost:9077}")
public interface ExamServiceClient {
    
    @GetMapping("/api/v1/exams/{id}")
    Map<String, Object> getExamById(@PathVariable UUID id);
    
    @GetMapping("/api/v1/exams/{examId}/schedule")
    Map<String, Object> getExamSchedule(@PathVariable UUID examId);
    
    @GetMapping("/api/v1/exams/{examId}/results/{studentId}")
    Map<String, Object> getStudentResult(
        @PathVariable UUID examId,
        @PathVariable UUID studentId
    );
}
