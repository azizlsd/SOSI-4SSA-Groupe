package com.sosi.aidedon.util;

/**
 * Calcul de distance GPS (formule de Haversine) : distance "à vol d'oiseau" entre deux points.
 */
public final class GeoUtils {

    private static final double RAYON_TERRE_KM = 6371.0;

    private GeoUtils() {
    }

    public static double distanceKm(double lat1, double lon1, double lat2, double lon2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return RAYON_TERRE_KM * c;
    }

    public static double arrondir(double valeur) {
        return Math.round(valeur * 100.0) / 100.0;
    }

    /** Lien Google Maps envoyé aux contacts d'urgence. */
    public static String lienCarte(Double lat, Double lon) {
        if (lat == null || lon == null) {
            return null;
        }
        return "https://www.google.com/maps?q=" + lat + "," + lon;
    }
}
