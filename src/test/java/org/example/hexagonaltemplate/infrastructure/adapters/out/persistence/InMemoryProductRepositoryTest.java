package org.example.hexagonaltemplate.infrastructure.adapters.out.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
    void save_ShouldReturnSameProduct() {
        UUID id = UUID.randomUUID();
        Product product = ProductMother.aDefaultProduct()
                .id(id)
                .name("Existing Product")
                .price(new BigDecimal("50.00"))
                .build();

        Product savedProduct = repository.save(product);

        assertEquals(id, savedProduct.id());
        assertEquals("Existing Product", savedProduct.name());
    }

    @Test
    void save_ShouldOverwrite_WhenIdAlreadyExists() {
        UUID id = UUID.randomUUID();
        repository.save(ProductMother.aDefaultProduct().id(id).name("Old").build());
        repository.save(ProductMother.aDefaultProduct().id(id).name("New").build());

        Optional<Product> result = repository.findById(id);

        assertTrue(result.isPresent());
        assertEquals("New", result.get().name());
        assertEquals(1, repository.findAll().size());
    }

    @Test
    void findById_ShouldReturnEmpty_WhenNotFound() {
        Optional<Product> result = repository.findById(UUID.randomUUID());
        assertTrue(result.isEmpty());
    }

    @Test
    void findById_ShouldReturnProduct_WhenFound() {
        Product saved = repository.save(ProductMother.aDefaultProduct().build());

        Optional<Product> result = repository.findById(saved.id());

        assertTrue(result.isPresent());
        assertEquals(saved, result.get());
    }

    @Test
    void findAll_ShouldReturnAllProducts() {
        repository.save(ProductMother.aDefaultProduct().name("P1").build());
        repository.save(ProductMother.aDefaultProduct().name("P2").build());

        List<Product> result = repository.findAll();

        assertEquals(2, result.size());
    }
}
