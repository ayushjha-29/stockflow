package com.stockflow.stockflow.mapper;

import com.stockflow.stockflow.dto.request.SupplierRequestDTO;
import com.stockflow.stockflow.dto.response.SupplierResponseDTO;
import com.stockflow.stockflow.entity.Supplier;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface SupplierMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "products", ignore = true)
    Supplier toEntity(SupplierRequestDTO requestDTO);

    SupplierResponseDTO toResponseDTO(Supplier supplier);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "products", ignore = true)
    void updateEntity(SupplierRequestDTO requestDTO, @MappingTarget Supplier supplier);
}