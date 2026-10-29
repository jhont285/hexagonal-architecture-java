package org.example.hexagonaltemplate.domain.command;

import java.math.BigDecimal;
import lombok.Builder;

@Builder
public record CreateProductCommand(String name, BigDecimal price) {}
