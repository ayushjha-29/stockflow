package com.stockflow.stockflow.dto.request;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProductRequestDTO {

    private String name;
    private String description;
    private String sku;
    private BigDecimal sellingPrice;
    private BigDecimal costPrice;
    private Integer minStockLevel;
    private Long categoryId;
    private Long supplierId;
}