package com.app.reco.reco_be.ticketmaster;

import com.app.reco.reco_be.dto.RecommendationItem;
import com.app.reco.reco_be.service.EventIngestionService;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/ticketmaster")
public class TicketmasterController {

    private final TicketmasterClient client;
    private final EventIngestionService eventIngestionService;

    public TicketmasterController(TicketmasterClient client,
                                  EventIngestionService eventIngestionService) {
        this.client = client;
        this.eventIngestionService = eventIngestionService;
    }


    @GetMapping("/events")
    public JsonNode events(
            @RequestParam(required = false) Double lat,
            @RequestParam(required = false) Double lon,
            @RequestParam(required = false) Integer radiusKm,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String segment,
            @RequestParam(required = false) String genre,
            @RequestParam(required = false) String subGenre,
            @RequestParam(required = false) String startDateTime,
            @RequestParam(required = false) String endDateTime,
            @RequestParam(required = false) Integer limit
    ) {
        return client.fetchEvents(lat, lon, radiusKm, keyword, segment, genre, subGenre, startDateTime, endDateTime, limit);
    }

    @GetMapping("/preview")
    public List<RecommendationItem> preview(
            @RequestParam(required = false) Double lat,
            @RequestParam(required = false) Double lon,
            @RequestParam(required = false) Integer radiusKm,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String segment,
            @RequestParam(required = false) String genre,
            @RequestParam(required = false) String subGenre,
            @RequestParam(required = false) String startDateTime,
            @RequestParam(required = false) String endDateTime,
            @RequestParam(required = false) Integer limit,
            @RequestParam(defaultValue = "false") boolean save
    ) {
        var raw = client.fetchEvents(lat, lon, radiusKm, keyword, segment, genre, subGenre, startDateTime, endDateTime, limit);

        var items = TicketmasterEventParser.toRecommendationItems(raw, lat, lon);

        if (save) {
            var payloads = items.stream().map(it -> {
                String[] tags = (it.tags() != null) ? it.tags().toArray(String[]::new) : new String[0];

                String rawId = it.id();
                String sourceId = (rawId != null && rawId.startsWith("ticketmaster:"))
                        ? rawId.substring("ticketmaster:".length())
                        : rawId;

                Map<String, Object> meta = new LinkedHashMap<>();

                return new EventIngestionService.EventPayload(
                        it.name(),
                        it.lat(),
                        it.lon(),
                        it.address(),
                        tags,
                        it.source(),
                        sourceId,
                        null,
                        it.starts_at(),
                        it.ends_at(),
                        it.valid_until(),
                        meta
                );
            }).toList();

            eventIngestionService.ingest(payloads);
        }

        return items;
    }

    @GetMapping("/status")
    public String status() {
        return "Ticketmaster service is up";
    }
}

