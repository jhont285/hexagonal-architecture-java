package org.example.hexagonaltemplate.infrastructure.adapters.in.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.util.List;
import org.example.hexagonaltemplate.domain.model.Product;
import org.example.hexagonaltemplate.domain.ports.in.CreateProductUseCase;
import org.example.hexagonaltemplate.domain.ports.in.GetProductUseCase;
import org.example.hexagonaltemplate.infrastructure.adapters.in.web.dto.ProductRequest;
import org.example.hexagonaltemplate.infrastructure.adapters.in.web.mapper.ProductMapperImpl;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ProductController.class)
@Import(ProductMapperImpl.class)
class ProductControllerTest {

    @Autowired
    @SuppressWarnings("NullAway")
    private MockMvc mockMvc;

    @Autowired
    @SuppressWarnings("NullAway")
    private ObjectMapper objectMapper;

    @MockitoBean
    @SuppressWarnings("NullAway")
    private CreateProductUseCase createProductUseCase;

    @MockitoBean
    @SuppressWarnings("NullAway")
    private GetProductUseCase getProductUseCase;

    @Test
    void createProduct_ShouldReturnCreated() throws Exception {
        ProductRequest productRequest = new ProductRequest("Test Product", new BigDecimal("100.00"));
        Product createdProduct = Product.builder()
                .id(1L)
                .name("Test Product")
                .price(new BigDecimal("100.00"))
                .build();

        when(createProductUseCase.createProduct(any(Product.class))).thenReturn(createdProduct);

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(productRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Test Product"));
    }

    @Test
    void getProductById_ShouldReturnProduct_WhenExists() throws Exception {
        Product product = Product.builder()
                .id(1L)
                .name("Test Product")
                .price(new BigDecimal("100.00"))
                .build();
        when(getProductUseCase.getProduct(1L)).thenReturn(product);

        mockMvc.perform(get("/api/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Test Product"));
    }

    @Test
    void getProductById_ShouldReturnNotFound_WhenNotExists() throws Exception {
        when(getProductUseCase.getProduct(1L))
                .thenThrow(new org.example.hexagonaltemplate.domain.exception.ProductNotFoundException(1L));

        mockMvc.perform(get("/api/products/1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.type").value("https://api.example.com/errors/not-found"))
                .andExpect(jsonPath("$.title").value("Product Not Found"))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Product with ID 1 not found"));
    }

    @Test
    void createProduct_ShouldReturnBadRequest_WhenInvalidInput() throws Exception {
        ProductRequest invalidRequest = new ProductRequest("", new BigDecimal("-10.00"));

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Constraint Violation"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors").isArray())
                .andExpect(jsonPath("$.errors[?(@.field == 'name')].message").value("Name is required"))
                .andExpect(jsonPath("$.errors[?(@.field == 'price')].message").value("Price must be positive"));
    }

    @Test
    void getAllProducts_ShouldReturnList() throws Exception {
        Product product = Product.builder()
                .id(1L)
                .name("Test Product")
                .price(new BigDecimal("100.00"))
                .build();
        when(getProductUseCase.getAllProducts()).thenReturn(List.of(product));

        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Test Product"));
    }
}
