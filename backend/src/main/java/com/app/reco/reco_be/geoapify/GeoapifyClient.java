package com.app.reco.reco_be.geoapify;

import com.fasterxml.jackson.databind.JsonNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;
import java.net.URI;
import java.util.List;

@Component
public class GeoapifyClient {

    private static final Logger log = LoggerFactory.getLogger(GeoapifyClient.class);

    private final GeoapifyProperties props;
    private final RestClient http;

    public GeoapifyClient(GeoapifyProperties props) {
        this.props = props;
        this.http = RestClient.builder().build();
    }

    public JsonNode fetchPlaces(double lat, double lon, int radiusM, List<String> cats, Integer limit) {

        String categories;

        if(cats == null || cats.isEmpty()) {
            categories = String.join(",", props.getCategories());
        }
        else {
            categories = String.join(",", cats);
        }

        int lim;

        if(limit != null && limit > 0) {
            lim = limit;
        }
        else if(props.getLimit() != null) {
            lim = props.getLimit();
        }
        else {
            lim = 20;
        }


        String lang = props.getLang() != null ? props.getLang() : "en";

        String filter = String.format("circle:%s,%s,%d", lon, lat, radiusM);

        URI uri = UriComponentsBuilder
                .fromHttpUrl(props.getBaseUrl())
                .queryParam("categories", categories)
                .queryParam("filter", filter)
                .queryParam("limit", lim)
                .queryParam("lang", lang)
                .queryParam("apiKey", props.getApiKey())
                .build(true)
                .toUri();

        log.info("Geoapify GET {}", uri);

        return http.get()
                .uri(uri)
                .retrieve()
                .onStatus(HttpStatusCode::isError, (req, res) -> {
                    String body = res.getBody() != null ? new String(res.getBody().readAllBytes()) : "";
                    log.error("Geoapify error {}: {}", res.getStatusCode(), body);
                })
                .body(JsonNode.class);
    }
}
