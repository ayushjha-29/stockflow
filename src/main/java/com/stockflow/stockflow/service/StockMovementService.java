package com.stockflow.stockflow.service;

import com.stockflow.stockflow.dto.request.StockMovementRequestDTO;
import com.stockflow.stockflow.dto.response.StockMovementPageResponseDTO;
import com.stockflow.stockflow.dto.response.StockMovementResponseDTO;
import com.stockflow.stockflow.enums.MovementType;
import com.stockflow.stockflow.entity.Product;
import com.stockflow.stockflow.entity.StockMovement;
import com.stockflow.stockflow.exception.ResourceConflictException;
import com.stockflow.stockflow.exception.ResourceNotFoundException;
import com.stockflow.stockflow.mapper.StockMovementMapper;
import com.stockflow.stockflow.repository.ProductRepository;
import com.stockflow.stockflow.repository.StockMovementRepository;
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
public class StockMovementService {

    private final StockMovementRepository stockMovementRepository;
    private final ProductRepository productRepository;
    private final StockMovementMapper stockMovementMapper;

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "id",
            "quantity",
            "movementDate",
            "movementType"
    );

    @Transactional
    public StockMovementResponseDTO recordStockMovement(StockMovementRequestDTO requestDTO) {

        Product product = productRepository.findById(requestDTO.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

        Integer movementQuantity = requestDTO.getQuantity();

        if (movementQuantity == null || movementQuantity <= 0) {
            throw new ResourceConflictException("Movement quantity must be greater than zero");
        }

        if (requestDTO.getMovementType() == MovementType.STOCK_IN) {
            product.setQuantity(product.getQuantity() + movementQuantity);
        } else if (requestDTO.getMovementType() == MovementType.STOCK_OUT) {

            if (product.getQuantity() < movementQuantity) {
                throw new ResourceConflictException("Insufficient stock available");
            }

            product.setQuantity(product.getQuantity() - movementQuantity);

        } else {
            throw new ResourceConflictException("Invalid movement type");
        }

        StockMovement stockMovement = stockMovementMapper.toEntity(requestDTO);
        stockMovement.setProduct(product);

        StockMovement savedMovement = stockMovementRepository.save(stockMovement);

        return stockMovementMapper.toResponseDTO(savedMovement);
    }

    @Transactional(readOnly = true)
    public List<StockMovementResponseDTO> getStockMovementsByProductId(Long productId) {

        if (!productRepository.existsById(productId)) {
            throw new ResourceNotFoundException("Product not found");
        }

        List<StockMovement> movements =
                stockMovementRepository.findByProductIdOrderByMovementDateDesc(productId);

        List<StockMovementResponseDTO> responseList = new ArrayList<>();

        for (StockMovement movement : movements) {
            responseList.add(stockMovementMapper.toResponseDTO(movement));
        }

        return responseList;
    }

    @Transactional(readOnly = true)
    public StockMovementPageResponseDTO getAllStockMovements(
            int page, int size, String sortBy, String direction) {

        validatePaginationAndSorting(page, size, sortBy, direction);

        Pageable pageable = createPageable(page, size, sortBy, direction);

        Page<StockMovement> movementPage = stockMovementRepository.findAll(pageable);

        List<StockMovementResponseDTO> movements = new ArrayList<>();

        for (StockMovement movement : movementPage.getContent()) {
            movements.add(stockMovementMapper.toResponseDTO(movement));
        }

        return new StockMovementPageResponseDTO(
                movements,
                movementPage.getNumber(),
                movementPage.getSize(),
                movementPage.getTotalElements(),
                movementPage.getTotalPages(),
                movementPage.hasNext(),
                movementPage.hasPrevious()
        );
    }

    private void validatePaginationAndSorting(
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
    }

    private Pageable createPageable(int page, int size, String sortBy, String direction) {

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        return PageRequest.of(page, size, sort);
    }
}