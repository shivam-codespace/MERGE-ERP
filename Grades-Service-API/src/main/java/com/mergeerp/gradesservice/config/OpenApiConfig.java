package com.mergeerp.gradesservice.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Grades Service API",
                version = "1.0",
                description = "API for managing student grades in the School Management System",
                contact = @Contact(
                        name = "MergeERP Support",
                        email = "support@mergeerp.com"
                )
        ),
        servers = {
                @Server(url = "http://localhost:8085", description = "Local Development Server"),
                @Server(url = "https://api.mergeerp.com/grades", description = "Production Server")
        }
)
@SecurityScheme(
        name = "Bearer Authentication",
        type = SecuritySchemeType.HTTP,
        bearerFormat = "JWT",
        scheme = "bearer"
)
public class OpenApiConfig {
}
