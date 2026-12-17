package com.ridehailing.model.vehicle;

import com.ridehailing.model.common.Money;

import java.util.regex.Pattern;

/** Abstract vehicle. Subclasses only supply the rate card; the fare formula lives here once. */
public abstract class Vehicle {
    private static final Pattern PLATE = Pattern.compile("TN-\\d{2}-[A-Z]{1,2}-\\d{4}");

    private final String registrationNumber;
    private final String model;
    private final String colour;

    protected Vehicle(String registrationNumber, String model) {
        this(registrationNumber, model, "White"); // constructor chaining
    }

    protected Vehicle(String registrationNumber, String model, String colour) {
        if (registrationNumber == null || !PLATE.matcher(registrationNumber).matches()) {
            throw new IllegalArgumentException("Not a Tamil Nadu number plate (TN-09-AB-1234): " + registrationNumber);
        }
        if (model == null || model.isBlank()) {
            throw new IllegalArgumentException("Vehicle model cannot be blank");
        }
        this.registrationNumber = registrationNumber;
        this.model = model;
        this.colour = (colour == null || colour.isBlank()) ? "White" : colour;
    }

    // ---- rate card supplied by subclasses ----
    public abstract VehicleType getType();
    public abstract Money baseFare();
    public abstract Money perKmRate();
    public abstract Money perMinuteRate();
    public abstract Money minimumFare();
    public abstract int seatCapacity();
    public abstract int averageSpeedKmph();
    public abstract int peakSpeedKmph();

    /** The heart of runtime polymorphism: written once, calls the overridden rate methods. */
    public final Money calculateBaseFare(double distanceKm, long minutes) {
        Money fare = baseFare()
                .plus(perKmRate().times(distanceKm))
                .plus(perMinuteRate().times((double) minutes));
        return fare.max(minimumFare());
    }

    /** Peak speed in peak hours; 60% of peak speed in a congested zone during peak. Rounded up, min 1. */
    public final long travelMinutes(double km, boolean peakHour, boolean congestedZone) {
        double speed = peakHour ? peakSpeedKmph() : averageSpeedKmph();
        if (peakHour && congestedZone) {
            speed = peakSpeedKmph() * 0.6;
        }
        long minutes = (long) Math.ceil(km / speed * 60.0 - 1e-9);
        return Math.max(1, minutes);
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public String getModel() {
        return model;
    }

    public String getColour() {
        return colour;
    }

    @Override
    public final boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Vehicle)) return false;
        return registrationNumber.equals(((Vehicle) o).registrationNumber);
    }

    @Override
    public final int hashCode() {
        return registrationNumber.hashCode();
    }

    @Override
    public String toString() {
        return getType().getDisplayName() + " " + model + " (" + registrationNumber + ", " + colour + ")";
    }
}
