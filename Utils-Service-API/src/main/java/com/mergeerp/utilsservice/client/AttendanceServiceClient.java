package com.mergeerp.utilsservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

@FeignClient(name = "attendance-service", url = "${attendance.service.url:http://localhost:9076}")
public interface AttendanceServiceClient {
    
    @GetMapping("/api/v1/attendance/student")
    Map<String, Object> getStudentAttendance(
        @RequestParam UUID studentId,
        @RequestParam LocalDate startDate,
        @RequestParam LocalDate endDate
    );
    
    @GetMapping("/api/v1/attendance/class")
    Map<String, Object> getClassAttendance(
        @RequestParam UUID classId,
        @RequestParam(required = false) String section,
        @RequestParam LocalDate startDate,
        @RequestParam LocalDate endDate
    );
}
