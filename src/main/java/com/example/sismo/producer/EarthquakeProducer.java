package com.example.sismo.producer;

import com.example.sismo.event.EarthquakeEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class EarthquakeProducer {
    private static final Logger log = LoggerFactory.getLogger(EarthquakeProducer.class);
    private final KafkaTemplate<String, EarthquakeEvent> kafkaTemplate;
    private final String topic;

    public EarthquakeProducer(KafkaTemplate<String, EarthquakeEvent> kafkaTemplate,
                              @Value("${sismos.topic}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    public void publish(EarthquakeEvent evento) {
        kafkaTemplate.send(topic, evento.id(), evento)
                .whenComplete((resultado, excepcion) -> {
                    if (excepcion != null) {
                        log.error("Error enviando sismo id={}", evento.id(), excepcion);
                    } else {
                        log.info("Sismo publicado: topic={}, partition={}, offset={}, key={}",
                                resultado.getRecordMetadata().topic(),
                                resultado.getRecordMetadata().partition(),
                                resultado.getRecordMetadata().offset(),
                                evento.id());
                    }
                });
    }
}
