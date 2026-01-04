package com.mergeerp.documentservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class DocumentServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(DocumentServiceApplication.class, args);
        System.out.println("🚀 Document Service is running on port 9084");
        System.out.println("📚 Swagger UI: http://localhost:9084/api/v1/swagger-ui.html");
    }

}
