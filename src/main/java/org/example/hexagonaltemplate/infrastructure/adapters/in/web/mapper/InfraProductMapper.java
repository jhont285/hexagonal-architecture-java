package org.example.hexagonaltemplate.infrastructure.adapters.in.web.mapper;

import org.example.hexagonaltemplate.domain.command.CreateProductCommand;
import org.example.hexagonaltemplate.domain.model.Product;
import org.example.hexagonaltemplate.infrastructure.adapters.in.web.dto.ProductRequest;
import org.example.hexagonaltemplate.infrastructure.adapters.in.web.dto.ProductResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface InfraProductMapper {

    CreateProductCommand toCommand(ProductRequest request);

    ProductResponse toResponse(Product product);
}
