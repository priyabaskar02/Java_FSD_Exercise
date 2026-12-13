package com.ridehailing.model.vehicle;

/** Abstract middle level of the multilevel chain Vehicle -> Cab -> CabEconomy / CabPremium. */
public abstract class Cab extends Vehicle {
    protected Cab(String registrationNumber, String model) {
        super(registrationNumber, model);
    }

    protected Cab(String registrationNumber, String model, String colour) {
        super(registrationNumber, model, colour);
    }

    public abstract int luggageCapacity();

    public boolean hasAirConditioning() {
        return true;
    }

    @Override public int averageSpeedKmph() { return 40; }
    @Override public int peakSpeedKmph() { return 32; }

    @Override
    public String toString() {
        return super.toString() + " [AC=" + (hasAirConditioning() ? "yes" : "no")
                + ", luggage=" + luggageCapacity() + "]";
    }
}
