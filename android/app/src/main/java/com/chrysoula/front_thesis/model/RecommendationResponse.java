package com.chrysoula.front_thesis.model;

import java.util.List;

//recommendation response dto returned by the backend
public class RecommendationResponse {
    public List<RecommendationItem> items;   //the list of the proposals
    public List<String> requestTags;   //the tags used for the recommendation, need to be stored if the user goes
}

