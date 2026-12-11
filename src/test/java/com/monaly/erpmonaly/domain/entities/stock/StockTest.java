package com.monaly.erpmonaly.domain.entities.stock;

import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StockTest {
    private static final OffsetDateTime CREATED_AT = OffsetDateTime.parse("2026-01-01T00:00:00Z");

    @Test
    void startsWithZeroBalanceAndAddsEntryQuantity() {
        Stock stock = stock(0);

        stock.calculateNewStock("entry", 8);

        assertEquals(8, stock.getQuantity());
        assertNotEquals(CREATED_AT, stock.getUpdatedAt());
    }

    @Test
    void subtractsExitQuantityWithoutAllowingNegativeBalance() {
        Stock stock = stock(10);

        stock.calculateNewStock("exit", 4);

        assertEquals(6, stock.getQuantity());
    }

    @Test
    void allowsExitOfEntireBalance() {
        Stock stock = stock(5);

        stock.calculateNewStock("exit", 5);

        assertEquals(0, stock.getQuantity());
    }

    @Test
    void rejectsExitGreaterThanBalanceWithoutChangingBalance() {
        Stock stock = stock(4);
        OffsetDateTime previousUpdate = stock.getUpdatedAt();

        assertThrows(IllegalStateException.class, () -> stock.calculateNewStock("exit", 5));

        assertEquals(4, stock.getQuantity());
        assertEquals(previousUpdate, stock.getUpdatedAt());
    }

    @Test
    void adjustmentSetsAbsoluteBalanceAndAllowsZero() {
        Stock stock = stock(8);

        stock.calculateNewStock("adjustment", 3);
        assertEquals(3, stock.getQuantity());

        stock.calculateNewStock("adjustment", 0);
        assertEquals(0, stock.getQuantity());
    }

    @Test
    void rejectsNullOrUnsupportedMovementType() {
        Stock stock = stock(3);

        assertThrows(IllegalArgumentException.class, () -> stock.calculateNewStock(null, 1));
        assertThrows(IllegalArgumentException.class, () -> stock.calculateNewStock("unknown", 1));

        assertEquals(3, stock.getQuantity());
    }

    @Test
    void rejectsNonPositiveEntryAndExitQuantities() {
        Stock stock = stock(3);

        for (String type : new String[]{"entry", "exit"}) {
            for (int quantity : new int[]{0, -1}) {
                assertThrows(IllegalArgumentException.class, () -> stock.calculateNewStock(type, quantity));
            }
        }

        assertEquals(3, stock.getQuantity());
    }

    @Test
    void rejectsNegativeAdjustmentQuantity() {
        Stock stock = stock(3);

        assertThrows(IllegalArgumentException.class, () -> stock.calculateNewStock("adjustment", -1));

        assertEquals(3, stock.getQuantity());
    }

    private Stock stock(int quantity) {
        return new Stock(
                UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), quantity, 0,
                CREATED_AT, CREATED_AT, null
        );
    }
}
