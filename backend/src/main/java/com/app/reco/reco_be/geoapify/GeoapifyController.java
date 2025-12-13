package com.app.reco.reco_be.geoapify;

import com.app.reco.reco_be.dto.RecommendationItem;
import com.app.reco.reco_be.service.PlaceIngestionService;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/geoapify")
public class GeoapifyController {

    private final GeoapifyClient client;
    private final PlaceIngestionService placeIngestionService;

    public GeoapifyController(GeoapifyClient client, PlaceIngestionService placeIngestionService) {
        this.client = client;
        this.placeIngestionService = placeIngestionService;
    }


    @GetMapping("/places")
    public JsonNode places(
            @RequestParam double lat,
            @RequestParam double lon,
            @RequestParam(defaultValue = "1500") int radiusM,
            @RequestParam(required = false) List<String> categories,
            @RequestParam(required = false) Integer limit) {

        return client.fetchPlaces(lat, lon, radiusM, categories, limit);
    }


    @GetMapping("/preview")
    public List<RecommendationItem> preview(
            @RequestParam double lat,
            @RequestParam double lon,
            @RequestParam(defaultValue = "1500") int radiusM,
            @RequestParam(required = false) List<String> categories,
            @RequestParam(required = false) Integer limit,
            @RequestParam(defaultValue = "false") boolean save) {

        var raw = client.fetchPlaces(lat, lon, radiusM, categories, limit);

        var items = GeoapifyPlaceParser.toRecommendationItems(raw, lat, lon);

        if (save) {

            var payloads = items.stream().map(it -> {

                String[] tags;
                if (it.tags() != null) {
                    tags = it.tags().toArray(String[]::new);
                }
                else {
                    tags = new String[0];
                }

                String rawId = it.id();
                String sourceId = (rawId != null && rawId.startsWith("geoapify:")) ? rawId.substring("geoapify:".length()) : rawId;

                var meta = new LinkedHashMap<String, Object>();
                if (it.meta() != null) {

                    if (it.meta().opening_hours() != null)
                        meta.put("opening_hours", it.meta().opening_hours());

                    if (it.meta().rating() != null)
                        meta.put("rating", it.meta().rating());
                }

                return new PlaceIngestionService.PlacePayload(
                        it.name(),
                        it.lat(),
                        it.lon(),
                        it.address(),
                        tags,
                        it.source(),
                        sourceId,
                        null,
                        it.valid_until(),
                        meta
                );
            }).toList();

            placeIngestionService.ingest(payloads);
        }

        return items;
    }

    @GetMapping("/status")
    public String status() {
        return "Geoapify service is up";
    }
}