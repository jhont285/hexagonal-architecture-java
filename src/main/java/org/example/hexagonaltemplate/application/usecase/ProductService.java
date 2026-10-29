package org.example.hexagonaltemplate.application.usecase;

import java.util.List;
import java.util.UUID;
import org.example.hexagonaltemplate.domain.command.CreateProductCommand;
import org.example.hexagonaltemplate.domain.exception.ErrorCode;
import org.example.hexagonaltemplate.domain.exception.ExceptionFactory;
import org.example.hexagonaltemplate.domain.mapper.DomainProductMapper;
import org.example.hexagonaltemplate.domain.model.Product;
import org.example.hexagonaltemplate.domain.ports.in.CreateProductUseCase;
import org.example.hexagonaltemplate.domain.ports.in.GetProductUseCase;
import org.example.hexagonaltemplate.domain.ports.out.ProductRepository;

public class ProductService implements CreateProductUseCase, GetProductUseCase {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public Product createProduct(CreateProductCommand command) {
        Product product = DomainProductMapper.INSTANCE.toDomain(command);
        return productRepository.save(product);
    }

    @Override
    public Product getProduct(UUID id) {
        return productRepository.findById(id).orElseThrow(ExceptionFactory.defer(ErrorCode.PRODUCT_NOT_FOUND, id));
    }

    @Override
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }
}
