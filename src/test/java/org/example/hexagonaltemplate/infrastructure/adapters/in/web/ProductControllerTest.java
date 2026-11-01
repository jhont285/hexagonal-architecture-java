package org.example.hexagonaltemplate.infrastructure.adapters.in.web;

import static com.atlassian.oai.validator.mockmvc.OpenApiValidationMatchers.openApi;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.atlassian.oai.validator.OpenApiInteractionValidator;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.example.hexagonaltemplate.domain.command.CreateProductCommand;
import org.example.hexagonaltemplate.domain.exception.DomainException;
import org.example.hexagonaltemplate.domain.exception.ErrorCode;
import org.example.hexagonaltemplate.domain.model.Product;
import org.example.hexagonaltemplate.domain.model.ProductMother;
import org.example.hexagonaltemplate.domain.ports.in.CreateProductUseCase;
import org.example.hexagonaltemplate.domain.ports.in.GetProductUseCase;
import org.example.hexagonaltemplate.infrastructure.adapters.in.web.dto.ProductRequest;
import org.example.hexagonaltemplate.infrastructure.adapters.in.web.mapper.InfraProductMapperImpl;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ProductController.class)
@Import(InfraProductMapperImpl.class)
class ProductControllerTest {

    private static final OpenApiInteractionValidator CONTRACT = OpenApiInteractionValidator.createForSpecificationUrl(
                    OpenApiContractTest.CONTRACT_RESOURCE)
            .build();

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
        Product createdProduct = ProductMother.aDefaultProduct().build();
        String expectedId = String.valueOf(createdProduct.id());

        when(createProductUseCase.createProduct(any(CreateProductCommand.class)))
                .thenReturn(createdProduct);

        mockMvc.perform(post("/v1/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(productRequest)))
                .andExpect(status().isCreated())
                .andExpect(openApi().isValid(CONTRACT))
                .andExpect(jsonPath("$.id").value(expectedId))
                .andExpect(jsonPath("$.name").value("Test Product"));
    }

    @Test
    void getProductById_ShouldReturnProduct_WhenExists() throws Exception {
        UUID id = UUID.randomUUID();
        Product product = ProductMother.aDefaultProduct().id(id).build();
        when(getProductUseCase.getProduct(id)).thenReturn(product);

        mockMvc.perform(get("/v1/api/products/" + id))
                .andExpect(status().isOk())
                .andExpect(openApi().isValid(CONTRACT))
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.name").value("Test Product"));
    }

    @Test
    void getProductById_ShouldReturnNotFound_WhenNotExists() throws Exception {
        UUID id = UUID.randomUUID();
        when(getProductUseCase.getProduct(id)).thenThrow(new DomainException(ErrorCode.PRODUCT_NOT_FOUND, id));

        mockMvc.perform(get("/v1/api/products/" + id))
                .andExpect(status().isNotFound())
                .andExpect(openApi().isValid(CONTRACT))
                .andExpect(jsonPath("$.type").value("https://api.example.com/errors/HEX-DOM-001"))
                .andExpect(jsonPath("$.title").value("Domain Rule Violation"))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Product with ID %s not found.".formatted(id)));
    }

    @Test
    void createProduct_ShouldReturnBadRequest_WhenInvalidInput() throws Exception {
        ProductRequest invalidRequest = new ProductRequest("", new BigDecimal("-10.00"));

        mockMvc.perform(post("/v1/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(openApi().isValid(CONTRACT))
                .andExpect(jsonPath("$.title").value("Constraint Violation"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors").isArray())
                .andExpect(jsonPath("$.errors[?(@.field == 'name')].message").value("Name is required"))
                .andExpect(jsonPath("$.errors[?(@.field == 'price')].message").value("Price must be positive"));
    }

    @Test
    void getAllProducts_ShouldReturnList() throws Exception {
        Product product = ProductMother.aDefaultProduct().build();
        String expectedId = String.valueOf(product.id());
        when(getProductUseCase.getAllProducts()).thenReturn(List.of(product));

        mockMvc.perform(get("/v1/api/products"))
                .andExpect(status().isOk())
                .andExpect(openApi().isValid(CONTRACT))
                .andExpect(jsonPath("$[0].id").value(expectedId))
                .andExpect(jsonPath("$[0].name").value("Test Product"));
    }
}
