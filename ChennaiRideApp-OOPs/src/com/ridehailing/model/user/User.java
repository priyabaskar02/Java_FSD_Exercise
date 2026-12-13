package com.ridehailing.model.user;

import com.ridehailing.model.common.Location;

import java.util.regex.Pattern;

/** Abstract base of Customer and Captain. Entity equality is by id. */
public abstract class User {
    private static final Pattern PHONE = Pattern.compile("\\+91 \\d{5} \\d{5}");

    private final String id;
    private final String name;
    private final String phone;
    private Location location;
    private int ratingCount;
    private int ratingTotal;

    protected User(String id, String name, String phone, Location location) {
        this(id, name, phone, location, 0, 0);
    }

    protected User(String id, String name, String phone, Location location, int ratingCount, int ratingTotal) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be blank");
        }
        if (phone == null || !PHONE.matcher(phone).matches()) {
            throw new IllegalArgumentException("Phone must look like +91 98401 23456: " + phone);
        }
        if (location == null) {
            throw new IllegalArgumentException("Location is required");
        }
        if (ratingCount < 0 || ratingTotal < ratingCount || ratingTotal > 5 * ratingCount) {
            throw new IllegalArgumentException("Inconsistent past ratings");
        }
        this.id = id;
        this.name = name.trim();
        this.phone = phone;
        this.location = location;
        this.ratingCount = ratingCount;
        this.ratingTotal = ratingTotal;
    }

    public abstract String getRole();

    /** Only subclasses may move a user. */
    protected final void moveTo(Location newLocation) {
        if (newLocation == null) {
            throw new IllegalArgumentException("Location is required");
        }
        this.location = newLocation;
    }

    public void receiveRating(int stars) {
        if (stars < 1 || stars > 5) {
            throw new IllegalArgumentException("Stars must be between 1 and 5");
        }
        ratingCount++;
        ratingTotal += stars;
    }

    public double getAverageRating() {
        return ratingCount == 0 ? 0.0 : (double) ratingTotal / ratingCount;
    }

    public int getRatingCount() {
        return ratingCount;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public Location getLocation() {
        return location;
    }

    @Override
    public final boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof User)) return false;
        return id.equals(((User) o).id);
    }

    @Override
    public final int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return getRole() + " " + id + " " + name;
    }
}
