package com.app.reco.reco_be.geoapify;

import com.app.reco.reco_be.dto.RecommendationItem;
import com.app.reco.reco_be.dto.ResultType;
import com.app.reco.reco_be.mapper.GeoapifyInboundMapper;
import com.app.reco.reco_be.tags.TagCatalog;
import com.app.reco.reco_be.util.DistanceUtil;
import com.fasterxml.jackson.databind.JsonNode;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public final class GeoapifyPlaceParser {

    private GeoapifyPlaceParser() {}

    public static List<RecommendationItem> toRecommendationItems(JsonNode root, Double userLat, Double userLon) {

        List<RecommendationItem> out = new ArrayList<>();
        if (root == null) {
            return out;
        }

        JsonNode features = root.path("features");
        if (!features.isArray()){
            return out;
        }

        for (JsonNode f : features) {
            var props  = f.path("properties");
            var geom   = f.path("geometry");
            var coords = geom.path("coordinates");
            var raw    = props.path("datasource").path("raw");

            Double lon = (coords.isArray() && coords.size() >= 2) ? coords.get(0).asDouble() : null;
            Double lat = (coords.isArray() && coords.size() >= 2) ? coords.get(1).asDouble() : null;

            String name    = text(props, "name");
            String placeId = text(props, "place_id");

            String openingHours = coalesce(
                    text(props, "opening_hours"),
                    text(raw, "opening_hours")
            );

            Double rating = coalesceRating(props, raw);
            String address = composeAddressGeoapify(props);

            List<String> categories = readArrayOfText(props.path("categories"));
            Set<String> tags = new LinkedHashSet<>(GeoapifyInboundMapper.map(categories, name));

            JsonNode fac = props.path("facilities");
            if (fac.path("outdoor_seating").asBoolean(false)) tags.add("outdoor");

            if ("yes".equalsIgnoreCase(text(raw, "bar"))){
                tags.add("bar");
            }

            String cuisine = text(raw, "cuisine");

            if (cuisine != null && cuisine.toLowerCase(Locale.ROOT).contains("breakfast")) {
                tags.add("brunch");
            }

            tags.removeIf(t -> !TagCatalog.isValid(t));

            long distanceM = -1L;
            if (userLat != null && userLon != null && lat != null && lon != null) {

                double km = DistanceUtil.haversineKm(userLat, userLon, lat, lon);
                distanceM = Math.round(km * 1000.0);
            }

            out.add(new RecommendationItem(
                    "geoapify:" + placeId,
                    ResultType.PLACE,
                    name,
                    lat, lon,
                    distanceM,
                    new ArrayList<>(tags),
                    0.0,
                    OffsetDateTime.now().plusDays(7),
                    "geoapify",
                    new RecommendationItem.Meta(rating, openingHours),
                    address,
                    null, null
            ));
        }
        return out;
    }



    private static String text(JsonNode node, String field) {
        var v = node.path(field);

        if (v.isMissingNode() || v.isNull()) {
            return null;
        }
        else {
            return v.asText();
        }
    }

    private static List<String> readArrayOfText(JsonNode arr) {
        List<String> out = new ArrayList<>();

        if (arr != null && arr.isArray()) {
            for (var n : arr) {
                if (n.isTextual()) out.add(n.asText());
            }
        }

        return out;
    }

    private static String coalesce(String... vals) {
        for (String v : vals) {
            if (v != null && !v.isBlank()) return v;
        }
        return null;
    }

    private static Double number(JsonNode node, String field) {
        var v = node.path(field);

        if(v.isNumber()){
            return v.asDouble();
        }
        else{
            return null;
        }
    }

    private static Double coalesceRating(JsonNode props, JsonNode raw) {

        Double r = number(props, "rating");

        if (r == null) r = number(raw, "rating");
        return r;
    }

    private static String composeAddressGeoapify(JsonNode props) {
        if (props == null || props.isMissingNode()) return null;

        String formatted = props.path("formatted").asText(null);

        if (formatted != null && !formatted.isBlank()) {
            return formatted;
        }

        String street   = props.path("street").asText(null);
        String houseNo  = props.path("housenumber").asText(null);
        String city     = props.path("city").asText(null);
        String postcode = props.path("postcode").asText(null);
        String country  = props.path("country").asText(null);

        StringBuilder line1 = new StringBuilder();

        if (street != null && !street.isBlank()) line1.append(street);

        if (houseNo != null && !houseNo.isBlank()) {
            if (line1.length() > 0) line1.append(" ");
            line1.append(houseNo);
        }

        var parts = new ArrayList<String>(4);

        if (line1.length() > 0) parts.add(line1.toString());
        if (city != null && !city.isBlank()) parts.add(city);
        if (postcode != null && !postcode.isBlank()) parts.add(postcode);
        if (country != null && !country.isBlank()) parts.add(country);

        return parts.isEmpty() ? null : String.join(", ", parts);
    }
}
