package org.example.hexagonaltemplate.domain.ports.in;

import org.example.hexagonaltemplate.domain.command.CreateProductCommand;
import org.example.hexagonaltemplate.domain.model.Product;

public interface CreateProductUseCase {
    Product createProduct(CreateProductCommand product);
}
