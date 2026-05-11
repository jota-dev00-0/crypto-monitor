package com.jota.crypto_monitor.stream;

import com.jota.crypto_monitor.model.PriceTick;
import com.jota.crypto_monitor.repository.PriceTickRepository;
import org.apache.kafka.common.serialization.StringDeserializer;
import com.jota.crypto_monitor.model.PriceEventDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.support.serializer.JacksonJsonDeserializer;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;


@Slf4j
@RequiredArgsConstructor
@Component
public class PriceConsumer {

    @Autowired
    private final SseController sseController;

    @Autowired
    private final PriceTickRepository tickRepository;

    @Value("${spring.kafka.bootstrap-servers:localhost:9092}")
    private String bootstrapAdress;

    @Bean
    public ConsumerFactory<String, PriceEventDTO> consumerFactory (){
        Map<String, Object> props = new HashMap<>();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapAdress);
        props.put(ConsumerConfig.GROUP_ID_CONFIG, "price-consumer");
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG,
                StringDeserializer.class);
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG,
                JacksonJsonDeserializer.class);
        props.put(JacksonJsonDeserializer.TRUSTED_PACKAGES,
                "com.jota.crypto_monitor.model");
        props.put(JacksonJsonDeserializer.VALUE_DEFAULT_TYPE,
                "com.jota.crypto_monitor.model.PriceEventDTO");

        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "latest");

        return new DefaultKafkaConsumerFactory<>(props);
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, PriceEventDTO> kafkaListenerContainerFactory(){
        ConcurrentKafkaListenerContainerFactory<String, PriceEventDTO> factory =
                new ConcurrentKafkaListenerContainerFactory<>();

        factory.setConsumerFactory(consumerFactory());
        return factory;
    }

    @KafkaListener(topics = "price-updates", groupId = "price-consumer")
    public void consume(PriceEventDTO eventDTO){
        log.info("Tick recebido: {} - {}", eventDTO.getSymbol(), eventDTO.getPrice());

        PriceTick priceTick = new PriceTick();
        priceTick.setSymbol(eventDTO.getSymbol());
        priceTick.setPrice((eventDTO.getPrice()));
        priceTick.setChangePct(eventDTO.getVariation());
        priceTick.setReceivedAt(eventDTO.getReceivedAt());

        tickRepository.save(priceTick);
        sseController.sendToClients(eventDTO);
    }

}
