package org.example.hexagonaltemplate.domain.ports.in;

import java.util.List;
import java.util.Optional;
import org.example.hexagonaltemplate.domain.model.Product;

public interface GetProductUseCase {
    Optional<Product> getProduct(Long id);

    List<Product> getAllProducts();
}
