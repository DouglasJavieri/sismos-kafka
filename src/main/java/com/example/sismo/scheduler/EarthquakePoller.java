package com.example.sismo.scheduler;

import com.example.sismo.client.UsgsFeedClient;
import com.example.sismo.event.EarthquakeEvent;
import com.example.sismo.producer.EarthquakeProducer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class EarthquakePoller {
    private static final Logger log = LoggerFactory.getLogger(EarthquakePoller.class);

    private final UsgsFeedClient client;
    private final EarthquakeProducer producer;
    private final Map<String, Long> vistos = new HashMap<>(); // id -> updated

    public EarthquakePoller(UsgsFeedClient client, EarthquakeProducer producer) {
        this.client = client;
        this.producer = producer;
    }

    @Scheduled(fixedDelayString = "${usgs.poll-interval-ms}")
    public void consultar() {
        try {
            List<EarthquakeEvent> eventos = client.fetch();
            int nuevos = 0;
            for (EarthquakeEvent e : eventos) {
                Long anterior = vistos.get(e.id());
                if (anterior == null || e.updated() > anterior) {
                    producer.publish(e);
                    vistos.put(e.id(), e.updated());
                    nuevos++;
                }
            }
            // Evita crecimiento infinito: solo recordamos lo que sigue en el feed
            Set<String> idsActuales = eventos.stream().map(EarthquakeEvent::id).collect(Collectors.toSet());
            vistos.keySet().retainAll(idsActuales);
            log.info("Feed USGS consultado: {} sismos, {} nuevos/actualizados", eventos.size(), nuevos);
        } catch (Exception ex) {
            // Un fallo de red no debe matar el scheduler: se reintenta en el próximo ciclo
            log.error("No se pudo consultar el feed USGS", ex);
        }
    }
}
