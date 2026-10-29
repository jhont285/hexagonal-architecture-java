package org.example.hexagonaltemplate.domain.mapper;

import java.util.UUID;
import org.example.hexagonaltemplate.domain.command.CreateProductCommand;
import org.example.hexagonaltemplate.domain.model.Product;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(imports = UUID.class)
public interface DomainProductMapper {
    DomainProductMapper INSTANCE = Mappers.getMapper(DomainProductMapper.class);

    @Mapping(target = "id", expression = "java(UUID.randomUUID())")
    Product toDomain(CreateProductCommand product);
}
