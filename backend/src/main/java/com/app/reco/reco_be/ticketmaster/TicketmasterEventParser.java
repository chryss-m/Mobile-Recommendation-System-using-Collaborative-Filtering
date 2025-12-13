package com.app.reco.reco_be.ticketmaster;

import com.app.reco.reco_be.dto.RecommendationItem;
import com.app.reco.reco_be.dto.ResultType;
import com.app.reco.reco_be.mapper.TicketmasterInboundMapper;
import com.app.reco.reco_be.tags.TagCatalog;
import com.app.reco.reco_be.util.DistanceUtil;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import java.time.OffsetDateTime;
import java.util.*;

public final class TicketmasterEventParser {

    private TicketmasterEventParser(){}

    public static List<RecommendationItem> toRecommendationItems(JsonNode root, Double userLat, Double userLon) {
        List<RecommendationItem> out = new ArrayList<>();
        if (root == null) return out;

        JsonNode embedded = root.path("_embedded");
        JsonNode events = embedded.path("events");
        if (!events.isArray()) return out;

        for (JsonNode ev : events) {
            String id    = text(ev, "id");
            String name  = text(ev, "name");
            String url   = text(ev, "url");

            JsonNode dates = ev.path("dates").path("start");
            OffsetDateTime startsAt = parseDateTime(dates);
            OffsetDateTime endsAt = null;

            JsonNode cls = firstArray(ev.path("classifications"));
            String segment  = nestedText(cls, "segment", "name");
            String genre    = nestedText(cls, "genre", "name");
            String subGenre = nestedText(cls, "subGenre", "name");

            JsonNode venue  = firstArray(ev.path("_embedded").path("venues"));
            Double lat = null, lon = null;
            if (!venue.isMissingNode()) {

                JsonNode loc = venue.path("location");

                if (!loc.isMissingNode()) {
                    lon = number(loc, "longitude");
                    lat = number(loc, "latitude");
                }
            }

            String address = composeAddress(venue);

            Set<String> tags = new LinkedHashSet<>(TicketmasterInboundMapper.map(segment, genre, subGenre, name));

            tags.removeIf(t -> !TagCatalog.isValid(t));

            RecommendationItem.Meta meta = new RecommendationItem.Meta(null, null);

            OffsetDateTime validUntil = startsAt != null ? startsAt : OffsetDateTime.now().plusDays(7);

            long distanceM = -1L;

            if (userLat != null && userLon != null && lat != null && lon != null) {

                double km = DistanceUtil.haversineKm(userLat, userLon, lat, lon);
                distanceM = Math.round(km * 1000.0);
            }

            out.add(new RecommendationItem(
                    "ticketmaster:" + id,
                    ResultType.EVENT,
                    name,
                    lat != null ? lat : 0.0,
                    lon != null ? lon : 0.0,
                    distanceM,
                    new ArrayList<>(tags),
                    0.0,
                    validUntil,
                    "ticketmaster",
                    meta,
                    address,
                    startsAt,
                    endsAt
            ));
        }

        return out;
    }


    private static JsonNode firstArray(JsonNode arr) {
        if(arr != null && arr.isArray() && arr.size() > 0){
            return arr.get(0);
        }
        else{
            return JsonNodeFactory.instance.nullNode();
        }
    }

    private static String text(JsonNode node, String field) {
        var v = node.path(field);
        if(v.isMissingNode() || v.isNull()) {
            return null;
        }
        else{
            return v.asText();
        }
    }

    private static String nestedText(JsonNode node, String nested, String field) {
        var n = node.path(nested).path(field);
        if(n.isMissingNode() || n.isNull()) {
            return null;
        }
        else{
            return n.asText();
        }
    }

    private static Double number(JsonNode node, String field) {
        var v = node.path(field);
        if (v.isNumber()) return v.asDouble();

        if (v.isTextual()) {
            try {
                return Double.parseDouble(v.asText());
            }
            catch (Exception ignored) {}
        }
        return null;
    }

    private static OffsetDateTime parseDateTime(JsonNode startNode) {

        String iso = startNode.path("dateTime").asText(null);

        if (iso != null && !iso.isBlank()) {
            try {
                return OffsetDateTime.parse(iso);
            }
            catch (Exception ignored) {}
        }

        String localDate = startNode.path("localDate").asText(null);
        String localTime = startNode.path("localTime").asText(null);

        if (localDate != null) {
            if (localTime == null) localTime = "00:00:00";
            try {
                return OffsetDateTime.parse(localDate + "T" + localTime + "Z");
            }
            catch (Exception ignored) {}
        }
        return null;
    }

    private static String composeAddress(JsonNode venue) {
        if (venue == null || venue.isMissingNode()) return null;

        String line1 = venue.path("address").path("line1").asText(null);
        String line2 = venue.path("address").path("line2").asText(null);
        String city  = venue.path("city").path("name").asText(null);
        String zip   = venue.path("postalCode").asText(null);
        String countryCode = venue.path("country").path("countryCode").asText(null);
        String countryName = venue.path("country").path("name").asText(null);


        Double lat = number(venue.path("location"), "latitude");
        Double lon = number(venue.path("location"), "longitude");

        if ((city == null || city.isBlank() || equalsIgnoreCaseSafe(city, countryName) || city.equalsIgnoreCase("Greece")) && line2 != null) {

            java.util.regex.Matcher m = java.util.regex.Pattern
                    .compile("^([\\p{L} .'-]+?)\\s+(\\d{3})\\s?(\\d{2})$")
                    .matcher(line2.trim());
            if (m.find()) {
                city = m.group(1).trim();
                zip  = m.group(2) + " " + m.group(3);
            }
        }

        if (zip != null && !zip.matches("^\\d{3}\\s?\\d{2}$")) {
            zip = null;
        }

        if (lat != null && lon != null && isInsideGreece(lat, lon)) {
            countryCode = "GR";
            countryName = "Greece";
        }
        else if (countryCode != null && !countryCode.isBlank()) {

            countryName = new java.util.Locale("", countryCode).getDisplayCountry(java.util.Locale.ENGLISH);
        }


        java.util.List<String> parts = new java.util.ArrayList<>();
        if (line1 != null && !line1.isBlank()) parts.add(line1);
        if (city  != null && !city.isBlank())  parts.add(city);
        if (zip   != null && !zip.isBlank())   parts.add(zip);
        if (countryName != null && !countryName.isBlank()) parts.add(countryName);

        return parts.isEmpty() ? null : String.join(", ", parts);
    }

    private static boolean equalsIgnoreCaseSafe(String a, String b) {
        if (a == null || b == null) return false;
        return a.equalsIgnoreCase(b);
    }

    private static boolean isInsideGreece(double lat, double lon) {
        return lat >= 34.8 && lat <= 41.8 && lon >= 19.3 && lon <= 28.3;
    }

}
