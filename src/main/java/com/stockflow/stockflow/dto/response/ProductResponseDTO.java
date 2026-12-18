package com.stockflow.stockflow.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProductResponseDTO {

    private Long id;
    private String name;
    private String description;
    private String sku;
    private BigDecimal sellingPrice;
    private BigDecimal costPrice;
    private Integer quantity;
    private Integer minStockLevel;
    private String categoryName;
    private String supplierName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}