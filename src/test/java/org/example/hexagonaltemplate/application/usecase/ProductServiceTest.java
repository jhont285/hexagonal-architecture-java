package org.example.hexagonaltemplate.application.usecase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.example.hexagonaltemplate.domain.command.CreateProductCommand;
import org.example.hexagonaltemplate.domain.command.CreateProductCommandMother;
import org.example.hexagonaltemplate.domain.model.Product;
import org.example.hexagonaltemplate.domain.model.ProductMother;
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
        CreateProductCommand command =
                CreateProductCommandMother.aProductCommandDefault().build();

        when(productRepository.save(any(Product.class))).then(returnsFirstArg());

        Product result = productService.createProduct(command);

        assertNotNull(result.id());
        assertEquals("Test Product", result.name());
        verify(productRepository).save(any(Product.class));
    }

    @Test
    void getProduct_ShouldReturnProduct_WhenExists() {
        UUID id = UUID.randomUUID();
        Product product = ProductMother.aDefaultProduct().id(id).build();
        when(productRepository.findById(id)).thenReturn(Optional.of(product));

        Product result = productService.getProduct(id);

        assertEquals(id, result.id());
    }

    @Test
    void getAllProducts_ShouldReturnList() {
        UUID id = UUID.randomUUID();
        List<Product> products = List.of(
                Product.builder().id(id).name("P1").price(BigDecimal.TEN).build());
        when(productRepository.findAll()).thenReturn(products);

        List<Product> result = productService.getAllProducts();

        assertEquals(1, result.size());
        assertEquals("P1", result.getFirst().name());
    }
}
