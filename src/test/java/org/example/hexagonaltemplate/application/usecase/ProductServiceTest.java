package org.example.hexagonaltemplate.application.usecase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.example.hexagonaltemplate.domain.model.Product;
import org.example.hexagonaltemplate.domain.ports.out.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    @SuppressWarnings("NullAway")
    private ProductRepository productRepository;

    @InjectMocks
    @SuppressWarnings("NullAway")
    private ProductService productService;

    @Test
    void createProduct_ShouldReturnCreatedProduct() {
        Product product = new Product(null, "Test Product", new BigDecimal("100.00"));
        Product savedProduct = new Product(1L, "Test Product", new BigDecimal("100.00"));

        when(productRepository.save(product)).thenReturn(savedProduct);

        Product result = productService.createProduct(product);

        assertNotNull(result);
        assertEquals(1L, result.id());
        assertEquals("Test Product", result.name());
        verify(productRepository).save(product);
    }

    @Test
    void getProduct_ShouldReturnProduct_WhenExists() {
        Product product = new Product(1L, "Test Product", new BigDecimal("100.00"));
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        Optional<Product> result = productService.getProduct(1L);

        assertTrue(result.isPresent());
        assertEquals(1L, result.get().id());
    }

    @Test
    void getAllProducts_ShouldReturnList() {
        List<Product> products = List.of(new Product(1L, "P1", BigDecimal.TEN));
        when(productRepository.findAll()).thenReturn(products);

        List<Product> result = productService.getAllProducts();

        assertEquals(1, result.size());
        assertEquals("P1", result.get(0).name());
    }
}
