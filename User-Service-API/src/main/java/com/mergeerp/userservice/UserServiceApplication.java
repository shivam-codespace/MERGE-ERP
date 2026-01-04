package com.mergeerp.userservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableFeignClients
@EnableJpaAuditing
public class UserServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(UserServiceApplication.class, args);
		System.out.println("🚀 User Service is running on port 9071");
		System.out.println("📚 Swagger UI: http://localhost:9071/api/v1/swagger-ui.html");
		System.out.println("📄 API Docs: http://localhost:9071/api/v1/api-docs");
	}

}
