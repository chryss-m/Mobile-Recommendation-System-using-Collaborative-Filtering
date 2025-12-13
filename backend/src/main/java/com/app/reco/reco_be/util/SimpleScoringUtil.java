package com.app.reco.reco_be.util;

import com.app.reco.reco_be.dto.RecommendationItem;
import com.app.reco.reco_be.logic.TagMatcher;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.*;
import java.util.stream.Collectors;

public final class SimpleScoringUtil {
    private SimpleScoringUtil() {}


    private static final double W_OVERLAP  = 0.60;
    private static final double W_DISTANCE = 0.25;
    private static final double W_TIME     = 0.15;


    private static final double K_DISTANCE_KM = 3.0;
    private static final double K_TIME_HOURS  = 48.0;


    public static double score(RecommendationItem it, Set<String> targetTags) {
        return score(it, targetTags, W_OVERLAP, W_DISTANCE, W_TIME, K_DISTANCE_KM, K_TIME_HOURS);
    }

    public static double score(RecommendationItem it,
                               Set<String> targetTags,
                               double wOverlap,
                               double wDistance,
                               double wTime,
                               double kDistanceKm,
                               double kTimeHours) {

        double overlap = TagMatcher.score(it.tags(), targetTags);

        double distFactor = 0.0;
        if (it.distance_m() > 0) {

            double km = it.distance_m() / 1000.0;
            distFactor = DistanceUtil.distanceFactorExp(km, kDistanceKm);
        }

        double timeFactor = 0.0;
        if (it.starts_at() != null) {
            timeFactor = timeProximity(it.starts_at(), kTimeHours);
        }

        double raw = wOverlap * overlap + wDistance * distFactor + wTime * timeFactor;

        return clamp01(raw);
    }

    public static List<RecommendationItem> scoreAll(List<RecommendationItem> items, Set<String> targetTags) {

        if (items == null || items.isEmpty()) return List.of();
        return items.stream()
                .map(it -> withScore(it, score(it, targetTags)))
                .sorted(Comparator.comparingDouble(RecommendationItem::score).reversed())
                .collect(Collectors.toList());
    }

    private static double timeProximity(OffsetDateTime startsAt, double kHours) {
        if (kHours <= 0) return 0.0;

        long hours = Math.max(0, Duration.between(OffsetDateTime.now(), startsAt).toHours());
        return 1.0 / (1.0 + (hours / kHours));
    }

    private static double clamp01(double v) {
        if(v<=0) {
            return 0.0;
        }
        else if(v>=1.0) {
            return 1.0;
        }
        else{
            return v;
        }
    }


    private static RecommendationItem withScore(RecommendationItem it, double score) {
        return new RecommendationItem(
                it.id(), it.type(), it.name(), it.lat(), it.lon(),
                it.distance_m(), it.tags(), score,
                it.valid_until(), it.source(), it.meta(), it.address(),
                it.starts_at(), it.ends_at()
        );
    }
}
