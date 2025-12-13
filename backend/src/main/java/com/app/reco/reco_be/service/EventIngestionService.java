package com.app.reco.reco_be.service;

import com.app.reco.reco_be.entity.EventEntity;
import com.app.reco.reco_be.repo.EventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

//used to ingest events from ticketmaster to the database
@Service
public class EventIngestionService {

    private static final Logger log = LoggerFactory.getLogger(EventIngestionService.class);
    private final EventRepository eventRepository;

    public EventIngestionService(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    public record EventPayload(
            String name,
            Double lat,
            Double lon,
            String address,
            String[] tags,
            String source,
            String sourceId,
            String sourceUrl,
            OffsetDateTime startsAt,
            OffsetDateTime endsAt,
            OffsetDateTime validUntil,
            Map<String, Object> meta
    ) {}


    @Transactional
    public void ingest(List<EventPayload> payloads) {
        OffsetDateTime now = OffsetDateTime.now();

        for (EventIngestionService.EventPayload p : payloads) {

            //no name -> do not try to ingest in the database (cannot be null)
            if (p.name() == null || p.name().isBlank()) {
                log.warn("Skipping event without name from source={} sourceId={}",
                        p.source(), p.sourceId());
                continue;
            }
            upsertEventFromPayload(p,now);
        }
    }


    //upsert event from payload
    private EventEntity upsertEventFromPayload(EventPayload p, OffsetDateTime now) {

        //search for existing event by source and sourceId or create new
        EventEntity event = eventRepository
                .findBySourceAndSourceId(p.source(), p.sourceId())
                .orElseGet(EventEntity::new);

        event.setSource(p.source());
        event.setSourceId(p.sourceId());
        event.setName(p.name());
        event.setLat(p.lat());
        event.setLon(p.lon());
        event.setAddress(p.address());
        event.setTags(p.tags());
        event.setSourceUrl(p.sourceUrl());
        event.setStartsAt(p.startsAt());
        event.setEndsAt(p.endsAt());
        event.setValidUntil(p.validUntil());
        event.setMeta(p.meta());
        event.setLastSeenAt(now);

        return eventRepository.save(event);
    }
}
