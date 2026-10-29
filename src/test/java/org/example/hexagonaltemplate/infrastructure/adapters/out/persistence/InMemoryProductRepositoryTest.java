package org.example.hexagonaltemplate.infrastructure.adapters.out.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.example.hexagonaltemplate.domain.model.Product;
import org.example.hexagonaltemplate.domain.model.ProductMother;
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
        Product product = ProductMother.aProductWithoutId()
                .name("Test Product")
                .price(new BigDecimal("100.00"))
                .build();

        Product savedProduct = repository.save(product);

        assertNotNull(savedProduct.id());
        assertEquals(1L, savedProduct.id());
        assertEquals("Test Product", savedProduct.name());
    }

    @Test
    void save_ShouldUseExistingId_WhenIdIsProvided() {
        UUID id = UUID.randomUUID();
        Product product = ProductMother.aDefaultProduct()
                .id(id)
                .name("Existing Product")
                .price(new BigDecimal("50.00"))
                .build();

        Product savedProduct = repository.save(product);

        assertEquals(id, savedProduct.id());
    }

    @Test
    void findById_ShouldReturnEmpty_WhenNotFound() {
        Optional<Product> result = repository.findById(UUID.randomUUID());
        assertTrue(result.isEmpty());
    }

    @Test
    void findById_ShouldReturnProduct_WhenFound() {
        Product product = ProductMother.aProductWithoutId()
                .name("Test Product")
                .price(new BigDecimal("100.00"))
                .build();
        Product saved = repository.save(product);
        UUID id = saved.id();
        assertNotNull(id);

        Optional<Product> result = repository.findById(id);

        assertTrue(result.isPresent());
        assertEquals(id, result.get().id());
    }

    @Test
    void findAll_ShouldReturnAllProducts() {
        repository.save(ProductMother.aProductWithoutId()
                .name("P1")
                .price(BigDecimal.TEN)
                .build());
        repository.save(ProductMother.aProductWithoutId()
                .name("P2")
                .price(BigDecimal.ZERO)
                .build());

        List<Product> result = repository.findAll();

        assertEquals(2, result.size());
    }
}
