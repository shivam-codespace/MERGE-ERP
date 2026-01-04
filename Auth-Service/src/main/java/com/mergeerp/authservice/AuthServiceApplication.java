package com.mergeerp.authservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableFeignClients
@EnableJpaAuditing
public class AuthServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(AuthServiceApplication.class, args);
		System.out.println("🚀 Auth Service is running on port 9081");
		System.out.println("📚 Swagger UI: http://localhost:9081/api/v1/swagger-ui.html");
		System.out.println("📄 API Docs: http://localhost:9081/api/v1/api-docs");
	}

}
