package com.stockflow.stockflow.dto.request;

import com.stockflow.stockflow.enums.MovementType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class StockMovementRequestDTO {

    private Long productId;
    private MovementType movementType;
    private Integer quantity;
    private String reason;
}