package com.mergeerp.teacherservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class TeacherServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(TeacherServiceApplication.class, args);
        System.out.println("🚀 Teacher Service is running on port 9073");
        System.out.println("📚 Swagger UI: http://localhost:9073/api/v1/swagger-ui.html");
        System.out.println("📄 API Docs: http://localhost:9073/api/v1/api-docs");
        System.out.println("🔐 JWT Authentication enabled");
    }
}
