ALTER TABLE stock_movements
    ADD CONSTRAINT chk_stock_movement_quantity_by_type
        CHECK (
            (type IN ('entry', 'exit') AND quantity > 0)
                OR
            (type = 'adjustment' AND quantity >= 0)
            );