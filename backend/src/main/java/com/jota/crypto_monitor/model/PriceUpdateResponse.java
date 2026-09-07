package com.jota.crypto_monitor.model;

import java.math.BigDecimal;
import java.time.Instant;

public record PriceUpdateResponse(
        String symbol,
        BigDecimal price,
        BigDecimal variation,
        Instant receivedAt
) {
}