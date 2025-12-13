package com.app.reco.reco_be;

import com.app.reco.reco_be.dto.RecommendationItem;
import com.app.reco.reco_be.dto.ResultType;
import com.app.reco.reco_be.util.SimpleScoringUtil;
import org.junit.jupiter.api.Test;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Set;
import static org.assertj.core.api.Assertions.assertThat;


class SimpleScoringUtilTest {

    @Test
    void score_test1() {
        Set<String> target = Set.of("outdoors", "coffee");

        RecommendationItem itemStrong = item(
                "1",
                1000L,
                List.of("outdoors", "coffee")
        );

        RecommendationItem itemWeak = item(
                "2",
                1000L,
                List.of("outdoors")
        );

        double sStrong = SimpleScoringUtil.score(itemStrong, target);
        double sWeak   = SimpleScoringUtil.score(itemWeak, target);

        System.out.println("Overlap scores: strong=" + sStrong + ", weak=" + sWeak);

        assertThat(sStrong).isGreaterThan(sWeak);
    }

    @Test
    void score_test2() {
        Set<String> target = Set.of("outdoors");

        RecommendationItem near = item(
                "near",
                1000L, // 1 km
                List.of("outdoors")
        );

        RecommendationItem far = item(
                "far",
                10000L, // 10 km
                List.of("outdoors")
        );

        double sNear = SimpleScoringUtil.score(near, target);
        double sFar  = SimpleScoringUtil.score(far, target);

        //score should be higher for near item
        System.out.println("Distance scores: near=" + sNear + ", far=" + sFar);

        assertThat(sNear).isGreaterThan(sFar);
    }

    @Test
    void score_test3() {
        Set<String> target = Set.of("music");

        OffsetDateTime now = OffsetDateTime.now();

        //score higher the event that is starting sooner
        RecommendationItem soon = itemWithTime(
                "soon",
                0L,
                List.of("music"),
                now.plusHours(2)
        );

        RecommendationItem later = itemWithTime(
                "later",
                0L,
                List.of("music"),
                now.plusHours(48)
        );

        double sSoon  = SimpleScoringUtil.score(soon, target);
        double sLater = SimpleScoringUtil.score(later, target);

        System.out.println("Time scores: soon=" + sSoon + ", later=" + sLater);

        assertThat(sSoon).isGreaterThan(sLater);
    }

    @Test
    void scoreAll_test4() {
        Set<String> target = Set.of("outdoors", "coffee");

        RecommendationItem best = item(
                "best",
                1000L,
                List.of("outdoors", "coffee")
        );
        RecommendationItem medium = item(
                "medium",
                2000L,
                List.of("outdoors")
        );
        RecommendationItem worst = item(
                "worst",
                5000L,
                List.of("indoor", "museum")
        );

        List<RecommendationItem> scored = SimpleScoringUtil.scoreAll(
                List.of(best, medium, worst),
                target
        );

        System.out.println("scoreAll order (id -> score): " +
                scored.stream().map(it -> it.id() + " -> " + it.score()).toList()
        );

        assertThat(scored).hasSize(3);

        assertThat(scored.get(0).id()).isEqualTo("best");
        assertThat(scored.get(1).id()).isEqualTo("medium");
        assertThat(scored.get(2).id()).isEqualTo("worst");

        assertThat(scored.get(0).score()).isGreaterThan(scored.get(1).score());
        assertThat(scored.get(1).score()).isGreaterThan(scored.get(2).score());
    }


    private static RecommendationItem item(String id, long distanceMeters, List<String> tags) {
        return new RecommendationItem(
                id,
                ResultType.PLACE,
                "Name-" + id,
                0.0,
                0.0,
                distanceMeters,
                tags,
                0.0,
                null,
                "test",
                new RecommendationItem.Meta(null, null),
                "Some Address",
                null,
                null
        );
    }

    private static RecommendationItem itemWithTime(
            String id,
            long distanceMeters,
            List<String> tags,
            OffsetDateTime startsAt
    ) {
        return new RecommendationItem(
                id,
                ResultType.EVENT,
                "Event-" + id,
                0.0,
                0.0,
                distanceMeters,
                tags,
                0.0,
                null,
                "test",
                new RecommendationItem.Meta(null, null),
                "Some Address",
                startsAt,
                null
        );
    }
}
