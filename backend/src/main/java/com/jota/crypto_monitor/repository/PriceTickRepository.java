package com.jota.crypto_monitor.repository;

import com.jota.crypto_monitor.model.PriceTick;
import org.springframework.data.jpa.repository.JpaRepository;

@Repository
public interface PriceTickRepository extends JpaRepository<PriceTick, Long> {
}
