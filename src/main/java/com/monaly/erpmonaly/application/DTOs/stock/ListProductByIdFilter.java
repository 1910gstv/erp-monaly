package com.monaly.erpmonaly.application.DTOs.stock;

import java.time.OffsetDateTime;

public record ListProductByIdFilter(
        String type,
        OffsetDateTime initialDate,
        OffsetDateTime finalDate,
        int page,
        int size
) {
    public ListProductByIdFilter {
        if (initialDate != null && finalDate != null && initialDate.isAfter(finalDate)) {
            throw new IllegalArgumentException("initialDate não pode ser posterior a finalDate");
        }
    }
}
