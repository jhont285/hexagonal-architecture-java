package org.example.hexagonaltemplate.infrastructure.config;

import org.example.hexagonaltemplate.application.usecase.ProductService;
import org.example.hexagonaltemplate.domain.ports.out.ProductRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ApplicationConfig {

    @Bean
    public ProductService productService(ProductRepository productRepository) {
        return new ProductService(productRepository);
    }
}
