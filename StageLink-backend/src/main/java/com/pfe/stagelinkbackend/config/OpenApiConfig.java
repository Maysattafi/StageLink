package com.pfe.stagelinkbackend.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI stageLinkOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("StageLink API")
                        .description(
                                "REST API for managing internship offers and applications."
                        )
                        .version("1.0.0"));
    }
}