package com.app.reco.reco_be.repo;

import com.app.reco.reco_be.entity.EventEntity;
import com.app.reco.reco_be.repo.projection.NearEventProjection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EventRepository extends JpaRepository<EventEntity, UUID> {

    //find by source and sourceId
    Optional<EventEntity> findBySourceAndSourceId(String source, String sourceId);

    //find all events that are still valid
    List<EventEntity> findByValidUntilIsNullOrValidUntilAfter(OffsetDateTime now);

    //query to find near events that are still valid
    @Query(value = """
        SELECT
            e.id                AS id,
            e.name              AS name,
            e.lat               AS lat,
            e.lon               AS lon,
            e.address           AS address,
            e.tags              AS tags,
            e.source            AS source,
            e.starts_at         AS startsAt,
            e.ends_at           AS endsAt,
            (
                6371000 * acos(
                    cos(radians(:lat)) * cos(radians(e.lat)) * cos(radians(e.lon) - radians(:lon))
                    + sin(radians(:lat)) * sin(radians(e.lat))
                )
            )                   AS distanceM
        FROM public.event e
        WHERE e.lat IS NOT NULL
          AND e.lon IS NOT NULL
          AND (e.valid_until IS NULL OR e.valid_until > now())
          AND (:radiusMeters IS NULL OR
               (
                6371000 * acos(
                    cos(radians(:lat)) * cos(radians(e.lat)) * cos(radians(e.lon) - radians(:lon))
                    + sin(radians(:lat)) * sin(radians(e.lat))
                )
               ) <= :radiusMeters)
        ORDER BY distanceM
        LIMIT :limit
        """, nativeQuery = true)
    List<NearEventProjection> findFreshNear(
            @Param("lat") double lat,
            @Param("lon") double lon,
            @Param("radiusMeters") Integer radiusMeters,
            @Param("limit") int limit
    );


    //return events near a location that have all the specified tags
    @Query(value = """
    SELECT
        e.id                AS id,
        e.name              AS name,
        e.lat               AS lat,
        e.lon               AS lon,
        e.address           AS address,
        e.tags              AS tags,
        e.source            AS source,
        e.starts_at         AS startsAt,
        e.ends_at           AS endsAt,
        (
            6371000 * acos(
                cos(radians(:lat)) * cos(radians(e.lat)) * cos(radians(e.lon) - radians(:lon))
                + sin(radians(:lat)) * sin(radians(e.lat))
            )
        )                   AS distanceM
    FROM public.event e
    WHERE e.lat IS NOT NULL
      AND e.lon IS NOT NULL
      AND (e.valid_until IS NULL OR e.valid_until > now())
      AND e.tags @> CAST(:tags AS text[])
      AND (:radiusMeters IS NULL OR
           (
            6371000 * acos(
                cos(radians(:lat)) * cos(radians(e.lat)) * cos(radians(e.lon) - radians(:lon))
                + sin(radians(:lat)) * sin(radians(e.lat))
            )
           ) <= :radiusMeters)
    ORDER BY distanceM
    LIMIT :limit
    """, nativeQuery = true)
    List<NearEventProjection> findFreshNearWithAllTags(
            @Param("lat") double lat,
            @Param("lon") double lon,
            @Param("radiusMeters") Integer radiusMeters,
            @Param("tags") String[] tags,
            @Param("limit") int limit
    );
}
