package com.jota.crypto_monitor.model;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;


@Entity
@Table(name = "price_ticks")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class PriceTick {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column
    private String symbol;

    @Column
    private BigDecimal price;

    @Column(name = "change_pct")
    private BigDecimal changePct;

    @Column(name = "received_at")  
    private Instant receivedAt;
}
