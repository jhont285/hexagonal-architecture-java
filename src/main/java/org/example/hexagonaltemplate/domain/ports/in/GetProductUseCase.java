package org.example.hexagonaltemplate.domain.ports.in;

import java.util.List;
import org.example.hexagonaltemplate.domain.exception.DomainException;
import org.example.hexagonaltemplate.domain.exception.ErrorCode;
import org.example.hexagonaltemplate.domain.model.Product;

public interface GetProductUseCase {
    /**
     * Retrieves a product by its identifier.
     *
     * @param id The product identifier.
     * @return The found product.
     * @throws DomainException if the product is not found (Code: {@link ErrorCode#PRODUCT_NOT_FOUND}).
     */
    Product getProduct(Long id);

    List<Product> getAllProducts();
}
