package com.example.bookstore.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * springdoc-openapi generates the Swagger UI from the controllers
 * automatically; this bean only supplies the API metadata shown
 * at the top of the docs page.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI bookstoreOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Bookstore API")
                        .version("1.0")
                        .description("A small Bookstore REST API built for Java/Spring Boot interview preparation — "
                                + "layered architecture, DTOs, validation, global exception handling, pagination, "
                                + "and a full test pyramid."));
    }
}
