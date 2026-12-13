package com.ridehailing.model.ride;

import com.ridehailing.model.common.Money;
import com.ridehailing.model.vehicle.VehicleType;

import java.math.BigDecimal;

/** Immutable up-front price quote. captainEtaMinutes is -1 when no captain is nearby. */
public final class FareEstimate {
    private final VehicleType vehicleType;
    private final double distanceKm;
    private final long tripMinutes;
    private final BigDecimal surge;
    private final Money estimatedTotal;
    private final long captainEtaMinutes;

    public FareEstimate(VehicleType vehicleType, double distanceKm, long tripMinutes, BigDecimal surge,
                        Money estimatedTotal, long captainEtaMinutes) {
        this.vehicleType = vehicleType;
        this.distanceKm = distanceKm;
        this.tripMinutes = tripMinutes;
        this.surge = surge;
        this.estimatedTotal = estimatedTotal;
        this.captainEtaMinutes = captainEtaMinutes;
    }

    public VehicleType getVehicleType() { return vehicleType; }
    public double getDistanceKm() { return distanceKm; }
    public long getTripMinutes() { return tripMinutes; }
    public BigDecimal getSurge() { return surge; }
    public Money getEstimatedTotal() { return estimatedTotal; }
    public long getCaptainEtaMinutes() { return captainEtaMinutes; }
}
