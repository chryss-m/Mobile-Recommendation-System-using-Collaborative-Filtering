package com.app.reco.reco_be.controller;

import com.app.reco.reco_be.dto.*;
import com.app.reco.reco_be.logic.TargetTags;
import com.app.reco.reco_be.mapper.GeoapifyOutboundMapper;
import com.app.reco.reco_be.mapper.TicketmasterOutboundMapper;
import com.app.reco.reco_be.geoapify.GeoapifyClient;
import com.app.reco.reco_be.geoapify.GeoapifyPlaceParser;
import com.app.reco.reco_be.geoapify.GeoapifyProperties;
import com.app.reco.reco_be.ticketmaster.TicketmasterClient;
import com.app.reco.reco_be.ticketmaster.TicketmasterEventParser;
import com.app.reco.reco_be.service.PlaceIngestionService;
import com.app.reco.reco_be.service.EventIngestionService;
import com.app.reco.reco_be.service.RecommendationService;
import com.app.reco.reco_be.service.RecommendationService.Candidate;
import com.app.reco.reco_be.service.DbCandidateProvider;
import com.app.reco.reco_be.entity.AppUserEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import java.time.OffsetDateTime;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@RestController
@RequestMapping(path = "/api/reco", produces = MediaType.APPLICATION_JSON_VALUE)
public class RecommendationController {

    private final GeoapifyClient geoapifyClient;
    private final GeoapifyProperties geoProps;
    private final Optional<TicketmasterClient> ticketmasterClient;
    private final Optional<TicketmasterEventParser> ticketmasterParser;
    private final RecommendationService service;

    private final PlaceIngestionService placeIngestionService;
    private final EventIngestionService eventIngestionService;
    private final DbCandidateProvider dbCandidateProvider;

    public RecommendationController(GeoapifyClient geoapifyClient, GeoapifyProperties geoProps,
                                    Optional<TicketmasterClient> ticketmasterClient, Optional<TicketmasterEventParser> ticketmasterParser,
                                    RecommendationService service, PlaceIngestionService placeIngestionService,
                                    EventIngestionService eventIngestionService, DbCandidateProvider dbCandidateProvider) {

        this.geoapifyClient = geoapifyClient;
        this.geoProps = geoProps;
        this.ticketmasterClient = ticketmasterClient;
        this.ticketmasterParser = ticketmasterParser;
        this.service = service;
        this.placeIngestionService = placeIngestionService;
        this.eventIngestionService = eventIngestionService;
        this.dbCandidateProvider = dbCandidateProvider;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public RecommendationResponse recommend(@AuthenticationPrincipal AppUserEntity user, @RequestBody RecommendationRequest req) {

        UUID userId = (user != null) ? user.getId() : null;

        IndoorPolicy policy = req.indoorPolicy();
        Group group = parseGroup(req.group());
        Set<String> targetTags = TargetTags.derive(
                req.attributes() != null ? req.attributes() : TargetTags.defaultAttributes(),
                policy,
                group
        );

        List<String> orderedTargetTags = new ArrayList<>(targetTags);

        int radiusM = (int) Math.round(req.radiusKm() * 1000.0);

        String[] mustHaveTags = orderedTargetTags.isEmpty()
                ? null
                : orderedTargetTags.toArray(new String[0]);

        int limitPerType = 20;

        var dbItems = dbCandidateProvider.fetch(
                req.lat(),
                req.lon(),
                radiusM,
                mustHaveTags,
                limitPerType
        );

        List<Candidate> dbCandidates = dbItems.stream().map(RecommendationController::toCandidate).toList();

        List<String> geoCategories = GeoapifyOutboundMapper.toCategories(
                orderedTargetTags,
                12,
                geoProps.getCategories()
        );

        var placesJson = geoapifyClient.fetchPlaces(
                req.lat(), req.lon(), radiusM, geoCategories, null
        );

        var placeItems = GeoapifyPlaceParser.toRecommendationItems(placesJson, req.lat(), req.lon());

        if (!placeItems.isEmpty()) {
            var placePayloads = placeItems.stream()
                    .map(RecommendationController::toPlacePayload)
                    .toList();
            placeIngestionService.ingest(placePayloads);
        }

        List<Candidate> placeCandidates = placeItems.stream().map(RecommendationController::toCandidate).collect(Collectors.toList());

        List<Candidate> eventCandidates = List.of();
        if (ticketmasterClient.isPresent() && ticketmasterParser.isPresent()) {
            var tmQ = TicketmasterOutboundMapper.toQuery(
                    orderedTargetTags,
                    3,
                    3
            );

            OffsetDateTime now = OffsetDateTime.now();
            OffsetDateTime until = now.plusDays(14);
            String startIso = now.toInstant().toString();
            String endIso   = until.toInstant().toString();

            String keyword  = pickFirst((List<String>) tmQ.keywords());
            String segment  = tmQ.segment();
            String genre    = pickFirst((List<String>) tmQ.genres());
            String subGenre = null;

            var eventsJson = ticketmasterClient.get().fetchEvents(
                    req.lat(),
                    req.lon(),
                    (int) Math.round(req.radiusKm()),
                    keyword,
                    segment,
                    genre,
                    subGenre,
                    startIso,
                    endIso,
                    50
            );

            var eventItems = ticketmasterParser.get().toRecommendationItems(eventsJson, req.lat(), req.lon());

            if (!eventItems.isEmpty()) {
                var eventPayloads = eventItems.stream()
                        .map(RecommendationController::toEventPayload)
                        .toList();
                eventIngestionService.ingest(eventPayloads);
            }

            eventCandidates = eventItems.stream().map(RecommendationController::toCandidate).collect(Collectors.toList());
        }

        List<Candidate> candidates = Stream.of(
                        dbCandidates.stream(),
                        placeCandidates.stream(),
                        eventCandidates.stream()
                )
                .flatMap(s -> s)
                .collect(Collectors.toList());

        return service.recommend(req, targetTags, candidates, userId);
    }


    private static Group parseGroup(String group) {
        if (group == null || group.isBlank()){
            return null;
        }

        try {
            return Group.valueOf(group.trim().toUpperCase(Locale.ROOT));
        }
        catch (IllegalArgumentException ex) {
            return null;
        }
    }

    private static String pickFirst(List<String> list) {
        return (list == null || list.isEmpty()) ? null : list.get(0);
    }

    private static RecommendationService.Candidate toCandidate(RecommendationItem it) {
        Candidate c = new Candidate();
        c.id = it.id();
        c.type = it.type();
        c.name = it.name();
        c.lat = it.lat();
        c.lon = it.lon();
        c.validUntil = it.valid_until();
        c.source = it.source();
        c.rating = (it.meta() != null) ? it.meta().rating() : null;
        c.openingHours = (it.meta() != null) ? it.meta().opening_hours() : null;
        c.address = it.address();
        c.startsAt = it.starts_at();
        c.endsAt = it.ends_at();

        Map<String, Double> tagWeights = new LinkedHashMap<>();
        if (it.tags() != null) {
            for (String t : it.tags()) {
                tagWeights.put(t, 1.0);
            }
        }

        c.tags = tagWeights;
        return c;
    }

    private static PlaceIngestionService.PlacePayload toPlacePayload(RecommendationItem it) {
        String rawId = it.id();
        String sourceId = (rawId != null && rawId.startsWith("geoapify:"))
                ? rawId.substring("geoapify:".length())
                : rawId;

        String[] tags = (it.tags() != null) ? it.tags().toArray(String[]::new) : new String[0];

        var meta = new LinkedHashMap<String, Object>();
        if (it.meta() != null) {
            if (it.meta().opening_hours() != null) {
                meta.put("opening_hours", it.meta().opening_hours());
            }

            if (it.meta().rating() != null)  {
                meta.put("rating", it.meta().rating());
            }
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
    }

    private static EventIngestionService.EventPayload toEventPayload(RecommendationItem it) {
        String rawId = it.id();
        String sourceId = (rawId != null && rawId.startsWith("ticketmaster:"))
                ? rawId.substring("ticketmaster:".length())
                : rawId;

        String[] tags = (it.tags() != null) ? it.tags().toArray(String[]::new) : new String[0];

        Map<String, Object> meta = new LinkedHashMap<>();
        if (it.meta() != null) {
            if (it.meta().opening_hours() != null) {
                meta.put("opening_hours", it.meta().opening_hours());
            }

            if (it.meta().rating() != null) {
                meta.put("rating", it.meta().rating());
            }
        }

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
    }
}
