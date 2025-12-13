package com.app.reco.reco_be.tags;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

//tag dictionary
public final class TagCatalog {

    private TagCatalog() {}

    public static final Set<String> TYPE = setOf(
            "cafe", "bar", "winebar", "restaurant",
            "brunch", "street_food",
            "park", "beach", "promenade",
            "museum", "theatre", "cinema",
            "music", "live", "jazz", "rock", "club", "festival",
            "market", "rooftop","aquarium","bowling","gallery","arts_centre", "escape_game",
            "planetarium","zoo","picnic","nature","casino","swimming_pool","horse_riding"
    );

    public static final Set<String> AMBIENCE = setOf(
            "quiet", "relaxed", "social", "lively", "noisy"
    );

    public static final Set<String> SPACE = setOf(
            "indoor", "outdoor", "garden", "rooftop", "waterfront"
    );

    public static final Set<String> FOOD_DRINK = setOf(
            "coffee", "snack", "meal", "cocktails", "wine", "beer"
    );

    public static final Set<String> ACTIVITY = setOf(
            "walk", "sports", "swim"
    );

    public static final Set<String> META = setOf(
            "open_now", "family_friendly", "romantic",
            "budget_low", "budget_mid", "budget_high"
    );


    public static final Set<String> ALL;
    static {
        var all = new LinkedHashSet<String>();
        all.addAll(TYPE);
        all.addAll(AMBIENCE);
        all.addAll(SPACE);
        all.addAll(FOOD_DRINK);
        all.addAll(ACTIVITY);
        all.addAll(META);
        ALL = Collections.unmodifiableSet(all);
    }

    public static boolean isValid(String tag) {
        return tag != null && ALL.contains(tag);
    }

    public static String normalize(String tag) {
        if (tag == null) return null;
        return tag.trim().toLowerCase();
    }

    private static Set<String> setOf(String... items) {
        var s = new LinkedHashSet<String>();
        Collections.addAll(s, items);
        return Collections.unmodifiableSet(s);
    }
}
