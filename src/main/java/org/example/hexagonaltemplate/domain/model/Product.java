package org.example.hexagonaltemplate.domain.model;

import java.math.BigDecimal;
import lombok.Builder;
import org.jspecify.annotations.Nullable;

@Builder(toBuilder = true)
public record Product(@Nullable Long id, String name, BigDecimal price) {}
