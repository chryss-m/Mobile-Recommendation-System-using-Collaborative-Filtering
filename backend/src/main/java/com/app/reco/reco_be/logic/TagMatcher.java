package com.app.reco.reco_be.logic;

import java.util.HashSet;
import java.util.List;
import java.util.Set;


public final class TagMatcher {

    private TagMatcher() {}

    //venueTags: tags of a venue/event
    //targetTags: derived from user preferences

    public static double score(List<String> venueTags, Set<String> targetTags) {
        if (venueTags == null || venueTags.isEmpty() || targetTags == null || targetTags.isEmpty()) {
            return 0.0;
        }

        Set<String> v = new HashSet<>(venueTags);
        int matches = 0;

        for (String tag : targetTags) {
            if (v.contains(tag)) matches++;
        }
        int denom = Math.max(1, targetTags.size());

        return (double) matches / denom; //normalized overlap
    }
}
