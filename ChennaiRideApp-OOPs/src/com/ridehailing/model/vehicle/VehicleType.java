package com.ridehailing.model.vehicle;

import com.ridehailing.model.common.Money;

public enum VehicleType {
    BIKE("Bike", 1, 20, 25),
    AUTO("Auto", 3, 30, 30),
    CAB_ECONOMY("Cab Economy", 4, 30, 40),
    CAB_PREMIUM("Cab Premium", 6, 30, 50);

    private final String displayName;
    private final int seats;
    private final Money lateCancelFee;
    private final Money noShowFee;

    VehicleType(String displayName, int seats, long lateCancelFee, long noShowFee) {
        this.displayName = displayName;
        this.seats = seats;
        this.lateCancelFee = Money.of(lateCancelFee);
        this.noShowFee = Money.of(noShowFee);
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getSeats() {
        return seats;
    }

    public Money getLateCancelFee() {
        return lateCancelFee;
    }

    public Money getNoShowFee() {
        return noShowFee;
    }

    public boolean canCarry(int passengers) {
        return passengers >= 1 && passengers <= seats;
    }
}
