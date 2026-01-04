package com.mergeerp.transportservice.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI Configuration
 * Configures Swagger/OpenAPI documentation
 */
@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Transport Service API",
                version = "1.0.0",
                description = "School Transport Management System - Manage vehicles, routes, and student assignments",
                contact = @Contact(
                        name = "MERGE ERP Support",
                        email = "support@mergeerp.com"
                )
        ),
        servers = {
                @Server(url = "http://localhost:9083/api/v1", description = "Local Development Server"),
                @Server(url = "http://localhost:8089", description = "Alternative Port")
        }
)
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT",
        description = "JWT authentication token"
)
public class OpenApiConfig {
}
