package com.app.reco.reco_be.util;

import com.app.reco.reco_be.entity.UserRecoLogEntity;
import java.util.*;

public class PUmatrixBuilder {


    //creates map --> place-user
    public Map<UUID, Set<UUID>> buildPlaceToUsers(List<UserRecoLogEntity> logs) {

        Map<UUID, Set<UUID>> placeToUsers = new HashMap<>();


        //iterate over logs to populate the map
        for (UserRecoLogEntity log : logs) {

            //if place or user is null, skip --> this log is not useful for building the matrix
            if (log.getPlace() == null || log.getUser() == null) {
                continue;
            }

            UUID placeId = log.getPlace().getId();
            UUID userId  = log.getUser().getId();

            //add user to the set of users for the place
            placeToUsers
                    .computeIfAbsent(placeId, id -> new HashSet<>())
                    .add(userId);
        }

        return placeToUsers;
    }
}
