package com.jota.crypto_monitor.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

@Getter
public class PriceEventDTO {

    private final String symbol;
    private final BigDecimal price;
    private final BigDecimal variation;
    private final Instant receivedAt;

    @JsonCreator
    public PriceEventDTO(
            @JsonProperty("s") String symbol,
            @JsonProperty("c") BigDecimal price,
            @JsonProperty("P") BigDecimal variation,
            @JsonProperty("E") Instant receivedAt) {
        this.symbol = symbol;
        this.price = price;
        this.variation = variation;
        this.receivedAt = receivedAt;

    }

}