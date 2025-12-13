package com.app.reco.reco_be;

import com.app.reco.reco_be.entity.AppUserEntity;
import com.app.reco.reco_be.entity.PlaceEntity;
import com.app.reco.reco_be.entity.UserRecoLogEntity;
import com.app.reco.reco_be.repo.UserRecoLogRepository;
import com.app.reco.reco_be.util.ItemBasedRecommender;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;


//check cf computation logic ( >0 )
@ExtendWith(MockitoExtension.class)
class ItemBasedRecommenderTest {

    @Mock
    UserRecoLogRepository userRecoLogRepository;

    @Test
    void positive_cf_score_1() {

        //create 3 random users and 3 random places
        UUID u1 = UUID.randomUUID();
        UUID u2 = UUID.randomUUID();
        UUID u3 = UUID.randomUUID();


        UUID p1 = UUID.randomUUID();
        UUID p2 = UUID.randomUUID();
        UUID p3 = UUID.randomUUID();

        //insert them into entities with setters
        AppUserEntity user1 = new AppUserEntity(); user1.setId(u1);
        AppUserEntity user2 = new AppUserEntity(); user2.setId(u2);
        AppUserEntity user3 = new AppUserEntity(); user3.setId(u3);

        PlaceEntity place1 = new PlaceEntity(); place1.setId(p1);
        PlaceEntity place2 = new PlaceEntity(); place2.setId(p2);
        PlaceEntity place3 = new PlaceEntity(); place3.setId(p3);

        // Scenario:
        //   U1 -> P1, P2
        //   U2 -> P1
        //   U3 -> P2, P3
        //
        //   P1 visited by {U1, U2}
        //   P2 visited by {U1, U3}
        //   P3 visited by {U3}
        //
        // Jaccard(P2, P3):
        //   intersection = {U3}
        //   union        = {U1, U3}
        //   similarity   = 1 / 2 = 0.5
        //
        // For user U1:
        //   visited = {P1, P2}
        //   candidate = P3
        // Expected:
        //   CF score for P3 (for U1) > 0,
        //   because P3 is similar to P2, and U1 has visited P2.

        List<UserRecoLogEntity> logs = new ArrayList<>();
        logs.add(log(user1, place1));
        logs.add(log(user1, place2));
        logs.add(log(user2, place1));
        logs.add(log(user3, place2));
        logs.add(log(user3, place3));

        //when asks for all logs, give those 5 "fake" logs
        when(userRecoLogRepository.findAll()).thenReturn(logs);

        //assume U1 has visited P1 and P2
        when(userRecoLogRepository.findVisitedPlaceIdsByUserId(u1)).thenReturn(List.of(p1, p2));

        ItemBasedRecommender recommender = new ItemBasedRecommender(userRecoLogRepository);

        Map<UUID, Double> scores = recommender.computeScoresForUser(u1, List.of(p3));

        assertThat(scores).containsKey(p3);

        double cfScoreP3 = scores.get(p3);
        System.out.println("Test 1: CF score for P3 (user U1): " + cfScoreP3);

        assertThat(cfScoreP3).isGreaterThan(0.0);
    }


    @Test
    void positive_cf_score_2() {

        UUID u1 = UUID.randomUUID();
        UUID u2 = UUID.randomUUID();
        UUID u3 = UUID.randomUUID();
        UUID u4 = UUID.randomUUID();

        UUID p1 = UUID.randomUUID();
        UUID p2 = UUID.randomUUID();
        UUID p3 = UUID.randomUUID();
        UUID p4 = UUID.randomUUID();
        UUID p5 = UUID.randomUUID();

        AppUserEntity user1 = new AppUserEntity(); user1.setId(u1);
        AppUserEntity user2 = new AppUserEntity(); user2.setId(u2);
        AppUserEntity user3 = new AppUserEntity(); user3.setId(u3);
        AppUserEntity user4 = new AppUserEntity(); user4.setId(u4);

        PlaceEntity place1 = new PlaceEntity(); place1.setId(p1);
        PlaceEntity place2 = new PlaceEntity(); place2.setId(p2);
        PlaceEntity place3 = new PlaceEntity(); place3.setId(p3);
        PlaceEntity place4 = new PlaceEntity(); place4.setId(p4);
        PlaceEntity place5 = new PlaceEntity(); place5.setId(p5);

        // Scenario:
        //  U1 -> P1, P2     (our target user)
        //  U2 -> P1, P2, P3
        //  U3 -> P2, P3
        //  U4 -> P3, P4
        //
        //  P1: {U1, U2}
        //  P2: {U1, U2, U3}
        //  P3: {U2, U3, U4}
        //  P4: {U4}
        //  P5: {} (never visited)
        //
        // For user U1:
        //   visited = {P1, P2}
        //
        // Intuitively:
        //   - P3 shares U2 and U3 with P2 (and U2 with P1) -> quite similar
        //   - P4 only shares U4 with P3 (no overlap with P1,P2 for U1's history) -> weak
        //   - P5 has no visitors -> 0 similarity
        //
        // Expectation:
        //   CFscore(P3) > CFscore(P4) >= CFscore(P5) == 0 (or close to 0)

        List<UserRecoLogEntity> logs = new ArrayList<>();

        logs.add(log(user1, place1));
        logs.add(log(user1, place2));
        logs.add(log(user2, place1));
        logs.add(log(user2, place2));
        logs.add(log(user2, place3));
        logs.add(log(user3, place2));
        logs.add(log(user3, place3));
        logs.add(log(user4, place3));
        logs.add(log(user4, place4));

        when(userRecoLogRepository.findAll()).thenReturn(logs);
        when(userRecoLogRepository.findVisitedPlaceIdsByUserId(u1)).thenReturn(List.of(p1, p2));

        ItemBasedRecommender recommender = new ItemBasedRecommender(userRecoLogRepository);


        List<UUID> candidates = List.of(p3, p4, p5);

        Map<UUID, Double> scores = recommender.computeScoresForUser(u1, candidates);

        double scoreP3 = scores.getOrDefault(p3, 0.0);
        double scoreP4 = scores.getOrDefault(p4, 0.0);
        double scoreP5 = scores.getOrDefault(p5, 0.0);

        System.out.println("Test 2: CF score for P3: " + scoreP3);
        System.out.println("Test 2: CF score for P4: " + scoreP4);
        System.out.println("Test 2: CF score for P5: " + scoreP5);

        assertThat(scoreP3).isGreaterThan(0.0);
        assertThat(scoreP5).isEqualTo(0.0);
        assertThat(scoreP3).isGreaterThanOrEqualTo(scoreP4);
    }

    @Test
    void empty_cf_score_3() {

        UUID u1 = UUID.randomUUID();
        UUID p1 = UUID.randomUUID();
        UUID p2 = UUID.randomUUID();

        AppUserEntity user1 = new AppUserEntity(); user1.setId(u1);

        PlaceEntity place1 = new PlaceEntity(); place1.setId(p1);
        PlaceEntity place2 = new PlaceEntity(); place2.setId(p2);

        when(userRecoLogRepository.findAll()).thenReturn(List.of()); //no logs

        //no visited places for u1
        when(userRecoLogRepository.findVisitedPlaceIdsByUserId(u1)).thenReturn(List.of());

        ItemBasedRecommender recommender = new ItemBasedRecommender(userRecoLogRepository);

        List<UUID> candidates = List.of(p1, p2);

        Map<UUID, Double> scores = recommender.computeScoresForUser(u1, candidates);

        System.out.println("Test 3: scores for user with no history: " + scores);

        assertThat(scores.keySet()).containsExactlyInAnyOrder(p1, p2);
        assertThat(scores.values()).allSatisfy(v -> assertThat(v).isEqualTo(0.0));
    }

    private static UserRecoLogEntity log(AppUserEntity user, PlaceEntity place) {
        UserRecoLogEntity e = new UserRecoLogEntity();
        e.setUser(user);
        e.setPlace(place);
        return e;
    }
}
