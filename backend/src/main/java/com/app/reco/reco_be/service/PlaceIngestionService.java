package com.app.reco.reco_be.service;

import com.app.reco.reco_be.entity.PlaceEntity;
import com.app.reco.reco_be.repo.PlaceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;


//service for ingesting place data from various sources into the database
@Service
public class PlaceIngestionService {

    //used to log warnings and info messages
    private static final Logger log = LoggerFactory.getLogger(PlaceIngestionService.class);

    private final PlaceRepository placeRepository;

    public PlaceIngestionService(PlaceRepository placeRepository) {
        this.placeRepository = placeRepository;
    }

    public record PlacePayload(
            String name,
            Double lat,
            Double lon,
            String address,
            String[] tags,
            String source,
            String sourceId,
            String sourceUrl,
            OffsetDateTime validUntil,
            Map<String, Object> meta
    ) {}


    @Transactional
    public void ingest(List<PlacePayload> payloads) {
        OffsetDateTime now = OffsetDateTime.now();

        for (PlacePayload p : payloads) {

            //no name -> do not try to ingest in the database (cannot be null)
            if (p.name() == null || p.name().isBlank()) {
                log.warn("Skipping place without name from source={} sourceId={}",
                        p.source(), p.sourceId());
                continue;
            }
            upsertPlaceFromPayload(p, now);
        }
    }

    //used for upserting a place from a PlacePayload
    private PlaceEntity upsertPlaceFromPayload(PlacePayload p, OffsetDateTime now) {

        //try to find existing place by source and sourceId or create new
        PlaceEntity place = placeRepository
                .findBySourceAndSourceId(p.source(), p.sourceId())
                .orElseGet(PlaceEntity::new);

        place.setSource(p.source());
        place.setSourceId(p.sourceId());
        place.setName(p.name());
        place.setLat(p.lat());
        place.setLon(p.lon());
        place.setAddress(p.address());
        place.setTags(p.tags());
        place.setSourceUrl(p.sourceUrl());
        place.setValidUntil(p.validUntil());
        place.setMeta(p.meta());
        place.setLastSeenAt(now);

        return placeRepository.save(place);
    }
}
