package com.app.reco.reco_be.util;

public final class DistanceUtil {
    private DistanceUtil() {}


    public static double haversineKm(double lat1, double lon1, double lat2, double lon2) {
        final double R = 6371.0; // km
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        lat1 = Math.toRadians(lat1);
        lat2 = Math.toRadians(lat2);

        double a = Math.pow(Math.sin(dLat / 2), 2) +
                Math.pow(Math.sin(dLon / 2), 2) *
                        Math.cos(lat1) *
                        Math.cos(lat2);

        double c = 2 * Math.asin(Math.sqrt(a));
        return R * c;
    }

    public static double distanceFactorExp(double distanceKm, double kKm) {
        if (distanceKm <= 0) return 1.0;
        if (kKm <= 0) return 0.0;
        return Math.exp(-distanceKm / kKm);
    }


}

//returns km