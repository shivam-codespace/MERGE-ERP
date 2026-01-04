package com.mergeerp.studentservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableFeignClients
@EnableJpaAuditing
public class StudentServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(StudentServiceApplication.class, args);
		System.out.println("🚀 Student Service is running on port 9074");
		System.out.println("📚 Swagger UI: http://localhost:9074/api/v1/swagger-ui.html");
		System.out.println("📄 API Docs: http://localhost:9074/api/v1/api-docs");
	}

}
