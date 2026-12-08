package com.example.sismo.client;

import com.example.sismo.event.EarthquakeEvent;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.List;

@Component
public class UsgsFeedClient {
    private final RestClient restClient = RestClient.create();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final String feedUrl;

    public UsgsFeedClient(@Value("${usgs.feed-url}") String feedUrl) {
        this.feedUrl = feedUrl;
    }

    public List<EarthquakeEvent> fetch() {
        String body = restClient.get().uri(feedUrl).retrieve().body(String.class);
        JsonNode features = objectMapper.readTree(body).path("features");

        List<EarthquakeEvent> eventos = new ArrayList<>();
        for (JsonNode f : features) {
            JsonNode p = f.path("properties");
            JsonNode c = f.path("geometry").path("coordinates");
            eventos.add(new EarthquakeEvent(
                    f.path("id").asString(),
                    p.path("mag").isNull() ? null : p.path("mag").asDouble(),
                    p.path("place").asString(null),
                    p.path("title").asString(null),
                    p.path("type").asString(null),
                    p.path("time").asLong(),
                    p.path("updated").asLong(),
                    c.path(0).asDouble(),
                    c.path(1).asDouble(),
                    c.path(2).asDouble(),
                    p.path("url").asString(null)));
        }
        return eventos;
    }
}
