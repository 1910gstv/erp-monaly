ALTER TABLE stock_movements
    ADD COLUMN previous_balance INTEGER NOT NULL DEFAULT 0;