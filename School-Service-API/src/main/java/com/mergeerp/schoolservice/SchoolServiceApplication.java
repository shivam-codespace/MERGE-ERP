package com.mergeerp.schoolservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class SchoolServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(SchoolServiceApplication.class, args);
        System.out.println("🚀 School Service is running on port 9072");
        System.out.println("📚 Swagger UI: http://localhost:9072/api/v1/swagger-ui.html");
        System.out.println("📄 API Docs: http://localhost:9072/api/v1/api-docs");
        System.out.println("🔐 JWT Authentication enabled");
    }
}
