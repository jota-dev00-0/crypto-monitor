package com.jota.crypto_monitor.repository;

import com.jota.crypto_monitor.model.PriceTick;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PriceTickRepository extends JpaRepository<PriceTick, Long> {
}
