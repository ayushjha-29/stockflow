package com.stockflow.stockflow.service;

import com.stockflow.stockflow.dto.request.SupplierRequestDTO;
import com.stockflow.stockflow.dto.response.SupplierPageResponseDTO;
import com.stockflow.stockflow.dto.response.SupplierResponseDTO;
import com.stockflow.stockflow.entity.Supplier;
import com.stockflow.stockflow.exception.ResourceConflictException;
import com.stockflow.stockflow.exception.ResourceNotFoundException;
import com.stockflow.stockflow.mapper.SupplierMapper;
import com.stockflow.stockflow.repository.SupplierRepository;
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
public class SupplierService {

    private final SupplierRepository supplierRepository;
    private final SupplierMapper supplierMapper;

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "id",
            "name",
            "email"
    );

    @Transactional
    public SupplierResponseDTO createSupplier(SupplierRequestDTO requestDTO) {

        String supplierName = requestDTO.getName().trim();
        String email = requestDTO.getEmail().trim();

        if (supplierRepository.existsByEmailIgnoreCase(email)) {
            throw new ResourceConflictException("Supplier with this email already exists");
        }

        requestDTO.setName(supplierName);
        requestDTO.setEmail(email);

        Supplier supplier = supplierMapper.toEntity(requestDTO);
        Supplier savedSupplier = supplierRepository.save(supplier);

        return supplierMapper.toResponseDTO(savedSupplier);
    }

    @Transactional(readOnly = true)
    public SupplierResponseDTO getSupplierById(Long id) {

        Supplier supplier = supplierRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found"));

        return supplierMapper.toResponseDTO(supplier);
    }

    @Transactional
    public SupplierResponseDTO updateSupplier(Long id, SupplierRequestDTO requestDTO) {

        Supplier supplier = supplierRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found"));

        String supplierName = requestDTO.getName().trim();
        String email = requestDTO.getEmail().trim();

        if (supplierRepository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new ResourceConflictException("Another supplier with this email already exists");
        }

        requestDTO.setName(supplierName);
        requestDTO.setEmail(email);

        supplierMapper.updateEntity(requestDTO, supplier);

        return supplierMapper.toResponseDTO(supplier);
    }

    @Transactional
    public void deleteSupplier(Long id) {

        Supplier supplier = supplierRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found"));

        if (!supplier.getProducts().isEmpty()) {
            throw new ResourceConflictException(
                    "Cannot delete supplier because products are assigned to it"
            );
        }

        supplierRepository.delete(supplier);
    }

    @Transactional(readOnly = true)
    public SupplierPageResponseDTO getAllSuppliers(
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

        Page<Supplier> supplierPage = supplierRepository.findAll(pageable);

        List<SupplierResponseDTO> suppliers = new ArrayList<>();

        for (Supplier supplier : supplierPage.getContent()) {
            suppliers.add(supplierMapper.toResponseDTO(supplier));
        }

        return new SupplierPageResponseDTO(
                suppliers,
                supplierPage.getNumber(),
                supplierPage.getSize(),
                supplierPage.getTotalElements(),
                supplierPage.getTotalPages(),
                supplierPage.hasNext(),
                supplierPage.hasPrevious()
        );
    }
}