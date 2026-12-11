package com.monaly.erpmonaly.application.DTOs.stock;

import jakarta.validation.constraints.*;

import java.util.UUID;

public record CreateStockMovementRequest(
        @NotBlank
        @Pattern(regexp = "entry|exit|adjustment")
        String type,
        @NotNull
        @PositiveOrZero
        Integer quantity,
        @PositiveOrZero
        Integer minimumQuantity,
        @NotBlank
        String reason,
        @NotNull
        UUID productId
) {
    @AssertTrue(message = "Entry e exit devem ter quantidade maior que zero.")
    public boolean isQuantityValidForType() {
        if (type == null || quantity == null) {
            return true;
        }

        return switch (type) {
            case "entry", "exit" -> quantity > 0;
            case "adjustment" -> quantity >= 0;
            default -> true;
        };
    }
}
