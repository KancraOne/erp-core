package com.kancraone.erp_core.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class SwaggerConfig {

    @Value("${server.port:8080}")
    private String serverPort;

    @Bean
    public OpenAPI customOpenAPI() {
        Server server = new Server();
        server.setUrl("http://localhost:" + serverPort);
        server.setDescription("Development Server");

        Contact contact = new Contact();
        contact.setEmail("admin@kancraone.com");
        contact.setName("KancraOne Development Team");
        contact.setUrl("https://github.com/KancraOne");

        License license = new License();
        license.setName("MIT License");
        license.setUrl("https://choosealicense.com/licenses/mit/");

        Info info = new Info()
                .title("ERP Core API")
                .version("1.0.0")
                .contact(contact)
                .description("Comprehensive ERP Core backend services with PostgreSQL, RabbitMQ, and Redis integration. " +
                            "This API provides CRUD operations for various ERP modules with clean architecture pattern.")
                .termsOfService("https://github.com/KancraOne/erp-core")
                .license(license);

        return new OpenAPI()
                .info(info)
                .servers(List.of(server));
    }
}
