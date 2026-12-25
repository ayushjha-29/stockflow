package com.stockflow.stockflow.service;

import com.stockflow.stockflow.dto.request.CategoryRequestDTO;
import com.stockflow.stockflow.dto.response.CategoryPageResponseDTO;
import com.stockflow.stockflow.dto.response.CategoryResponseDTO;
import com.stockflow.stockflow.entity.Category;
import com.stockflow.stockflow.exception.ResourceConflictException;
import com.stockflow.stockflow.exception.ResourceNotFoundException;
import com.stockflow.stockflow.mapper.CategoryMapper;
import com.stockflow.stockflow.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "id",
            "name"
    );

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

    @Transactional(readOnly = true)
    public CategoryPageResponseDTO getAllCategories(
            int page, int size, String sortBy, String direction) {

        if (page < 0) {
            throw new IllegalArgumentException("Page number cannot be negative");
        }

        if (size <= 0) {
            throw new IllegalArgumentException("Page size must be greater than zero");
        }

        if (size > 100) {
            throw new IllegalArgumentException("Page size cannot exceed 100");
        }

        if (sortBy == null || !ALLOWED_SORT_FIELDS.contains(sortBy)) {
            throw new IllegalArgumentException("Invalid sorting field");
        }

        if (direction == null ||
                (!direction.equalsIgnoreCase("asc") &&
                        !direction.equalsIgnoreCase("desc"))) {
            throw new IllegalArgumentException("Direction must be either asc or desc");
        }

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Category> categoryPage = categoryRepository.findAll(pageable);

        List<CategoryResponseDTO> categories = new ArrayList<>();

        for (Category category : categoryPage.getContent()) {
            categories.add(categoryMapper.toResponseDTO(category));
        }

        return new CategoryPageResponseDTO(
                categories,
                categoryPage.getNumber(),
                categoryPage.getSize(),
                categoryPage.getTotalElements(),
                categoryPage.getTotalPages(),
                categoryPage.hasNext(),
                categoryPage.hasPrevious()
        );
    }
}