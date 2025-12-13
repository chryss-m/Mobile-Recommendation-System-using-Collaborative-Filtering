package com.app.reco.reco_be.ticketmaster;

import com.fasterxml.jackson.databind.JsonNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;
import java.net.URI;

@Component
public class TicketmasterClient {

    private static final Logger log = LoggerFactory.getLogger(TicketmasterClient.class);

    private final TicketmasterProperties props;
    private final RestClient http;

    public TicketmasterClient(TicketmasterProperties props) {
        this.props = props;
        this.http = RestClient.builder().build();
    }

    public JsonNode fetchEvents(
            Double lat,
            Double lon,
            Integer radiusKm,
            String keyword,
            String segment,
            String genre,
            String subGenre,
            String startDateTimeIso,
            String endDateTimeIso,
            Integer limit) {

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

        UriComponentsBuilder b = UriComponentsBuilder
                .fromHttpUrl(props.getBaseUrl())
                .queryParam("apikey", props.getApiKey())
                .queryParam("lang", lang)
                .queryParam("size", lim);

        if (keyword != null && !keyword.isBlank()) b.queryParam("keyword", keyword);

        if (lat != null && lon != null) {

            b.queryParam("latlong", lat + "," + lon);

            if (radiusKm != null && radiusKm > 0) {
                b.queryParam("radius", radiusKm);
                b.queryParam("unit", "km");
            }
        }


        if (segment != null && !segment.isBlank()) b.queryParam("segmentName", segment);
        if (genre != null && !genre.isBlank()) b.queryParam("genreName", genre);
        if (subGenre != null && !subGenre.isBlank()) b.queryParam("subGenreName", subGenre);
        if (startDateTimeIso != null && !startDateTimeIso.isBlank()) b.queryParam("startDateTime", startDateTimeIso);
        if (endDateTimeIso != null && !endDateTimeIso.isBlank()) b.queryParam("endDateTime", endDateTimeIso);

        URI uri = b.build(true).toUri();

        log.info("Ticketmaster GET {}", uri);

        return http.get()
                .uri(uri)
                .retrieve()
                .onStatus(HttpStatusCode::isError, (req, res) -> {
                    String body = res.getBody() != null ? new String(res.getBody().readAllBytes()) : "";
                    log.error("Ticketmaster error {}: {}", res.getStatusCode(), body);
                })
                .body(JsonNode.class);
    }
}
