package com.stockflow.stockflow.controller;

import com.stockflow.stockflow.dto.request.StockMovementRequestDTO;
import com.stockflow.stockflow.dto.response.StockMovementResponseDTO;
import com.stockflow.stockflow.service.StockMovementService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stock-movements")
@RequiredArgsConstructor
public class StockMovementController {

    private final StockMovementService stockMovementService;

    @PostMapping
    public ResponseEntity<StockMovementResponseDTO> recordStockMovement(
            @Valid @RequestBody StockMovementRequestDTO requestDTO) {

        StockMovementResponseDTO responseDTO =
                stockMovementService.recordStockMovement(requestDTO);

        return ResponseEntity.status(201).body(responseDTO);
    }

    @GetMapping
    public ResponseEntity<List<StockMovementResponseDTO>> getAllStockMovements() {

        List<StockMovementResponseDTO> responseList =
                stockMovementService.getAllStockMovements();

        return ResponseEntity.ok(responseList);
    }

    @GetMapping("/product/{productId}")
    public ResponseEntity<List<StockMovementResponseDTO>> getStockMovementsByProductId(
            @PathVariable Long productId) {

        List<StockMovementResponseDTO> responseList =
                stockMovementService.getStockMovementsByProductId(productId);

        return ResponseEntity.ok(responseList);
    }
}