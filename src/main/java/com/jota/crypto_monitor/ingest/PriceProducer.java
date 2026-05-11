package com.jota.crypto_monitor.ingest;

import com.jota.crypto_monitor.model.PriceEventDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;



@Component
@RequiredArgsConstructor
@Slf4j
public class PriceProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${spring.kafka.bootstrap-servers:localhost:9092}")
    private String bootstrapAdress;


    public void send(PriceEventDTO event){
        kafkaTemplate.send("price-updates", event.getSymbol(), event);
        log.info("Tick publicado: {} - {}", event.getSymbol(), event.getPrice());
    }
}
