package com.monaly.erpmonaly.domain.enums;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StockLevelStatusTest {
    @Test
    void classifiesBalanceRelativeToConfiguredMinimum() {
        assertEquals(StockLevelStatus.BELOW_LIMIT, StockLevelStatus.fromQuantity(4, 5));
        assertEquals(StockLevelStatus.AT_LIMIT, StockLevelStatus.fromQuantity(5, 5));
        assertEquals(StockLevelStatus.ABOVE_LIMIT, StockLevelStatus.fromQuantity(6, 5));
    }

    @Test
    void treatsZeroAsConfiguredMinimumAndNullAsUnconfigured() {
        assertEquals(StockLevelStatus.AT_LIMIT, StockLevelStatus.fromQuantity(0, 0));
        assertEquals(StockLevelStatus.ABOVE_LIMIT, StockLevelStatus.fromQuantity(1, 0));
        assertEquals(StockLevelStatus.NO_MINIMUM_CONFIGURED, StockLevelStatus.fromQuantity(0, null));
    }
}
