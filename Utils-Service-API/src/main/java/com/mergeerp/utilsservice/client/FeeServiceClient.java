package com.mergeerp.utilsservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;
import java.util.UUID;

@FeignClient(name = "fee-service", url = "${fee.service.url:http://localhost:9079}")
public interface FeeServiceClient {
    
    @GetMapping("/api/v1/fees/student/{studentId}")
    Map<String, Object> getStudentFees(@PathVariable UUID studentId);
    
    @GetMapping("/api/v1/fees/student/{studentId}/pending")
    Map<String, Object> getPendingFees(@PathVariable UUID studentId);
    
    @GetMapping("/api/v1/fees/structure/{id}")
    Map<String, Object> getFeeStructure(@PathVariable UUID id);
}
