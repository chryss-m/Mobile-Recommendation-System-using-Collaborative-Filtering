package com.app.reco.reco_be.mapper;

import com.app.reco.reco_be.tags.Tags;
import java.util.*;


public final class GeoapifyOutboundMapper {
    private GeoapifyOutboundMapper() {}

    //internal tags ->geoapify categories
    private static final Map<String, List<String>> MAP = Map.ofEntries(

            Map.entry(Tags.CAFE,             List.of("catering.cafe")),
            Map.entry(Tags.COFFEE,           List.of("catering.cafe")),
            Map.entry(Tags.SNACK,            List.of("catering.cafe", "catering.fast_food")),
            Map.entry(Tags.RESTAURANT,       List.of("catering.restaurant")),
            Map.entry(Tags.MEAL,             List.of("catering.restaurant")),
            Map.entry(Tags.BAR,              List.of("catering.bar", "catering.pub")),
            Map.entry(Tags.COCKTAILS,        List.of("catering.bar")),
            Map.entry(Tags.BEER,             List.of("catering.pub")),
            Map.entry(Tags.WINEBAR,          List.of("catering.bar")), // Geoapify δεν έχει ειδικό winebar

            Map.entry(Tags.CLUB,             List.of("adult.nightclub")),
            Map.entry(Tags.CASINO,           List.of("adult.casino")),

            Map.entry(Tags.CINEMA,           List.of("entertainment.cinema")),
            Map.entry(Tags.MUSEUM,           List.of("entertainment.museum")),
            Map.entry(Tags.THEATRE,          List.of("entertainment.theatre")),
            Map.entry(Tags.GALLERY,          List.of("entertainment.culture")),
            Map.entry(Tags.AQUARIUM,         List.of("entertainment.aquarium")),
            Map.entry(Tags.PLANETARIUM,      List.of("entertainment.planetarium")),
            Map.entry(Tags.BOWLING,          List.of("entertainment.bowling_alley")),
            Map.entry(Tags.ACTIVITY_PARK,    List.of("entertainment.activity_park")),
            Map.entry(Tags.ESCAPE_GAME,      List.of("entertainment.escape_game")),
            Map.entry(Tags.ZOO,              List.of("entertainment.zoo")),

            Map.entry(Tags.PARK,             List.of("leisure.park")),
            Map.entry(Tags.PICNIC,           List.of("leisure.picnic")),
            Map.entry(Tags.ROOFTOP,          List.of("leisure.roof_terrace", "building.roof")),
            Map.entry(Tags.GARDEN,           List.of("leisure.garden", "park.garden")),
            Map.entry(Tags.WATERFRONT,       List.of("waterfront")),
            Map.entry(Tags.NATURE,           List.of("natural")),
            Map.entry(Tags.NATIONAL_PARK,    List.of("natural.national_park")),
            Map.entry(Tags.BEACH,            List.of("beach")),

            Map.entry(Tags.SWIMMING_POOL,    List.of("sport.swimming_pool")),
            Map.entry(Tags.HORSE_RIDING,     List.of("sport.horse_riding"))

    );


    public static List<String> toCategories(List<String> orderedTargetTags, int maxCategories,
                                            List<String> fallbackCategoriesIfEmpty) {
        if (orderedTargetTags == null || orderedTargetTags.isEmpty()) {
            return fallbackOrEmpty(fallbackCategoriesIfEmpty);
        }
        LinkedHashSet<String> out = new LinkedHashSet<>();
        for (String t : orderedTargetTags) {
            List<String> cats = MAP.get(t);
            if (cats != null) {
                for (String c : cats) {
                    out.add(c);
                    if (out.size() >= maxCategories) {
                        return List.copyOf(out);
                    }
                }
            }
        }
        if (out.isEmpty()) {
            return fallbackOrEmpty(fallbackCategoriesIfEmpty);
        }
        return List.copyOf(out);
    }

    private static List<String> fallbackOrEmpty(List<String> fallback) {
        return (fallback == null || fallback.isEmpty()) ? List.of() : List.copyOf(fallback);
    }
}
