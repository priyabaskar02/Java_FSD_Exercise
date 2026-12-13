package com.ridehailing.service;

import com.ridehailing.model.common.Location;
import com.ridehailing.model.common.Money;
import com.ridehailing.model.common.ServiceArea;
import com.ridehailing.model.ride.FareReceipt;
import com.ridehailing.model.vehicle.Auto;
import com.ridehailing.model.vehicle.Bike;
import com.ridehailing.model.vehicle.CabEconomy;
import com.ridehailing.model.vehicle.CabPremium;
import com.ridehailing.model.vehicle.Vehicle;
import com.ridehailing.model.vehicle.VehicleType;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.Map;

public class FareService {
    public static final BigDecimal MAX_SURGE = new BigDecimal("2.0");
    public static final long FREE_WAITING_MINUTES = 3;
    public static final int NIGHT_PERCENT = 20;
    public static final String COUPON_FIRSTRIDE = "FIRSTRIDE";
    private static final Money FIRSTRIDE_DISCOUNT = Money.of(50);
    private static final Money FIRSTRIDE_MIN_TRIP_FARE = Money.of(100);

    /** Dummy vehicles that only carry each type's rate card (used for estimates). */
    private final Map<VehicleType, Vehicle> rateCard = new EnumMap<>(VehicleType.class);

    public FareService() {
        rateCard.put(VehicleType.BIKE, new Bike("TN-00-RC-0001", "Rate card"));
        rateCard.put(VehicleType.AUTO, new Auto("TN-00-RC-0002", "Rate card"));
        rateCard.put(VehicleType.CAB_ECONOMY, new CabEconomy("TN-00-RC-0003", "Rate card"));
        rateCard.put(VehicleType.CAB_PREMIUM, new CabPremium("TN-00-RC-0004", "Rate card"));
    }

    public Vehicle rateCardFor(VehicleType type) {
        return rateCard.get(type);
    }

    public static boolean isKnownCoupon(String code) {
        return code != null && COUPON_FIRSTRIDE.equalsIgnoreCase(code.trim());
    }

    /** Trip starting from 11 PM up to (not including) 5 AM. */
    public static boolean isNight(LocalDateTime start) {
        int hour = start.getHour();
        return hour >= 23 || hour < 5;
    }

    /** Surge multiplier, rounded to 1 decimal (HALF_UP) and capped at 2.0. */
    public BigDecimal computeSurge(Location pickup, LocalDateTime when, int openRequestsNearby, int freeCaptains) {
        BigDecimal surge = BigDecimal.ONE;
        if (ServiceArea.isPeakHour(when)) {
            surge = surge.add(new BigDecimal("0.1"));
            if (ServiceArea.isHotspot(pickup)) {
                surge = surge.add(new BigDecimal("0.3"));
            }
        }
        int demand = openRequestsNearby + 1;
        int supply = freeCaptains;
        if (supply <= 0) {
            surge = surge.add(new BigDecimal("0.5"));
        } else if (demand > supply) {
            BigDecimal extra = new BigDecimal("0.25")
                    .multiply(BigDecimal.valueOf(demand - supply))
                    .divide(BigDecimal.valueOf(supply), 6, RoundingMode.HALF_UP);
            surge = surge.add(extra);
        }
        surge = surge.setScale(1, RoundingMode.HALF_UP);
        return surge.min(MAX_SURGE);
    }

    /** Builds the immutable receipt from the ACTUAL distance and time. */
    public FareReceipt buildReceipt(Vehicle vehicle, double distanceKm, long minutes, long waitMinutes,
                                    BigDecimal surge, LocalDateTime tripStart, String couponCode,
                                    Money previousFees) {
        double km = Math.round(distanceKm * 100.0) / 100.0;

        Money base = vehicle.baseFare();
        Money distanceCharge = vehicle.perKmRate().times(km);
        Money timeCharge = vehicle.perMinuteRate().times((double) minutes);
        Money fareBeforeSurge = vehicle.calculateBaseFare(km, minutes); // polymorphic, written once in Vehicle
        Money topUp = fareBeforeSurge.minus(base.plus(distanceCharge).plus(timeCharge));

        Money waiting = Money.of(Math.max(0, waitMinutes - FREE_WAITING_MINUTES));
        Money surgeCharge = fareBeforeSurge.times(surge.subtract(BigDecimal.ONE));
        Money night = isNight(tripStart) ? fareBeforeSurge.plus(surgeCharge).percent(NIGHT_PERCENT) : Money.ZERO;
        Money tripFare = fareBeforeSurge.plus(waiting).plus(surgeCharge).plus(night);

        Money discount = Money.ZERO;
        String appliedCoupon = null;
        if (isKnownCoupon(couponCode) && !tripFare.isLessThan(FIRSTRIDE_MIN_TRIP_FARE)) {
            Money room = tripFare.isGreaterThan(vehicle.minimumFare())
                    ? tripFare.minus(vehicle.minimumFare()) : Money.ZERO; // never go below the minimum fare
            discount = FIRSTRIDE_DISCOUNT.min(room);
            if (!discount.isZero()) {
                appliedCoupon = COUPON_FIRSTRIDE;
            }
        }
        return new FareReceipt(vehicle.getType(), km, minutes, waitMinutes, surge, base, distanceCharge, timeCharge,
                topUp, waiting, surgeCharge, night, appliedCoupon, discount, previousFees);
    }
}
