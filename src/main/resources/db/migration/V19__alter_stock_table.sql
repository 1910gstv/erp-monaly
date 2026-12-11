ALTER TABLE stock
    ADD COLUMN minimum_quantity INTEGER,
    ADD CONSTRAINT chk_stock_min_quantity_non_negative CHECK(minimum_quantity >= 0);