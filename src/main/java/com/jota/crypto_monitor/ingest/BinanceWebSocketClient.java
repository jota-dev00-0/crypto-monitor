package com.jota.crypto_monitor.ingest;


import com.jota.crypto_monitor.model.PriceEventDTO;
import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.Message;
import org.springframework.messaging.simp.stomp.ConnectionLostException;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.Instant;

@Component
public class BinanceWebSocketClient extends WebSocketClient {

    @Autowired
    private PriceProducer priceProducer;

    @Autowired
    private final ObjectMapper mapper;

    public BinanceWebSocketClient() {
        super(URI.create("wss://stream.binance.com:9443/stream?streams=btcusdt@ticker"));
        this.priceProducer = priceProducer;
        this.mapper = new ObjectMapper();
    }

    @Override
    public void onOpen(ServerHandshake handshakedata) {
        System.out.println("Conexao Estabelicida " + handshakedata.getHttpStatusMessage()) ;
    }

    @Override
    public void onMessage(String message) {
        JsonNode root = mapper.readTree(message);
        JsonNode data = root.get("data");

        PriceEventDTO event = new PriceEventDTO(
                data.get("s").asString(),
                new BigDecimal(data.get("c").asString()),
                new BigDecimal(data.get("P").asString()),
                Instant.now()
        );

        priceProducer.send(event);
    }

    @Override
    public void onClose(int code, String reason, boolean remote) {
        reconnect();
    }

    @Override
    public void onError(Exception ex) {
        throw new ConnectionLostException("Conexao com web socket perdida");
    }
}
