package in.mergeerp.library.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Library Service API",
                version = "1.0",
                description = "API for managing library operations including books, categories, members, and issue/return records",
                contact = @Contact(
                        name = "MergeERP Support",
                        email = "support@mergeerp.com"
                )
        ),
        servers = {
                @Server(url = "http://localhost:9075", description = "Local Development Server"),
                @Server(url = "https://api.mergeerp.com/library", description = "Production Server")
        }
)
public class OpenApiConfig {
}
