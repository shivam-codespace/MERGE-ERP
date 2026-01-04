package com.mergeerp.userservice.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "MERGE ERP - User Service API",
                version = "1.0.0",
                description = "User Management Service for School Management System",
                contact = @Contact(
                        name = "MERGE ERP Team",
                        email = "support@mergeerp.com",
                        url = "https://mergeerp.com"
                ),
                license = @License(
                        name = "MIT License",
                        url = "https://opensource.org/licenses/MIT"
                )
        ),
        servers = {
                @Server(
                        url = "http://localhost:3002/api/v1",
                        description = "Local Development Server"
                ),
                @Server(
                        url = "https://api.mergeerp.com/v1",
                        description = "Production Server"
                )
        }
)
public class OpenAPIConfig {
}
