package com.app.reco.reco_be.dto;

//Record representing a recommendation request from the client.
public record RecommendationRequest(
        double lat,
        double lon,
        double radiusKm,
        IndoorPolicy indoorPolicy,
        PreferenceAttributes attributes,
        String group
) {}
