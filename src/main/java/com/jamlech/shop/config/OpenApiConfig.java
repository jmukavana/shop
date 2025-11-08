package com.jamlech.shop.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.tags.Tag;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Value("${server.port:8080}")
    private int serverPort;

    @Bean
    public OpenAPI shopOpenAPI() {
        final String securitySchemeName = "bearerAuth";
        final String localUrl = "http://localhost:" + serverPort;

        return new OpenAPI()
                .info(new Info()
                        .title("Jamlech Shop API")
                        .version("v1.0.0")
                        .description("""
                            This documentation describes all available endpoints for the **Jamlech Shop Platform**.
                            """)
                        .contact(new Contact()
                                .name("Jamlech Developer Support")
                                .email("support@jamlech.com")
                                .url("https://jamlech.com"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT"))
                )
                // Add Bearer Auth globally
                .addSecurityItem(new SecurityRequirement().addList(securitySchemeName))
                .components(new Components().addSecuritySchemes(securitySchemeName,
                        new SecurityScheme()
                                .name(securitySchemeName)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Use your JWT token obtained from the authentication endpoint.")
                ))
                // Define servers
                .servers(List.of(
                        new Server().url(localUrl).description("Local Development Server"),
                        new Server().url("https://api.jamlech.com").description("Production Server")
                ))
                // Tag grouping (helps organize Swagger UI)
                .tags(List.of(
                        new Tag().name("Authentication").description("Endpoints for login, registration, and token management"),
                        new Tag().name("Users").description("Endpoints for managing user profiles, passwords, and account status")
                ));
    }
}
