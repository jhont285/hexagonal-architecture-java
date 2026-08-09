package org.example.hexagonaltemplate.infrastructure.adapters.out.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.example.hexagonaltemplate.domain.model.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class InMemoryProductRepositoryTest {

    @SuppressWarnings("NullAway")
    @InjectMocks
    private InMemoryProductRepository repository;

    @Test
    void save_ShouldGenerateId_WhenIdIsNull() {
        Product product = new Product(null, "Test Product", new BigDecimal("100.00"));

        Product savedProduct = repository.save(product);

        assertNotNull(savedProduct.id());
        assertEquals(1L, savedProduct.id());
        assertEquals("Test Product", savedProduct.name());
    }

    @Test
    void save_ShouldUseExistingId_WhenIdIsProvided() {
        Product product = new Product(99L, "Existing Product", new BigDecimal("50.00"));

        Product savedProduct = repository.save(product);

        assertEquals(99L, savedProduct.id());
    }

    @Test
    void findById_ShouldReturnEmpty_WhenNotFound() {
        Optional<Product> result = repository.findById(1L);
        assertTrue(result.isEmpty());
    }

    @Test
    void findById_ShouldReturnProduct_WhenFound() {
        Product product = new Product(null, "Test Product", new BigDecimal("100.00"));
        Product saved = repository.save(product);
        Long id = saved.id();
        assertNotNull(id);

        Optional<Product> result = repository.findById(id);

        assertTrue(result.isPresent());
        assertEquals(id, result.get().id());
    }

    @Test
    void findAll_ShouldReturnAllProducts() {
        repository.save(new Product(null, "P1", BigDecimal.TEN));
        repository.save(new Product(null, "P2", BigDecimal.ZERO));

        List<Product> result = repository.findAll();

        assertEquals(2, result.size());
    }
}
