package org.example.hexagonaltemplate.domain.command;

import java.math.BigDecimal;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class CreateProductCommandMother {

    public static CreateProductCommand.CreateProductCommandBuilder aProductCommandDefault() {
        return CreateProductCommand.builder().name("Test Product").price(BigDecimal.TEN);
    }
}
