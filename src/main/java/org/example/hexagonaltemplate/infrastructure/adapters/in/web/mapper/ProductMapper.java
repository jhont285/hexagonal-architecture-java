package org.example.hexagonaltemplate.infrastructure.adapters.in.web.mapper;

import org.example.hexagonaltemplate.domain.model.Product;
import org.example.hexagonaltemplate.infrastructure.adapters.in.web.dto.ProductRequest;
import org.example.hexagonaltemplate.infrastructure.adapters.in.web.dto.ProductResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ProductMapper {

    @Mapping(target = "id", ignore = true)
    Product toDomain(ProductRequest request);

    ProductResponse toResponse(Product product);
}
