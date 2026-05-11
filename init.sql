CREATE TABLE IF NOT EXISTS price_ticks (
    id          BIGSERIAL PRIMARY KEY,
    symbol      VARCHAR(20)    NOT NULL,
    price       NUMERIC(18, 8) NOT NULL,
    change_pct  NUMERIC(8, 4),
    received_at TIMESTAMPTZ    NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_ticks_symbol_time
    ON price_ticks (symbol, received_at DESC);