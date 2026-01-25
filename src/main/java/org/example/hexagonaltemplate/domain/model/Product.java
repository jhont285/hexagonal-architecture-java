package org.example.hexagonaltemplate.domain.model;

import java.math.BigDecimal;
import org.jspecify.annotations.Nullable;

public record Product(@Nullable Long id, String name, BigDecimal price) {}
