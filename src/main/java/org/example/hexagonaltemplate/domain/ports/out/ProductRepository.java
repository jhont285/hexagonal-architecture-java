package org.example.hexagonaltemplate.domain.ports.out;

import java.util.List;
import java.util.Optional;
import org.example.hexagonaltemplate.domain.model.Product;

public interface ProductRepository {
    Product save(Product product);

    Optional<Product> findById(Long id);

    List<Product> findAll();
}
