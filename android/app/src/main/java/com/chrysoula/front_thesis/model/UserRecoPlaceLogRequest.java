package com.chrysoula.front_thesis.model;

import java.util.List;
import java.util.UUID;

//this is sent to the backend when the user clicks on GO to a recommendation
public class UserRecoPlaceLogRequest {

    private final  UUID userId;
    private final  String placeId;
    private final  List<String> requestTags;

    public UserRecoPlaceLogRequest(UUID userId, String placeId, List<String> requestTags) {
        this.userId = userId;
        this.placeId = placeId;
        this.requestTags = requestTags;
    }

    public UUID getUserId() {
        return userId;
    }

    public String getPlaceId() {
        return placeId;
    }

    public List<String> getRequestTags() {
        return requestTags;
    }
}
