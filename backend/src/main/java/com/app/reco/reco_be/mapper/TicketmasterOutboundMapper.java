package com.app.reco.reco_be.mapper;

import com.app.reco.reco_be.tags.Tags;
import java.util.*;


public final class TicketmasterOutboundMapper {
    private TicketmasterOutboundMapper() {}

    public static record EventQuery(
            String segment,
            Set<String> genres,
            Set<String> keywords
    ) {}


    public static EventQuery toQuery(List<String> orderedTargetTags, int maxGenres, int maxKeywords) {
        if (orderedTargetTags == null || orderedTargetTags.isEmpty()) {

            return new EventQuery(null, Set.of(), Set.of());
        }

        String segment = null;
        LinkedHashSet<String> genres = new LinkedHashSet<>();
        LinkedHashSet<String> keywords = new LinkedHashSet<>();

        for (String t : orderedTargetTags) {
            switch (t) {
                case Tags.MUSIC -> segment = prefer(segment, "music");
                case Tags.SPORTS -> segment = prefer(segment, "sports");
                case Tags.THEATRE, Tags.MUSEUM, Tags.GALLERY -> segment = prefer(segment, "arts & theatre");
                case Tags.CINEMA -> segment = prefer(segment, "film");

                case Tags.JAZZ -> genres.add("jazz");
                case Tags.ROCK -> genres.add("rock");
                case Tags.CLUB -> {
                    genres.add("dance");
                    genres.add("electronic");
                }

                case Tags.LIVE -> keywords.add("live");
                case Tags.FESTIVAL -> keywords.add("festival");
                case Tags.PLANETARIUM -> keywords.add("planetarium");
                case Tags.AQUARIUM -> keywords.add("aquarium");
                case Tags.BOWLING -> keywords.add("bowling");
                case Tags.ESCAPE_GAME -> keywords.add("escape");
                case Tags.ZOO -> keywords.add("zoo");

                case Tags.SWIMMING_POOL -> {
                    segment = prefer(segment, "sports");
                    genres.add("swimming");
                }
                case Tags.HORSE_RIDING -> {
                    segment = prefer(segment, "sports");
                    genres.add("equestrian");
                }

                default -> { }
            }

            if ((segment != null) && genres.size() >= maxGenres && keywords.size() >= maxKeywords) {
                break;
            }
        }

        return new EventQuery(segment,
                shrink(genres, maxGenres),
                shrink(keywords, maxKeywords));
    }

    private static String prefer(String current, String candidate) {
        if(current == null) {
            return candidate;
        }
        else{
            return current;
        }
    }

    private static <T> Set<T> shrink(LinkedHashSet<T> in, int max) {
        if (in.size() <= max) return Set.copyOf(in);

        LinkedHashSet<T> out = new LinkedHashSet<>();
        int i = 0;
        for (T v : in) {
            out.add(v);
            if (++i >= max) break;
        }
        return Set.copyOf(out);
    }
}
