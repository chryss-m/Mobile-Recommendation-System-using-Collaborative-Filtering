package com.app.reco.reco_be.repo.projection;

import java.time.OffsetDateTime;
import java.util.UUID;

//alias projection for near place query in PlaceRepository
//it is used to return only the needed fields from the native query
public interface NearPlaceProjection {

    UUID getId();

    String getName();

    Double getLat();

    Double getLon();

    String getAddress();

    String[] getTags();

    String getSource();

    OffsetDateTime getValidUntil();

    Double getDistanceM();

    Double getRating();

    String getOpeningHours();
}
