package com.app.reco.reco_be.mapper;

import com.app.reco.reco_be.tags.TagCatalog;
import com.app.reco.reco_be.tags.Tags;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;


public final class GeoapifyInboundMapper {

    private GeoapifyInboundMapper() {}


     //geoapify categories -->internal tags
    public static Set<String> mapCategoriesToTags(List<String> categories) {
        var out = new LinkedHashSet<String>();
        if (categories == null) return out;

        for (var raw : categories) {
            var cat = TagCatalog.normalize(raw);
            if (cat == null) {
                continue;
            }

            switch (cat) {

                case "catering.cafe" -> Collections.addAll(out, Tags.CAFE, Tags.COFFEE, Tags.INDOOR);
                case "catering.cafe.bubble_tea",
                     "catering.cafe.cake",
                     "catering.cafe.crepe",
                     "catering.cafe.dessert",
                     "catering.cafe.donut",
                     "catering.cafe.frozen_yogurt",
                     "catering.cafe.ice_cream",
                     "catering.cafe.waffle" -> Collections.addAll(out, Tags.CAFE, Tags.SNACK, Tags.INDOOR);

                case "catering.bar"        -> Collections.addAll(out, Tags.BAR, Tags.COCKTAILS, Tags.INDOOR,Tags.LIVELY);
                case "catering.pub"        -> Collections.addAll(out, Tags.BAR, Tags.BEER, Tags.INDOOR);
                case "catering.restaurant" -> Collections.addAll(out, Tags.RESTAURANT, Tags.MEAL, Tags.INDOOR);
                case "catering.fast_food"  -> Collections.addAll(out, Tags.STREET_FOOD, Tags.SNACK, Tags.INDOOR);
                case "adult.nightclub"     -> Collections.addAll(out, Tags.CLUB, Tags.MUSIC,Tags.LIVE, Tags.INDOOR, Tags.NOISY);
                case "adult.casino"        -> Collections.addAll(out, Tags.INDOOR, Tags.SOCIAL, Tags.LIVELY, Tags.CASINO);


                case "entertainment.cinema"     -> Collections.addAll(out, Tags.CINEMA, Tags.INDOOR);
                case "entertainment.museum"     -> Collections.addAll(out, Tags.MUSEUM, Tags.INDOOR, Tags.RELAXED);
                case "entertainment.theatre"    -> Collections.addAll(out, Tags.THEATRE, Tags.INDOOR);
                case "entertainment.culture"    -> Collections.addAll(out, Tags.THEATRE, Tags.MUSEUM,Tags.GALLERY, Tags.INDOOR); // generic
                case "entertainment.aquarium"   -> Collections.addAll(out, Tags.AQUARIUM, Tags.MUSEUM, Tags.INDOOR, Tags.RELAXED, Tags.FAMILY_FRIENDLY);
                case "entertainment.planetarium"-> Collections.addAll(out, Tags.PLANETARIUM, Tags.MUSEUM, Tags.INDOOR, Tags.RELAXED, Tags.FAMILY_FRIENDLY);
                case "entertainment.bowling_alley" -> Collections.addAll(out, Tags.BOWLING, Tags.SPORTS, Tags.INDOOR, Tags.SOCIAL);
                case "entertainment.activity_park" -> Collections.addAll(out, Tags.ACTIVITY_PARK, Tags.PARK, Tags.OUTDOOR, Tags.WALK, Tags.FAMILY_FRIENDLY);
                case "entertainment.escape_game" -> Collections.addAll(out, Tags.ESCAPE_GAME, Tags.INDOOR, Tags.SOCIAL);
                case "entertainment.zoo"        -> Collections.addAll(out, Tags.ZOO, Tags.PARK, Tags.OUTDOOR, Tags.FAMILY_FRIENDLY, Tags.WALK);


                case "leisure.park"          -> Collections.addAll(out, Tags.PARK, Tags.OUTDOOR, Tags.WALK);
                case "leisure.picnic"        -> Collections.addAll(out, Tags.PICNIC, Tags.PARK, Tags.OUTDOOR, Tags.SOCIAL, Tags.RELAXED);
                case "leisure.roof_terrace",
                     "building.roof"        -> Collections.addAll(out, Tags.ROOFTOP, Tags.OUTDOOR);
                case "leisure.garden",
                     "park.garden"          -> Collections.addAll(out, Tags.GARDEN, Tags.OUTDOOR);
                case "waterfront"            -> Collections.addAll(out, Tags.WATERFRONT, Tags.OUTDOOR);


                case "natural"               -> Collections.addAll(out, Tags.NATURE, Tags.OUTDOOR, Tags.WALK, Tags.RELAXED);
                case "natural.national_park" -> Collections.addAll(out, Tags.NATIONAL_PARK, Tags.OUTDOOR, Tags.PARK, Tags.WALK, Tags.FAMILY_FRIENDLY);
                case "beach"                 -> Collections.addAll(out, Tags.BEACH, Tags.OUTDOOR, Tags.SWIM);



                case "sport.swimming_pool"   -> Collections.addAll(out, Tags.SWIMMING_POOL, Tags.SWIM, Tags.SPORTS);
                case "sport.horse_riding"    -> Collections.addAll(out, Tags.HORSE_RIDING, Tags.SPORTS, Tags.OUTDOOR);

                default -> {

                }
            }
        }

        //only valid tags
        out.removeIf(t -> !TagCatalog.isValid(t));
        return out;
    }

    public static Set<String> nameHeuristics(String name) {
        var out = new LinkedHashSet<String>();
        if (name == null) return out;

        var n = TagCatalog.normalize(name);


        if (n.contains("wine bar") || n.contains("winebar")) Collections.addAll(out, Tags.WINEBAR, Tags.WINE, Tags.INDOOR);
        if (n.contains("brunch") || n.contains("breakfast"))  Collections.addAll(out, Tags.BRUNCH, Tags.MEAL, Tags.INDOOR);

        if (n.contains("jazz")) Collections.addAll(out, Tags.MUSIC, Tags.LIVE, Tags.JAZZ, Tags.INDOOR);
        if (n.contains("rock")) Collections.addAll(out, Tags.MUSIC, Tags.LIVE, Tags.ROCK, Tags.INDOOR);

        if (n.contains("rooftop")) Collections.addAll(out, Tags.ROOFTOP, Tags.OUTDOOR);
        if (n.contains("garden"))  Collections.addAll(out, Tags.GARDEN, Tags.OUTDOOR);
        if (n.contains("beer"))    Collections.addAll(out, Tags.BAR, Tags.BEER, Tags.INDOOR);


        out.removeIf(t -> !TagCatalog.isValid(t));
        return out;
    }

    public static Set<String> map(List<String> categories, String nameHint) {
        var all = new LinkedHashSet<String>();
        all.addAll(mapCategoriesToTags(categories));
        all.addAll(nameHeuristics(nameHint));
        return all;
    }
}
