package com.app.reco.reco_be.dto;

import java.time.OffsetDateTime;
import java.util.List;

//Record representing a single recommendation item Place/Event
public record RecommendationItem(
        String id,
        ResultType type,          //PLACE or EVENT
        String name,
        double lat,
        double lon,
        long distance_m,          //distance from user in meters
        List<String> tags,
        double score,             //recommendation score
        OffsetDateTime valid_until, //validity timestamp
        String source,            //"geoapify", "ticketmaster", or "db"
        Meta meta,
        String address,

        //start/end times for events, null for places
        OffsetDateTime starts_at,
        OffsetDateTime ends_at
) {
    //record for additional metadata.
    public static record Meta(
            Double rating,
            String opening_hours
    ) {}
}