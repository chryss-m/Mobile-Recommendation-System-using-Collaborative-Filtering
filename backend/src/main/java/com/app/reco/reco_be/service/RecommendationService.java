package com.app.reco.reco_be.service;

import com.app.reco.reco_be.dto.RecommendationItem;
import com.app.reco.reco_be.dto.RecommendationRequest;
import com.app.reco.reco_be.dto.RecommendationResponse;
import com.app.reco.reco_be.dto.ResultType;
import com.app.reco.reco_be.util.DistanceUtil;
import com.app.reco.reco_be.util.SimpleScoringUtil;
import com.app.reco.reco_be.util.ItemBasedRecommender;
import org.springframework.stereotype.Service;
import java.time.OffsetDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class RecommendationService {

    private final ItemBasedRecommender itemBasedRecommender;

    public RecommendationService(ItemBasedRecommender itemBasedRecommender) {
        this.itemBasedRecommender = itemBasedRecommender;
    }

   //only content-based recommendation
    public RecommendationResponse recommend(RecommendationRequest req,
                                            Set<String> targetTags,
                                            List<Candidate> candidates) {
        return recommend(req, targetTags, candidates, null);
    }


    public RecommendationResponse recommend(RecommendationRequest req, Set<String> targetTags, List<Candidate> candidates, UUID userId) {

        if (candidates == null || candidates.isEmpty()) {
            return new RecommendationResponse(List.of(), toRequestTags(targetTags)
            );
        }

        //Filter by distance
        List<Candidate> inRadius = new ArrayList<>(candidates.size());
        for (Candidate c : candidates) {
            double dKm = DistanceUtil.haversineKm(req.lat(), req.lon(), c.lat, c.lon);
            if (dKm <= req.radiusKm()) {
                c._distanceKm = dKm;
                inRadius.add(c);
            }
        }
        if (inRadius.isEmpty()) {
            return new RecommendationResponse(
                    List.of(),
                    toRequestTags(targetTags)
            );
        }

        //if userId is provided, compute collaborative filtering scores
        Map<UUID, Double> cfScores = Collections.emptyMap();
        if (userId != null) {
            List<UUID> placeCandidateIds = inRadius.stream()
                    .filter(c -> c.type == ResultType.PLACE)
                    .map(c -> tryParseUuid(c.id))
                    .filter(Objects::nonNull)
                    .distinct()
                    .toList();

            if (!placeCandidateIds.isEmpty()) {
                cfScores = itemBasedRecommender.computeScoresForUser(userId, placeCandidateIds);
            }
        }

        //Build RecommendationItems score (content + CF)
        List<RecommendationItem> items = new ArrayList<>(inRadius.size());

        double alpha = 0.7;
        double beta  = 0.3;

        for (Candidate c : inRadius) {
            RecommendationItem tmp = new RecommendationItem(
                    c.id,
                    c.type,
                    c.name,
                    c.lat,
                    c.lon,
                    Math.round(c._distanceKm * 1000.0),
                    toSortedTagList(c.tags),
                    0.0,
                    c.validUntil,
                    c.source,
                    new RecommendationItem.Meta(c.rating, c.openingHours),
                    c.address,
                    c.startsAt,
                    c.endsAt
            );

            double contentScore = SimpleScoringUtil.score(tmp, targetTags);

            double cfScore = 0.0;
            if (userId != null && c.type == ResultType.PLACE) {
                UUID placeId = tryParseUuid(c.id);

                if (placeId != null) {
                    cfScore = cfScores.getOrDefault(placeId, 0.0);
                }
            }

            double finalScore;
            if(userId != null){
                finalScore = alpha * contentScore + beta * cfScore;
            }
            else{
                finalScore = contentScore;
            }

            RecommendationItem item = new RecommendationItem(
                    tmp.id(), tmp.type(), tmp.name(), tmp.lat(), tmp.lon(),
                    tmp.distance_m(), tmp.tags(), finalScore,
                    tmp.valid_until(), tmp.source(), tmp.meta(), tmp.address(),
                    tmp.starts_at(), tmp.ends_at()
            );

            items.add(item);
        }

        //sort
        items.sort(
                Comparator.<RecommendationItem>comparingDouble(RecommendationItem::score).reversed()
                        .thenComparingLong(RecommendationItem::distance_m)
                        .thenComparing(RecommendationItem::name, Comparator.nullsLast(Comparator.naturalOrder()))
        );

        return new RecommendationResponse(items, toRequestTags(targetTags)
        );
    }

    private static List<String> toRequestTags(Set<String> targetTags) {
        if (targetTags == null || targetTags.isEmpty()) return List.of();

        return new ArrayList<>(targetTags);
    }

    private static List<String> toSortedTagList(Map<String, Double> tags) {
        if (tags == null || tags.isEmpty()) return List.of();

        return tags.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed().thenComparing(Map.Entry::getKey))
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }


    private static UUID tryParseUuid(String id) {
        if (id == null) return null;
        try {
            return UUID.fromString(id);
        }
        catch (IllegalArgumentException ex) {
            return null;
        }
    }

    public static class Candidate {
        public String id;
        public ResultType type;
        public String name;
        public double lat;
        public double lon;
        public Map<String, Double> tags;
        public OffsetDateTime validUntil;
        public String source;
        public Double rating;
        public String openingHours;
        public String address;
        public OffsetDateTime startsAt;
        public OffsetDateTime endsAt;

        transient double _distanceKm;
    }
}
