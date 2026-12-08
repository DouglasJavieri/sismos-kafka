package com.example.sismo.consumer;

import com.example.sismo.event.EarthquakeEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class EarthquakeConsumer {
    private static final Logger log = LoggerFactory.getLogger(EarthquakeConsumer.class);

    @KafkaListener(topics = "${sismos.topic}")
    public void consumir(EarthquakeEvent e) {
        log.info("SISMO CONSUMIDO | mag={} | {} | lat={} lon={} prof={}km | id={}",
                e.magnitude(), e.place(), e.latitude(), e.longitude(), e.depthKm(), e.id());
    }
}
