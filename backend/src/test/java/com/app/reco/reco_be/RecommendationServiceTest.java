package com.app.reco.reco_be;

import com.app.reco.reco_be.dto.*;
import com.app.reco.reco_be.service.RecommendationService;
import com.app.reco.reco_be.util.ItemBasedRecommender;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.OffsetDateTime;
import java.util.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;



//content based testing + collaborative filtering testing
@ExtendWith(MockitoExtension.class)
class RecommendationServiceTest {

    @Mock
    ItemBasedRecommender itemBasedRecommender;

    //scenario 1-> no userId, pure content based
    @Test
    void recommend_contentOnly_shouldScoreAndSortByTags() {

        RecommendationService service = new RecommendationService(itemBasedRecommender);

        //just a basic request object
        RecommendationRequest req = new RecommendationRequest(
                37.98,
                23.72,
                5.0,
                IndoorPolicy.PREFER_OUTDOOR,
                null,
                "pair"
        );

        //users -> fake target tags
        Set<String> targetTags = Set.of("outdoors", "coffee","snack");


        //c1: outdoors + coffee  → best match
        //c2: μόνο outdoors      → medium match
        //c3: indoor/museum      → worst match
        RecommendationService.Candidate c1 = candidate(
                "place-1",
                ResultType.PLACE,
                "Best Place",
                37.981, 23.721,
                Map.of("outdoors", 1.0, "coffee", 1.0)
        );

        RecommendationService.Candidate c2 = candidate(
                "place-2",
                ResultType.PLACE,
                "Medium Place",
                37.982, 23.722,
                Map.of("outdoors", 1.0)
        );

        RecommendationService.Candidate c3 = candidate(
                "place-3",
                ResultType.PLACE,
                "Worst Place",
                37.990, 23.730,
                Map.of("indoor", 1.0, "museum", 1.0)
        );

        List<RecommendationService.Candidate> candidates = List.of(c1, c2, c3);

        //call the recommend method without userId -->pure content-based, no CF
        RecommendationResponse resp = service.recommend(req, targetTags, candidates);

        List<RecommendationItem> items = resp.items();

        assertThat(items).hasSize(3);

        //id's in order
        List<String> ids = items.stream().map(RecommendationItem::id).toList();
        System.out.println("Content-only items (name -> score): " +
                items.stream()
                        .map(it -> it.name() + " -> " + it.score())
                        .toList()
        );

        assertThat(ids.get(0)).isEqualTo("place-1");
        assertThat(ids.get(1)).isEqualTo("place-2");
        assertThat(ids.get(2)).isEqualTo("place-3");

        //verify that CF was never called
        verifyNoInteractions(itemBasedRecommender);
    }

    //scenario 2-> with userId, blended content + collaborative filtering
    @Test
    void recommend_withUserId_shouldIncorporateCfScoresInRanking() {

        RecommendationService service = new RecommendationService(itemBasedRecommender);

        RecommendationRequest req = new RecommendationRequest(
                37.98,
                23.72,
                5.0,
                IndoorPolicy.PREFER_OUTDOOR,
                null,
                "pair"
        );


        Set<String> targetTags = Set.of("outdoors", "walk", "snack","nature");

        UUID userId = UUID.randomUUID();

        //two same content score candidates --> CF should decide the order
        UUID placeAId = UUID.randomUUID();
        UUID placeBId = UUID.randomUUID();

        RecommendationService.Candidate cA = candidate(
                placeAId.toString(),
                ResultType.PLACE,
                "Place A",
                37.981, 23.721,
                Map.of("outdoors", 1.0)
        );

        RecommendationService.Candidate cB = candidate(
                placeBId.toString(),
                ResultType.PLACE,
                "Place B",
                37.982, 23.722,
                Map.of("outdoors", 1.0)
        );

        List<RecommendationService.Candidate> candidates = List.of(cA, cB);

        //Mock cf scores: placeA -> 0.5, placeB -> 3.0
        Map<UUID, Double> cfScores = new HashMap<>();
        cfScores.put(placeAId, 0.5);
        cfScores.put(placeBId, 3.0);

        when(itemBasedRecommender.computeScoresForUser(eq(userId), anyList())).thenReturn(cfScores);

        //call the recommend method with userId --> blended content + CF
        RecommendationResponse resp = service.recommend(req, targetTags, candidates, userId);
        List<RecommendationItem> items = resp.items();

        assertThat(items).hasSize(2);

        List<String> ids = items.stream().map(RecommendationItem::id).toList();
        List<Double> scores = items.stream().map(RecommendationItem::score).toList();

        System.out.println("With CF items (name -> score): " +
                items.stream()
                        .map(it -> it.name() + " -> " + it.score())
                        .toList()
        );



        //placeB should be first due to higher CF score
        assertThat(ids.get(0)).isEqualTo(placeBId.toString());
        assertThat(ids.get(1)).isEqualTo(placeAId.toString());

        assertThat(scores.get(0)).isGreaterThan(scores.get(1));

        verify(itemBasedRecommender, times(1)).computeScoresForUser(eq(userId), anyList());
    }


    private static RecommendationService.Candidate candidate(
            String id,
            ResultType type,
            String name,
            double lat,
            double lon,
            Map<String, Double> tags
    ) {
        RecommendationService.Candidate c = new RecommendationService.Candidate();
        c.id = id;
        c.type = type;
        c.name = name;
        c.lat = lat;
        c.lon = lon;
        c.tags = tags;
        c.validUntil = OffsetDateTime.now().plusDays(1);
        c.source = "test";
        c.rating = null;
        c.openingHours = null;
        c.address = "Test Address";
        c.startsAt = null;
        c.endsAt = null;
        return c;
    }
}
