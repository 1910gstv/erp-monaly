package com.monaly.erpmonaly.application.DTOs.stock;

import java.time.OffsetDateTime;
import java.util.UUID;

public record ListAllStockRequestDTO(
        UUID id,
        UUID companyId,
        UUID productId,
        int quantity,
        String stockLevelStatus,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt,
        OffsetDateTime deletedAt
) {
}
