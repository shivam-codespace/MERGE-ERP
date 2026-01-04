package com.mergeerp.feeservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class FeeServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(FeeServiceApplication.class, args);
        System.out.println("🚀 Fee Service is running on port 9079");
        System.out.println("📚 Swagger UI: http://localhost:9079/api/v1/swagger-ui.html");
    }

}
