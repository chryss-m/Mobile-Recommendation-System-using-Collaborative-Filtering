package com.app.reco.reco_be.service;

import com.app.reco.reco_be.dto.RecommendationItem;
import com.app.reco.reco_be.dto.ResultType;
import com.app.reco.reco_be.repo.EventRepository;
import com.app.reco.reco_be.repo.PlaceRepository;
import com.app.reco.reco_be.repo.projection.NearEventProjection;
import com.app.reco.reco_be.repo.projection.NearPlaceProjection;
import org.springframework.stereotype.Component;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Component
public class DbCandidateProvider {

    private final PlaceRepository placeRepo;
    private final EventRepository eventRepo;

    public DbCandidateProvider(PlaceRepository placeRepo, EventRepository eventRepo) {
        this.placeRepo = placeRepo;
        this.eventRepo = eventRepo;
    }


    public List<RecommendationItem> fetch(
            double lat,
            double lon,
            Integer radiusMeters,
            String[] mustHaveTags,
            int limitPerType) {

        List<RecommendationItem> out = new ArrayList<>();

        Integer radius;
        if(radiusMeters != null && radiusMeters > 0){
            radius = radiusMeters;
        }
        else {
            radius = null;
        }

        int limit = (limitPerType > 0) ? limitPerType : 50;

        String[] tags;
        if(mustHaveTags==null || mustHaveTags.length==0){
            tags = null;
        }
        else {
            tags = mustHaveTags;
        }


        //place from database
        List<NearPlaceProjection> places;
        if(tags == null) {
            places = placeRepo.findNear(lat, lon, radius, limit);
        }
        else {
            places = placeRepo.findNearWithAllTags(lat, lon, radius, tags, limit);
        }

        for (var p : places) {

            long distM = p.getDistanceM() == null ? 0L : Math.round(p.getDistanceM());

            List<String> itemTags;
            if(p.getTags() == null) {
                itemTags = List.of();
            }
            else {
                itemTags = List.of(p.getTags());
            }

            Double rating = p.getRating();
            String openingHours = p.getOpeningHours();
            String address = p.getAddress();
            String source = p.getSource() == null ? "db" : p.getSource();

            OffsetDateTime validUntil = p.getValidUntil() != null
                    ? p.getValidUntil()
                    : OffsetDateTime.now().plusDays(7);

            out.add(new RecommendationItem(
                    "db:place:" + p.getId(),
                    ResultType.PLACE,
                    p.getName(),
                    p.getLat(),
                    p.getLon(),
                    distM,
                    itemTags,
                    0.0,
                    validUntil,
                    source,
                    new RecommendationItem.Meta(
                            rating,
                            openingHours
                    ),
                    address,
                    null,
                    null
            ));
        }

        //event from database
        List<NearEventProjection> events;
        if(tags == null){
            events = eventRepo.findFreshNear(lat, lon, radius, limit);
        }
        else{
            events = eventRepo.findFreshNearWithAllTags(lat, lon, radius, tags, limit);
        }

        for (var e : events) {
            long distM = e.getDistanceM() == null ? 0L : Math.round(e.getDistanceM());
            List<String> itemTags;
            if(e.getTags() == null){
                itemTags = List.of();
            }
            else {
                itemTags=List.of(e.getTags());
            }

            String source = e.getSource() == null ? "db" : e.getSource();
            OffsetDateTime validUntil = e.getEndsAt() != null
                    ? e.getEndsAt()
                    : OffsetDateTime.now().plusHours(12);

            out.add(new RecommendationItem(
                    "db:event:" + e.getId(),
                    ResultType.EVENT,
                    e.getName(),
                    e.getLat(),
                    e.getLon(),
                    distM,
                    itemTags,
                    0.0,
                    validUntil,
                    source,
                    new RecommendationItem.Meta(
                            null, // rating
                            null  // opening_hours
                    ),
                    e.getAddress(),
                    e.getStartsAt(),
                    e.getEndsAt()
            ));
        }

        return out;
    }
}
