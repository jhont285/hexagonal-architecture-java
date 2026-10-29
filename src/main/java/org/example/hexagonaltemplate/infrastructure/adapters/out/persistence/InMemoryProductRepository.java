package org.example.hexagonaltemplate.infrastructure.adapters.out.persistence;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import lombok.extern.slf4j.Slf4j;
import org.example.hexagonaltemplate.domain.model.Product;
import org.example.hexagonaltemplate.domain.ports.out.ProductRepository;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class InMemoryProductRepository implements ProductRepository {

    private final Map<UUID, Product> products = new ConcurrentHashMap<>();

    @Override
    public Product save(Product product) {
        log.info("Saving product: {}", product);
        products.put(product.id(), product);
        return product;
    }

    @Override
    public Optional<Product> findById(UUID id) {
        log.info("Finding product by id: {}", id);
        return Optional.ofNullable(products.get(id));
    }

    @Override
    public List<Product> findAll() {
        log.info("Finding all products");
        return List.copyOf(products.values());
    }
}
