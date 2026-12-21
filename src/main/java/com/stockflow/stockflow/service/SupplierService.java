package com.stockflow.stockflow.service;

import com.stockflow.stockflow.dto.request.SupplierRequestDTO;
import com.stockflow.stockflow.dto.response.SupplierResponseDTO;
import com.stockflow.stockflow.entity.Supplier;
import com.stockflow.stockflow.exception.ResourceConflictException;
import com.stockflow.stockflow.exception.ResourceNotFoundException;
import com.stockflow.stockflow.mapper.SupplierMapper;
import com.stockflow.stockflow.repository.SupplierRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SupplierService {

    private final SupplierRepository supplierRepository;
    private final SupplierMapper supplierMapper;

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
    public List<SupplierResponseDTO> getAllSuppliers() {

        List<Supplier> suppliers = supplierRepository.findAll();
        List<SupplierResponseDTO> responseList = new ArrayList<>();

        for (Supplier supplier : suppliers) {
            responseList.add(supplierMapper.toResponseDTO(supplier));
        }

        return responseList;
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
}