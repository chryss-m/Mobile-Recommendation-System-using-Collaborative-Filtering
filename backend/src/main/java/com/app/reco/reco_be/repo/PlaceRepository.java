package com.app.reco.reco_be.repo;

import com.app.reco.reco_be.entity.PlaceEntity;
import com.app.reco.reco_be.repo.projection.NearPlaceProjection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PlaceRepository extends JpaRepository<PlaceEntity, UUID> {

    //used to find place by source and sourceId for upsert operations
    Optional<PlaceEntity> findBySourceAndSourceId(String source, String sourceId);

    //used to find all valid places (not expired)
    List<PlaceEntity> findByValidUntilIsNullOrValidUntilAfter(OffsetDateTime now);


    //find places near a given lat/lon within an optional radius in meters
    @Query(value = """
        SELECT
            p.id                AS id,
            p.name              AS name,
            p.lat               AS lat,
            p.lon               AS lon,
            p.address           AS address,
            p.tags              AS tags,
            p.source            AS source,
            p.valid_until       AS validUntil,
            -- approximate distance σε μέτρα
            (
                6371000 * acos(
                    cos(radians(:lat)) * cos(radians(p.lat)) * cos(radians(p.lon) - radians(:lon))
                    + sin(radians(:lat)) * sin(radians(p.lat))
                )
            )                   AS distanceM,
            (p.meta->>'rating')::double precision         AS rating,
            (p.meta->>'opening_hours')                    AS openingHours
        FROM public.place p
        WHERE p.lat IS NOT NULL
          AND p.lon IS NOT NULL
          AND (p.valid_until IS NULL OR p.valid_until > now())       //added 2024-05-30 to filter out expired places (to be checked)
          AND (:radiusMeters IS NULL OR
               (
                6371000 * acos(
                    cos(radians(:lat)) * cos(radians(p.lat)) * cos(radians(p.lon) - radians(:lon))
                    + sin(radians(:lat)) * sin(radians(p.lat))
                )
               ) <= :radiusMeters)
        ORDER BY distanceM
        LIMIT :limit
        """, nativeQuery = true)

    List<NearPlaceProjection> findNear(
            @Param("lat") double lat,
            @Param("lon") double lon,
            @Param("radiusMeters") Integer radiusMeters,
            @Param("limit") int limit
    );


    //find places near a given lat/lon within an optional radius in meters that contain all specified tags
    @Query(value = """
    SELECT
        p.id                AS id,
        p.name              AS name,
        p.lat               AS lat,
        p.lon               AS lon,
        p.address           AS address,
        p.tags              AS tags,
        p.source            AS source,
        p.valid_until       AS validUntil,
        (
            6371000 * acos(
                cos(radians(:lat)) * cos(radians(p.lat)) * cos(radians(p.lon) - radians(:lon))
                + sin(radians(:lat)) * sin(radians(p.lat))
            )
        )                   AS distanceM,
        (p.meta->>'rating')::double precision         AS rating,
        (p.meta->>'opening_hours')                    AS openingHours
    FROM public.place p
    WHERE p.lat IS NOT NULL
      AND p.lon IS NOT NULL
      AND p.tags @> CAST(:tags AS text[])
      AND (:radiusMeters IS NULL OR
           (
            6371000 * acos(
                cos(radians(:lat)) * cos(radians(p.lat)) * cos(radians(p.lon) - radians(:lon))
                + sin(radians(:lat)) * sin(radians(p.lat))
            )
           ) <= :radiusMeters)
    ORDER BY distanceM
    LIMIT :limit
    """, nativeQuery = true)

    List<NearPlaceProjection> findNearWithAllTags(
            @Param("lat") double lat,
            @Param("lon") double lon,
            @Param("radiusMeters") Integer radiusMeters,
            @Param("tags") String[] tags,
            @Param("limit") int limit
    );


}

