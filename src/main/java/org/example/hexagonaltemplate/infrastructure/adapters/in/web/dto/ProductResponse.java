package org.example.hexagonaltemplate.infrastructure.adapters.in.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

public record ProductResponse(
        @Schema(example = "1") Long id,
        @Schema(example = "Smartphone") String name,
        @Schema(example = "999.99") BigDecimal price) {}
