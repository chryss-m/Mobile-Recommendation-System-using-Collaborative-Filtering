package com.app.reco.reco_be.repo.projection;

import java.time.OffsetDateTime;
import java.util.UUID;

//alias projection for near event query in EventRepository
//it is used to return only the needed fields from the native query
public interface NearEventProjection {

    UUID getId();

    String getName();

    Double getLat();

    Double getLon();

    String getAddress();

    String[] getTags();

    String getSource();

    OffsetDateTime getStartsAt();

    OffsetDateTime getEndsAt();

    Double getDistanceM();      // alias: distanceM
}
