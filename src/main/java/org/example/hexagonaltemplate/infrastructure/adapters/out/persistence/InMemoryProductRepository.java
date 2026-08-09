package org.example.hexagonaltemplate.infrastructure.adapters.out.persistence;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import lombok.extern.slf4j.Slf4j;
import org.example.hexagonaltemplate.domain.model.Product;
import org.example.hexagonaltemplate.domain.ports.out.ProductRepository;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class InMemoryProductRepository implements ProductRepository {

    private final Map<Long, Product> products = new ConcurrentHashMap<>();
    private final AtomicLong idCounter = new AtomicLong(1);

    @Override
    public Product save(Product product) {
        log.info("Saving product: {}", product);
        Product productToSave = product.id() == null
                ? new Product(idCounter.getAndIncrement(), product.name(), product.price())
                : product;
        products.put(productToSave.id(), productToSave);
        return productToSave;
    }

    @Override
    public Optional<Product> findById(Long id) {
        log.info("Finding product by id: {}", id);
        return Optional.ofNullable(products.get(id));
    }

    @Override
    public List<Product> findAll() {
        log.info("Finding all products");
        return new ArrayList<>(products.values());
    }
}
