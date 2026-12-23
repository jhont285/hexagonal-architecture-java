package org.example.hexagonaltemplate.infrastructure.adapters.in.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public record ProductRequest(
        @Schema(example = "Smartphone") @NotBlank(message = "Name is required")
        String name,

        @Schema(example = "999.99") @Positive(message = "Price must be positive")
        BigDecimal price) {}
