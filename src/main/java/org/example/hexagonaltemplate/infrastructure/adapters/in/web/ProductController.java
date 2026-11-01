package org.example.hexagonaltemplate.infrastructure.adapters.in.web;

import static org.example.hexagonaltemplate.infrastructure.adapters.in.web.error.ErrorResponsesOpenApiAdapter.BAD_REQUEST;
import static org.example.hexagonaltemplate.infrastructure.adapters.in.web.error.ErrorResponsesOpenApiAdapter.NOT_FOUND;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.example.hexagonaltemplate.domain.command.CreateProductCommand;
import org.example.hexagonaltemplate.domain.model.Product;
import org.example.hexagonaltemplate.domain.ports.in.CreateProductUseCase;
import org.example.hexagonaltemplate.domain.ports.in.GetProductUseCase;
import org.example.hexagonaltemplate.infrastructure.adapters.in.web.dto.ProductRequest;
import org.example.hexagonaltemplate.infrastructure.adapters.in.web.dto.ProductResponse;
import org.example.hexagonaltemplate.infrastructure.adapters.in.web.mapper.InfraProductMapper;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("v1/api/products")
@Tag(name = "Products", description = "Operations related to products")
public class ProductController {
    private final CreateProductUseCase createProductUseCase;
    private final GetProductUseCase getProductUseCase;
    private final InfraProductMapper infraProductMapper;

    @PostMapping
    @Operation(summary = "Create a new product")
    @ApiResponse(responseCode = "201", description = "Product created successfully")
    @ApiResponse(responseCode = "400", ref = BAD_REQUEST)
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponse createProduct(@Valid @RequestBody ProductRequest productRequest) {
        CreateProductCommand command = infraProductMapper.toCommand(productRequest);
        Product createdProduct = createProductUseCase.createProduct(command);
        return infraProductMapper.toResponse(createdProduct);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get product by ID")
    @ApiResponse(
            responseCode = "200",
            description = "Product found",
            content = @Content(schema = @Schema(implementation = ProductResponse.class)))
    @ApiResponse(responseCode = "404", ref = NOT_FOUND)
    public ProductResponse getProductById(@PathVariable UUID id) {
        Product product = getProductUseCase.getProduct(id);
        return infraProductMapper.toResponse(product);
    }

    @GetMapping
    @Operation(summary = "Get all products")
    public List<ProductResponse> getAllProducts() {
        return getProductUseCase.getAllProducts().stream()
                .map(infraProductMapper::toResponse)
                .toList();
    }
}
