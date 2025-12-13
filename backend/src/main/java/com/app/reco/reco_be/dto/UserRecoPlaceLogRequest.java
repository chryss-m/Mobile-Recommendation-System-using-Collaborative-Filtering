package com.app.reco.reco_be.dto;

import java.util.List;
import java.util.UUID;

public record UserRecoPlaceLogRequest(
        String placeId,
        UUID userId,
        List<String> requestTags
) {}
