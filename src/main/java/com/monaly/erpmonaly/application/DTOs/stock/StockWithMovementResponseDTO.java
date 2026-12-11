package com.monaly.erpmonaly.application.DTOs.stock;

import java.time.OffsetDateTime;
import java.util.List;

public record StockWithMovementResponseDTO(
        int balance,
        String stockLevelStatus,
        List<MovementItem> movements
) {
    public StockWithMovementResponseDTO {
        movements = (movements != null) ? List.copyOf(movements) : List.of();
    }

    public record MovementItem(
            String type,
            int quantity,
            int previousBalance,
            String reason,
            OffsetDateTime createdAt
    ){}
}
