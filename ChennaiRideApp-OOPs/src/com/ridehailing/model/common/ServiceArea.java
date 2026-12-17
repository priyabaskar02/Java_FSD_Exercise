package com.ridehailing.model.common;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

/** The city the app serves, plus hotspot / congestion / peak-hour rules. */
public final class ServiceArea {
    private ServiceArea() { }

    public static final double MIN_LAT = 12.80;
    public static final double MAX_LAT = 13.20;
    public static final double MIN_LON = 80.00;
    public static final double MAX_LON = 80.32;

    private static final double HOTSPOT_RADIUS_KM = 1.5;
    private static final double CONGESTED_RADIUS_KM = 3.0;

    private static final List<Location> HOTSPOTS = List.of(
            ChennaiPlaces.CHENNAI_CENTRAL, ChennaiPlaces.KOYAMBEDU, ChennaiPlaces.CHENNAI_AIRPORT);
    private static final List<Location> CONGESTED_ZONES = List.of(
            ChennaiPlaces.T_NAGAR, ChennaiPlaces.KOYAMBEDU, ChennaiPlaces.PERUNGUDI, ChennaiPlaces.SHOLINGANALLUR);

    public static boolean contains(Location l) {
        return l.getLatitude() >= MIN_LAT && l.getLatitude() <= MAX_LAT
                && l.getLongitude() >= MIN_LON && l.getLongitude() <= MAX_LON;
    }

    public static boolean isHotspot(Location l) {
        return HOTSPOTS.stream().anyMatch(h -> l.isWithinKm(h, HOTSPOT_RADIUS_KM));
    }

    public static boolean isCongested(Location l) {
        return CONGESTED_ZONES.stream().anyMatch(z -> l.isWithinKm(z, CONGESTED_RADIUS_KM));
    }

    /** Peak hours: 8:00-11:00 and 17:00-21:00. */
    public static boolean isPeakHour(LocalDateTime time) {
        LocalTime t = time.toLocalTime();
        boolean morning = !t.isBefore(LocalTime.of(8, 0)) && t.isBefore(LocalTime.of(11, 0));
        boolean evening = !t.isBefore(LocalTime.of(17, 0)) && t.isBefore(LocalTime.of(21, 0));
        return morning || evening;
    }
}
