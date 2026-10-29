package org.example.hexagonaltemplate.domain.model;

import java.math.BigDecimal;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class ProductMother {

    public static Product.ProductBuilder aDefaultProduct() {
        return Product.builder().id(UUID.randomUUID()).name("Test Product").price(new BigDecimal("100.00"));
    }
}
