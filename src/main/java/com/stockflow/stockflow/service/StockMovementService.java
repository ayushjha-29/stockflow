package com.stockflow.stockflow.service;

import com.stockflow.stockflow.dto.request.StockMovementRequestDTO;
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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StockMovementService {

    private final StockMovementRepository stockMovementRepository;
    private final ProductRepository productRepository;
    private final StockMovementMapper stockMovementMapper;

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
    public List<StockMovementResponseDTO> getAllStockMovements() {

        List<StockMovement> movements =
                stockMovementRepository.findAllByOrderByMovementDateDesc();

        List<StockMovementResponseDTO> responseList = new ArrayList<>();

        for (StockMovement movement : movements) {
            responseList.add(stockMovementMapper.toResponseDTO(movement));
        }

        return responseList;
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
}