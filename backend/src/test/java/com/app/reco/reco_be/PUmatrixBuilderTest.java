package com.app.reco.reco_be;

import com.app.reco.reco_be.entity.AppUserEntity;
import com.app.reco.reco_be.entity.PlaceEntity;
import com.app.reco.reco_be.entity.UserRecoLogEntity;
import com.app.reco.reco_be.util.PUmatrixBuilder;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.assertj.core.api.Assertions.assertThat;

class PUmatrixBuilderTest {

    @Test
    void buildPlaceToUsers_shouldGroupUsersByPlaceAndIgnoreNulls() {

        UUID u1 = UUID.randomUUID();
        UUID u2 = UUID.randomUUID();

        UUID p1 = UUID.randomUUID();
        UUID p2 = UUID.randomUUID();

        AppUserEntity user1 = new AppUserEntity(); user1.setId(u1);
        AppUserEntity user2 = new AppUserEntity(); user2.setId(u2);

        PlaceEntity place1 = new PlaceEntity(); place1.setId(p1);
        PlaceEntity place2 = new PlaceEntity(); place2.setId(p2);

        List<UserRecoLogEntity> logs = new ArrayList<>();


        logs.add(log(user1, place1));  //U1->P1
        logs.add(log(user1, place2));   //U1 -> P2
        logs.add(log(user2, place1));   //U2 -> P1

        logs.add(log(user1, null));   //log with null place -> should be ignored
        logs.add(log(null, place2));   //log with null user -> should be ignored

        PUmatrixBuilder builder = new PUmatrixBuilder();

        Map<UUID, Set<UUID>> placeToUsers = builder.buildPlaceToUsers(logs);

        assertThat(placeToUsers.keySet()).containsExactlyInAnyOrder(p1, p2);

        assertThat(placeToUsers.get(p1)).containsExactlyInAnyOrder(u1, u2);

        assertThat(placeToUsers.get(p2)).containsExactlyInAnyOrder(u1);
    }

    private static UserRecoLogEntity log(AppUserEntity user, PlaceEntity place) {
        UserRecoLogEntity e = new UserRecoLogEntity();
        e.setUser(user);
        e.setPlace(place);
        return e;
    }
}
