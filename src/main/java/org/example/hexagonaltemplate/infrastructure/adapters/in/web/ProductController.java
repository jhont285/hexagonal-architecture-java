package org.example.hexagonaltemplate.infrastructure.adapters.in.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.example.hexagonaltemplate.domain.exception.ProductNotFoundException;
import org.example.hexagonaltemplate.domain.model.Product;
import org.example.hexagonaltemplate.domain.ports.in.CreateProductUseCase;
import org.example.hexagonaltemplate.domain.ports.in.GetProductUseCase;
import org.example.hexagonaltemplate.infrastructure.adapters.in.web.dto.ProductRequest;
import org.example.hexagonaltemplate.infrastructure.adapters.in.web.dto.ProductResponse;
import org.example.hexagonaltemplate.infrastructure.adapters.in.web.mapper.ProductMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/products")
@Tag(name = "Products", description = "Operations related to products")
public class ProductController {

    private final CreateProductUseCase createProductUseCase;
    private final GetProductUseCase getProductUseCase;
    private final ProductMapper productMapper;

    public ProductController(
            CreateProductUseCase createProductUseCase,
            GetProductUseCase getProductUseCase,
            ProductMapper productMapper) {
        this.createProductUseCase = createProductUseCase;
        this.getProductUseCase = getProductUseCase;
        this.productMapper = productMapper;
    }

    @PostMapping
    @Operation(summary = "Create a new product")
    @ApiResponse(responseCode = "201", description = "Product created successfully")
    public ResponseEntity<ProductResponse> createProduct(@Valid @RequestBody ProductRequest productRequest) {
        Product product = productMapper.toDomain(productRequest);
        Product createdProduct = createProductUseCase.createProduct(product);
        return new ResponseEntity<>(productMapper.toResponse(createdProduct), HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get product by ID")
    @ApiResponse(
            responseCode = "200",
            description = "Product found",
            content = @Content(schema = @Schema(implementation = ProductResponse.class)))
    @ApiResponse(
            responseCode = "404",
            description = "Product not found",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<ProductResponse> getProductById(@PathVariable Long id) {
        return getProductUseCase
                .getProduct(id)
                .map(product -> new ResponseEntity<>(productMapper.toResponse(product), HttpStatus.OK))
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    @GetMapping
    @Operation(summary = "Get all products")
    public ResponseEntity<List<ProductResponse>> getAllProducts() {
        List<ProductResponse> products = getProductUseCase.getAllProducts().stream()
                .map(productMapper::toResponse)
                .toList();
        return new ResponseEntity<>(products, HttpStatus.OK);
    }
}
