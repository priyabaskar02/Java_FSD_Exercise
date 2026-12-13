package com.ridehailing.model.common;

/** Immutable named point. Equality is by coordinates only (the name is a label). */
public final class Location {
    private static final double EARTH_RADIUS_KM = 6371.0;

    private final String name;
    private final double latitude;
    private final double longitude;

    public Location(String name, double latitude, double longitude) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Location name cannot be blank");
        }
        if (latitude < -90 || latitude > 90 || longitude < -180 || longitude > 180) {
            throw new IllegalArgumentException("Invalid coordinates: " + latitude + ", " + longitude);
        }
        this.name = name;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public String getName() {
        return name;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    /** Straight-line distance in km (haversine formula). */
    public double distanceTo(Location other) {
        if (other == null) {
            throw new IllegalArgumentException("Location is required");
        }
        double lat1 = Math.toRadians(latitude);
        double lat2 = Math.toRadians(other.latitude);
        double dLat = lat2 - lat1;
        double dLon = Math.toRadians(other.longitude - longitude);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(lat1) * Math.cos(lat2) * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return EARTH_RADIUS_KM * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }

    public boolean isWithinKm(Location other, double km) {
        return distanceTo(other) <= km;
    }

    public boolean isWithinMeters(Location other, double meters) {
        return distanceTo(other) * 1000.0 <= meters;
    }

    /** A point 'fraction' (0..1) of the way from here to dest. */
    public Location pointTowards(Location dest, double fraction, String newName) {
        if (dest == null) {
            throw new IllegalArgumentException("Destination is required");
        }
        if (fraction < 0 || fraction > 1) {
            throw new IllegalArgumentException("Fraction must be between 0 and 1");
        }
        return new Location(newName,
                latitude + (dest.latitude - latitude) * fraction,
                longitude + (dest.longitude - longitude) * fraction);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Location)) return false;
        Location l = (Location) o;
        return Double.compare(latitude, l.latitude) == 0 && Double.compare(longitude, l.longitude) == 0;
    }

    @Override
    public int hashCode() {
        return 31 * Double.hashCode(latitude) + Double.hashCode(longitude);
    }

    @Override
    public String toString() {
        return name;
    }
}
