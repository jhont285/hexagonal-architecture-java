package org.example.hexagonaltemplate.domain.ports.in;

import java.util.List;
import org.example.hexagonaltemplate.domain.exception.ProductNotFoundException;
import org.example.hexagonaltemplate.domain.model.Product;

public interface GetProductUseCase {
    Product getProduct(Long id) throws ProductNotFoundException;

    List<Product> getAllProducts();
}
