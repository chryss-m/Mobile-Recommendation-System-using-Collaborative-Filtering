package com.app.reco.reco_be.util;

import com.app.reco.reco_be.entity.UserRecoLogEntity;
import com.app.reco.reco_be.repo.UserRecoLogRepository;
import com.app.reco.reco_be.service.ItemSimilarityService;
import org.springframework.stereotype.Service;
import java.util.*;


@Service
public class ItemBasedRecommender {

    private final UserRecoLogRepository userRecoLogRepository;

    public ItemBasedRecommender(UserRecoLogRepository userRecoLogRepository) {
        this.userRecoLogRepository = userRecoLogRepository;
    }


    public Map<UUID, Double> computeScoresForUser(UUID userId, List<UUID> candidatePlaceIds) {

        //Which places has the user already visited?
        List<UUID> visited = userRecoLogRepository.findVisitedPlaceIdsByUserId(userId);
        Set<UUID> visitedSet = new HashSet<>(visited);

        if (candidatePlaceIds == null || candidatePlaceIds.isEmpty()) {
            return Collections.emptyMap();
        }

        //build similarityMap on the fly from ALL logs
        List<UserRecoLogEntity> logs = userRecoLogRepository.findAll();

        PUmatrixBuilder puBuilder = new PUmatrixBuilder();
        Map<UUID, Set<UUID>> placeToUsers = puBuilder.buildPlaceToUsers(logs);

        ItemSimilarityService similarityService = new ItemSimilarityService();
        Map<UUID, List<ItemSimilarityService.SimilarPlace>> similarityMap =
                similarityService.buildSimilarityMap(placeToUsers, 50);

        //Compute CF score for each candidate that is NOT already visited
        Map<UUID, Double> scores = new HashMap<>();

        for (UUID candidate : candidatePlaceIds) {
            if (visitedSet.contains(candidate)) {
                continue;
            }

            double score = computeScoreForCandidate(candidate, visitedSet, similarityMap);
            scores.put(candidate, score);
        }

        return scores;
    }

    public List<UUID> reRankForUser(UUID userId, List<UUID> candidatePlaceIds) {

        Map<UUID, Double> scores = computeScoresForUser(userId, candidatePlaceIds);
        List<UUID> sorted = new ArrayList<>(scores.keySet());

        sorted.sort((a, b) -> Double.compare(
                scores.getOrDefault(b, 0.0),
                scores.getOrDefault(a, 0.0))
        );

        return sorted;
    }


    private double computeScoreForCandidate(UUID candidate,
                                            Set<UUID> visitedPlaces,
                                            Map<UUID, List<ItemSimilarityService.SimilarPlace>> similarityMap) {
        double totalSim = 0.0;

        List<ItemSimilarityService.SimilarPlace> similarPlaces = similarityMap.get(candidate);
        if (similarPlaces == null || similarPlaces.isEmpty()) {
            return 0.0;
        }

        for (ItemSimilarityService.SimilarPlace sp : similarPlaces) {
            if (visitedPlaces.contains(sp.placeId())) {
                totalSim += sp.similarity();
            }
        }

        return totalSim;
    }
}
