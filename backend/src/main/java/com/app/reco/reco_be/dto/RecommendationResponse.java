package com.app.reco.reco_be.dto;

import java.util.List;

//record representing the response containing recommended items ->list of RecommendationItems
public record RecommendationResponse(
        List<RecommendationItem> items,
        List<String> requestTags
) {}
