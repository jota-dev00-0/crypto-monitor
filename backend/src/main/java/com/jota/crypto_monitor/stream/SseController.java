package com.jota.crypto_monitor.stream;

import com.jota.crypto_monitor.model.PriceEventDTO;
import com.jota.crypto_monitor.model.PriceUpdateResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@RestController
@RequestMapping("/prices")
public class SseController {

    private final List<SseEmitter> emitters = new CopyOnWriteArrayList<>();

    @GetMapping("/stream")
    public SseEmitter streamPrices(){

        SseEmitter sseEmitter = new SseEmitter(Long.MAX_VALUE);

        emitters.add(sseEmitter);

        sseEmitter.onCompletion(() -> emitters.remove(sseEmitter));
        sseEmitter.onTimeout(() -> emitters.remove(sseEmitter));
        sseEmitter.onError((e) -> emitters.remove(sseEmitter));


        return sseEmitter;
    }

    public void sendToClients(PriceEventDTO event) {

        List<SseEmitter> deadEmitters = new ArrayList<>();

        emitters.forEach(emitter -> {

            try {

                emitter.send(
                        SseEmitter.event()
                                .name("price-update")
                            .data(new PriceUpdateResponse(
                                event.getSymbol(),
                                event.getPrice(),
                                event.getVariation(),
                                event.getReceivedAt()
                            ))
                );

            } catch (Exception e) {
                deadEmitters.add(emitter);
            }
        });

        emitters.removeAll(deadEmitters);
    }
}
