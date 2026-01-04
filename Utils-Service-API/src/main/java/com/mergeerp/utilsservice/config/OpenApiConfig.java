package com.mergeerp.utilsservice.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {
    
    @Value("${server.port:3013}")
    private String serverPort;
    
    @Bean
    public OpenAPI utilsServiceOpenAPI() {
        Server server = new Server();
        server.setUrl("http://localhost:" + serverPort);
        server.setDescription("Utils Service - Development");
        
        Contact contact = new Contact();
        contact.setName("MergeERP Support");
        contact.setEmail("support@mergeerp.com");
        
        License license = new License()
            .name("MIT License")
            .url("https://opensource.org/licenses/MIT");
        
        Info info = new Info()
            .title("Utils Service API")
            .version("1.0.0")
            .description("Utils Service for MergeERP - Document Generation, Timetable, and Notice Management")
            .contact(contact)
            .license(license);
        
        SecurityScheme securityScheme = new SecurityScheme()
            .type(SecurityScheme.Type.HTTP)
            .scheme("bearer")
            .bearerFormat("JWT")
            .in(SecurityScheme.In.HEADER)
            .name("Authorization");
        
        SecurityRequirement securityRequirement = new SecurityRequirement()
            .addList("bearerAuth");
        
        return new OpenAPI()
            .info(info)
            .servers(List.of(server))
            .addSecurityItem(securityRequirement)
            .schemaRequirement("bearerAuth", securityScheme);
    }
}
