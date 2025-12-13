package com.app.reco.reco_be.mapper;

import com.app.reco.reco_be.tags.TagCatalog;
import com.app.reco.reco_be.tags.Tags;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;


public final class TicketmasterInboundMapper {
    private TicketmasterInboundMapper(){}

    public static Set<String> map(String segment, String genre, String subGenre, String nameHint) {
        var out = new LinkedHashSet<String>();

        String s  = TagCatalog.normalize(segment);
        String g  = TagCatalog.normalize(genre);
        String sg = TagCatalog.normalize(subGenre);


        if ("music".equals(s)) {
            Collections.addAll(out, Tags.MUSIC, Tags.LIVE, Tags.INDOOR);
        }
        else if ("sports".equals(s)) {
            Collections.addAll(out, Tags.SPORTS);
        }
        else if ("arts & theatre".equals(s) || "arts & theater".equals(s)) {
            Collections.addAll(out, Tags.THEATRE, Tags.INDOOR);
        }
        else if ("film".equals(s) || "cinema".equals(s)) {
            Collections.addAll(out, Tags.CINEMA, Tags.INDOOR);
        }


        if (eqAny(g, sg, "jazz")) Collections.addAll(out, Tags.JAZZ);
        if (eqAny(g, sg, "rock")) Collections.addAll(out, Tags.ROCK);
        if (eqAny(g, sg, "club", "dance", "electronic")) Collections.addAll(out, Tags.CLUB, Tags.LIVELY, Tags.NOISY);

        if (eqAny(g, sg, "theatre", "theater", "drama")) Collections.addAll(out, Tags.THEATRE, Tags.INDOOR);
        if (eqAny(g, sg, "museum", "exhibition", "gallery")) Collections.addAll(out, Tags.MUSEUM, Tags.INDOOR, Tags.RELAXED);

        if (eqAny(g, sg, "swimming")) Collections.addAll(out, Tags.SWIM, Tags.SPORTS);
        if (eqAny(g, sg, "equestrian", "horse riding")) Collections.addAll(out, Tags.HORSE_RIDING, Tags.SPORTS);

        if (nameHint != null) {
            var n = TagCatalog.normalize(nameHint);
            if (n.contains("jazz")) Collections.addAll(out, Tags.MUSIC, Tags.LIVE, Tags.JAZZ, Tags.INDOOR);
            if (n.contains("rock")) Collections.addAll(out, Tags.MUSIC, Tags.LIVE, Tags.ROCK, Tags.INDOOR);
            if (n.contains("club")) Collections.addAll(out, Tags.CLUB, Tags.LIVELY, Tags.NOISY, Tags.INDOOR);
            if (n.contains("cinema")) Collections.addAll(out, Tags.CINEMA, Tags.INDOOR);
            if (n.contains("theatre") || n.contains("theater")) Collections.addAll(out, Tags.THEATRE, Tags.INDOOR);
        }

        out.removeIf(t -> !TagCatalog.isValid(t));
        return out;
    }

    private static boolean eqAny(String a, String b, String... vals) {
        for (var v : vals) {
            if (v.equals(a) || v.equals(b)) return true;
        }
        return false;
    }
}
