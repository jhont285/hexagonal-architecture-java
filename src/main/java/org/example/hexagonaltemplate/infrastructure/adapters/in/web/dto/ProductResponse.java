package org.example.hexagonaltemplate.infrastructure.adapters.in.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.util.UUID;

public record ProductResponse(
        @Schema(example = "123e4567-e89b-12d3-a456-426614174000")
        UUID id,

        @Schema(example = "Smartphone") String name,
        @Schema(example = "999.99") BigDecimal price) {}
