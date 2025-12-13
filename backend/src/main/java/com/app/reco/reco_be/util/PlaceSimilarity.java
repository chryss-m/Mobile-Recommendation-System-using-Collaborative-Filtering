package com.app.reco.reco_be.util;

import java.util.Set;
import java.util.HashSet;
import java.util.UUID;

//class for computing similarity between places based on the sets of users who have visited them
//jaccard similarity implementation --> size of intersection / size of union

//0 -> no common users
//1 -> all common users

public class PlaceSimilarity {

    public static double jaccard(Set<UUID> usersA, Set<UUID> usersB) {

        //either set is null or empty --> similarity is 0
        if (usersA == null || usersB == null || usersA.isEmpty() || usersB.isEmpty()) {
            return 0.0;
        }

        Set<UUID> intersection = new HashSet<>(usersA);
        intersection.retainAll(usersB);

        Set<UUID> union = new HashSet<>(usersA);
        union.addAll(usersB);

        if (union.isEmpty()) return 0.0;

        return (double) intersection.size() / union.size();
    }

}
