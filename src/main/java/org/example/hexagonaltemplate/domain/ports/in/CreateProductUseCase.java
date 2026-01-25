package org.example.hexagonaltemplate.domain.ports.in;

import org.example.hexagonaltemplate.domain.model.Product;

public interface CreateProductUseCase {
    Product createProduct(Product product);
}
