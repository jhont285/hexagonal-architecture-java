package org.example.hexagonaltemplate.domain.model;

import java.math.BigDecimal;
import java.util.UUID;
import lombok.Builder;

@Builder(toBuilder = true)
public record Product(UUID id, String name, BigDecimal price) {}
