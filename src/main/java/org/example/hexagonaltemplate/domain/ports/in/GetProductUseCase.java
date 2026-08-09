package org.example.hexagonaltemplate.domain.ports.in;

import java.util.List;
import org.example.hexagonaltemplate.domain.exception.ProductNotFoundException;
import org.example.hexagonaltemplate.domain.model.Product;

public interface GetProductUseCase {
    /**
     * Retrieves a product by its identifier.
     *
     * @param id The product identifier.
     * @return The found product.
     * @throws ProductNotFoundException If the product is not found.
     */
    Product getProduct(Long id);

    List<Product> getAllProducts();
}
