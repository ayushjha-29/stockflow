package com.stockflow.stockflow.mapper;

import com.stockflow.stockflow.dto.request.CategoryRequestDTO;
import com.stockflow.stockflow.dto.response.CategoryResponseDTO;
import com.stockflow.stockflow.entity.Category;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface CategoryMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "products", ignore = true)
    Category toEntity(CategoryRequestDTO requestDTO);

    CategoryResponseDTO toResponseDTO(Category category);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "products", ignore = true)
    void updateEntity(CategoryRequestDTO requestDTO , @MappingTarget Category category);
}