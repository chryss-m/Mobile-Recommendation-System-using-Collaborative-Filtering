package com.app.reco.reco_be.service;

import com.app.reco.reco_be.util.PlaceSimilarity;
import java.util.*;

//builds an item-based similarity map between places

public class ItemSimilarityService {


    public Map<UUID, List<SimilarPlace>> buildSimilarityMap(Map<UUID, Set<UUID>> placeToUsers, int maxSimilarPerPlace) {

        //for each place, a list of its most similar places/neighbors
        Map<UUID, List<SimilarPlace>> result = new HashMap<>();

        List<UUID> placeIds = new ArrayList<>(placeToUsers.keySet());

        //for each place, compute similarity with every other place
        for (int i = 0; i < placeIds.size(); i++) {

            UUID placeA = placeIds.get(i);
            Set<UUID> usersA = placeToUsers.get(placeA);

            List<SimilarPlace> similarities = new ArrayList<>();

            for (int j = 0; j < placeIds.size(); j++) {
                if (i == j) continue;

                UUID placeB = placeIds.get(j);
                Set<UUID> usersB = placeToUsers.get(placeB);

                double sim = PlaceSimilarity.jaccard(usersA, usersB);
                if (sim > 0) {
                    similarities.add(new SimilarPlace(placeB, sim));
                }
            }

            //sort similar places by similarity descending
            similarities.sort((a, b) -> Double.compare(b.similarity(), a.similarity()));

            if (similarities.size() > maxSimilarPerPlace) {
                similarities = similarities.subList(0, maxSimilarPerPlace);
            }

            result.put(placeA, similarities);
        }

        return result;
    }

    public record SimilarPlace(UUID placeId, double similarity) {}
}
