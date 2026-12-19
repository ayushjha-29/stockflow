package com.stockflow.stockflow.mapper;

import com.stockflow.stockflow.dto.request.StockMovementRequestDTO;
import com.stockflow.stockflow.dto.response.StockMovementResponseDTO;
import com.stockflow.stockflow.entity.StockMovement;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface StockMovementMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "product", ignore = true)
    @Mapping(target = "movementDate", ignore = true)
    StockMovement toEntity(StockMovementRequestDTO requestDTO);

    @Mapping(target = "productName", source = "product.name")
    @Mapping(target = "sku", source = "product.sku")
    StockMovementResponseDTO toResponseDTO(StockMovement stockMovement);
}