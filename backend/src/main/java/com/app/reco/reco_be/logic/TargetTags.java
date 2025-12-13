package com.app.reco.reco_be.logic;

import com.app.reco.reco_be.dto.PreferenceAttributes;
import com.app.reco.reco_be.dto.IndoorPolicy;
import com.app.reco.reco_be.dto.Group;
import com.app.reco.reco_be.tags.Tags;
import java.util.*;
import java.util.stream.Collectors;

public final class TargetTags {

    private TargetTags() {}

    //used for thresholds
    private static final double LOW_MAX = 0.33;
    private static final double HIGH_MIN = 0.66;

    private static final double KEEP_MIN_WEIGHT = 0.35;
    private static final int    KEEP_TOP_N      = 8;


    public static Set<String> derive(PreferenceAttributes a, IndoorPolicy policy, Group group) {

        Map<String, Double> w = new LinkedHashMap<>();

        var add = (java.util.function.BiConsumer<String, Double>) (tag, weight) -> w.merge(tag, weight, Double::sum);  //function to add weights to tags

        //FOOD
        if (isHigh(a.food())) {
            add.accept(Tags.MEAL, 1.0);
            add.accept(Tags.RESTAURANT, 0.8);

            if (!isHigh(a.energy())) add.accept(Tags.BRUNCH, 0.3);
        }
        else if (isMid(a.food())) {
            add.accept(Tags.SNACK, 0.6);
            add.accept(Tags.CAFE, 0.4);
        }

        //COFFEE
        if (isHigh(a.coffee())) {
            add.accept(Tags.COFFEE, 1.0);
            add.accept(Tags.CAFE, 0.9);
            add.accept(Tags.SNACK, 0.3);
        }
        else if (isMid(a.coffee())) {
            add.accept(Tags.COFFEE, 0.6);
            add.accept(Tags.CAFE, 0.5);
        }

        //ALCOHOL
        if (isHigh(a.alcohol())) {
            add.accept(Tags.BAR, 1.0);
            add.accept(Tags.COCKTAILS, 0.6);
            add.accept(Tags.BEER, 0.5);
        }
        else if (isMid(a.alcohol())) {
            add.accept(Tags.BAR, 0.5);
        }

        //ENERGY
        if (isHigh(a.energy())) {
            add.accept(Tags.LIVELY, 0.9);
            add.accept(Tags.MUSIC, 0.3);
        }
        else if (isMid(a.energy())) {
            add.accept(Tags.SOCIAL, 0.6);
        }
        else {
            add.accept(Tags.RELAXED, 0.8);
            add.accept(Tags.QUIET, 0.5);
        }

        //NOICE
        if (isHigh(a.noise())) {
            add.accept(Tags.NOISY, 0.8);
            add.accept(Tags.MUSIC, 0.6);
            add.accept(Tags.LIVE, 0.4);
        }
        else if (isLow(a.noise())) {
            add.accept(Tags.QUIET, 0.9);
        }

        //OUTDOOR
        if (isHigh(a.outdoor())) {
            add.accept(Tags.OUTDOOR, 1.0);
            add.accept(Tags.WALK, 0.6);

            //Enhanced weights for outdoor high preference
            add.accept(Tags.PARK, 0.9);
            add.accept(Tags.NATURE, 0.7);
            add.accept(Tags.PROMENADE, 0.6);
            add.accept(Tags.PICNIC, 0.5);
        }
        else if (isMid(a.outdoor())) {
            add.accept(Tags.OUTDOOR, 0.5);
            add.accept(Tags.WALK, 0.4);
            add.accept(Tags.PARK, 0.4);
        }
        else {
            add.accept(Tags.INDOOR, 0.8);
        }

        //ACTIVITY
        if (isHigh(a.activity())) {
            add.accept(Tags.SPORTS, 0.8);
            add.accept(Tags.WALK, 0.6);   //ADD OTHER ACTIVITY TAGS IF NEEDED

        }
        else if (isMid(a.activity())) {
            add.accept(Tags.WALK, 0.4);
        }

        //SOCIALITY
        if (isHigh(a.sociality())) {
            add.accept(Tags.SOCIAL, 0.9);
        }
        else if (isLow(a.sociality())) {
            add.accept(Tags.RELAXED, 0.4);
            add.accept(Tags.QUIET, 0.3);
        }

        // MODIFIERS FROM  IndoorPolicy
        if (policy != null) {

            switch (policy) {

                case INDOOR_ONLY -> {
                    add.accept(Tags.INDOOR, 1.0);
                    add.accept(Tags.OUTDOOR, -0.5);
                }
                case OUTDOOR_ONLY -> {
                    add.accept(Tags.OUTDOOR, 1.0);
                    add.accept(Tags.INDOOR, -0.5);
                }
                case PREFER_INDOOR -> add.accept(Tags.INDOOR, 0.4);
                case PREFER_OUTDOOR -> add.accept(Tags.OUTDOOR, 0.4);
                case NO_PREF -> {  }
            }
        }

        //MODIFIERS FROM Group
        if (group != null) {

            switch (group) {
                case SOLO -> {
                    add.accept(Tags.QUIET, 0.2);
                    add.accept(Tags.RELAXED, 0.1);
                }
                case PAIR -> {
                    add.accept(Tags.ROMANTIC, 0.2);
                    add.accept(Tags.QUIET, 0.1);
                }
                case SMALL -> add.accept(Tags.SOCIAL, 0.2);
                case LARGE -> {
                    add.accept(Tags.SOCIAL, 0.3);
                    add.accept(Tags.LIVELY, 0.2);
                }
            }
        }

        //PENALTY TAGS
        if (isLow(a.noise())) {
            w.merge(Tags.NOISY, -0.3, Double::sum);
        }

        //NORMALIZATION AND SELECTION OF TOP TAGS
        double max = w.values().stream().mapToDouble(Double::doubleValue).max().orElse(1.0);
        if (max <= 0) max = 1.0;

        Map<String, Double> norm = new LinkedHashMap<>();
        for (var e : w.entrySet()) {
            norm.put(e.getKey(), Math.max(0.0, e.getValue() / max));
        }

        var kept = norm.entrySet().stream()
                .filter(e -> e.getValue() >= KEEP_MIN_WEIGHT)
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .limit(KEEP_TOP_N)
                .map(Map.Entry::getKey)
                .collect(Collectors.toCollection(LinkedHashSet::new));

        return kept;
    }

    public static PreferenceAttributes defaultAttributes() {
        return new PreferenceAttributes(
                0.5, // energy
                0.5, // sociality
                0.5, // noise
                0.5, // outdoor
                0.5, // food
                0.5, // coffee
                0.3, // alcohol
                0.5 // activity
        );
    }

    public static Set<String> derive(PreferenceAttributes a) {
        return derive(a, null, null);
    }

    private static boolean isLow(double v)  { return v < LOW_MAX; }
    private static boolean isMid(double v)  { return v >= LOW_MAX && v <= HIGH_MIN; }
    private static boolean isHigh(double v) { return v > HIGH_MIN; }
}
