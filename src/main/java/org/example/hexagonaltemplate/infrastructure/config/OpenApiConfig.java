package org.example.hexagonaltemplate.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Hexagonal Architecture API")
                        .version("1.0")
                        .description("Documentation for the Hexagonal Template API")
                        .license(new License().name("MIT License").url("https://springdoc.org")));
    }
}
