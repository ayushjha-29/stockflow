package com.stockflow.stockflow.dto.response;

import com.stockflow.stockflow.enums.MovementType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class StockMovementResponseDTO {

    private Long id;
    private String productName;
    private String sku;
    private MovementType movementType;
    private Integer quantity;
    private String reason;
    private LocalDateTime movementDate;
}