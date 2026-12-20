package com.stockflow.stockflow.service;

import com.stockflow.stockflow.dto.request.CategoryRequestDTO;
import com.stockflow.stockflow.dto.response.CategoryResponseDTO;
import com.stockflow.stockflow.entity.Category;
import com.stockflow.stockflow.exception.ResourceConflictException;
import com.stockflow.stockflow.exception.ResourceNotFoundException;
import com.stockflow.stockflow.mapper.CategoryMapper;
import com.stockflow.stockflow.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    @Transactional
    public CategoryResponseDTO createCategory(CategoryRequestDTO requestDTO){

        String categoryName = requestDTO.getName().trim();

        if(categoryRepository.existsByNameIgnoreCase(categoryName)){
            throw new ResourceConflictException("Category with this name already exists");
        }

        Category category = categoryMapper.toEntity(requestDTO);
        Category savedCategory = categoryRepository.save(category);

        return categoryMapper.toResponseDTO(savedCategory);
    }

    @Transactional(readOnly = true)
    public List<CategoryResponseDTO> getAllCategories(){

        List<Category> categoryList = categoryRepository.findAll();
        List<CategoryResponseDTO> responseDTOList = new ArrayList<>();

        for(Category category : categoryList){
            responseDTOList.add(categoryMapper.toResponseDTO(category));
        }

        return responseDTOList;
    }

    @Transactional(readOnly = true)
    public CategoryResponseDTO getCategoryById(Long id){

        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        return categoryMapper.toResponseDTO(category);
    }

    @Transactional
    public CategoryResponseDTO updateCategory(Long id , CategoryRequestDTO requestDTO){
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        String categoryName = requestDTO.getName().trim();

        if(categoryRepository.existsByNameIgnoreCaseAndIdNot(categoryName , id)){
            throw new ResourceConflictException("Another category with this name already exists");
        }

        categoryMapper.updateEntity(requestDTO , category);

        return categoryMapper.toResponseDTO(category);
    }

    @Transactional
    public void deleteCategory(Long id){

        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        if(!category.getProducts().isEmpty()){
            throw new ResourceConflictException("Cannot delete category because products are assigned to it");
        }

        categoryRepository.delete(category);
    }
}