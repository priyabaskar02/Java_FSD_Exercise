package com.ridehailing.model.ride;

import com.ridehailing.model.common.Money;
import com.ridehailing.model.vehicle.VehicleType;

import java.math.BigDecimal;
import java.util.Locale;

/**
 * Immutable itemised receipt. Only the line items are stored;
 * subtotal, GST and total are always CALCULATED from them, so they can never disagree.
 */
public final class FareReceipt {
    public static final int GST_PERCENT = 5;

    private final VehicleType vehicleType;
    private final double distanceKm;
    private final long minutes;
    private final long waitMinutes;
    private final BigDecimal surge;
    private final Money baseFare;
    private final Money distanceCharge;
    private final Money timeCharge;
    private final Money minimumTopUp;
    private final Money waitingCharge;
    private final Money surgeCharge;
    private final Money nightCharge;
    private final String couponCode; // null when no coupon was applied
    private final Money couponDiscount;
    private final Money previousFees;

    public FareReceipt(VehicleType vehicleType, double distanceKm, long minutes, long waitMinutes, BigDecimal surge,
                       Money baseFare, Money distanceCharge, Money timeCharge, Money minimumTopUp,
                       Money waitingCharge, Money surgeCharge, Money nightCharge,
                       String couponCode, Money couponDiscount, Money previousFees) {
        this.vehicleType = vehicleType;
        this.distanceKm = distanceKm;
        this.minutes = minutes;
        this.waitMinutes = waitMinutes;
        this.surge = surge;
        this.baseFare = baseFare;
        this.distanceCharge = distanceCharge;
        this.timeCharge = timeCharge;
        this.minimumTopUp = minimumTopUp;
        this.waitingCharge = waitingCharge;
        this.surgeCharge = surgeCharge;
        this.nightCharge = nightCharge;
        this.couponCode = couponCode;
        this.couponDiscount = couponDiscount;
        this.previousFees = previousFees;
    }

    public Money fareBeforeSurge() {
        return baseFare.plus(distanceCharge).plus(timeCharge).plus(minimumTopUp);
    }

    public Money tripFare() {
        return fareBeforeSurge().plus(waitingCharge).plus(surgeCharge).plus(nightCharge);
    }

    /** What the ride's captain earns from (before commission): trip fare minus coupon. */
    public Money rideAmount() {
        return tripFare().minus(couponDiscount);
    }

    public Money subtotal() {
        return rideAmount().plus(previousFees);
    }

    public Money gst() {
        return subtotal().percent(GST_PERCENT);
    }

    public Money total() {
        return subtotal().plus(gst());
    }

    public VehicleType getVehicleType() { return vehicleType; }
    public double getDistanceKm() { return distanceKm; }
    public long getMinutes() { return minutes; }
    public BigDecimal getSurge() { return surge; }
    public Money getCouponDiscount() { return couponDiscount; }
    public String getCouponCode() { return couponCode; }
    public Money getPreviousFees() { return previousFees; }
    public Money getWaitingCharge() { return waitingCharge; }
    public Money getSurgeCharge() { return surgeCharge; }
    public Money getNightCharge() { return nightCharge; }

    public String toText() {
        StringBuilder sb = new StringBuilder();
        String line = "  +--------------------------------------------------+\n";
        sb.append(line);
        sb.append(String.format(Locale.US, "  | FARE RECEIPT - %-33s |%n", vehicleType.getDisplayName()));
        sb.append(line);
        row(sb, "Base fare", baseFare);
        row(sb, String.format(Locale.US, "Distance %.2f km", distanceKm), distanceCharge);
        row(sb, "Time " + minutes + " min", timeCharge);
        if (!minimumTopUp.isZero()) row(sb, "Minimum fare top-up", minimumTopUp);
        if (!waitingCharge.isZero()) row(sb, "Waiting charge (" + waitMinutes + " min waited)", waitingCharge);
        if (!surgeCharge.isZero()) row(sb, "Surge x" + surge.toPlainString(), surgeCharge);
        if (!nightCharge.isZero()) row(sb, "Night charge (20%)", nightCharge);
        row(sb, "Trip fare", tripFare());
        if (!couponDiscount.isZero()) row(sb, "Coupon " + couponCode, couponDiscount, "-");
        if (!previousFees.isZero()) row(sb, "Previous cancellation/no-show fees", previousFees);
        row(sb, "Subtotal", subtotal());
        row(sb, "GST " + GST_PERCENT + "%", gst());
        row(sb, "TOTAL", total());
        sb.append(line.stripTrailing());
        return sb.toString();
    }

    private static void row(StringBuilder sb, String label, Money m) {
        row(sb, label, m, "");
    }

    private static void row(StringBuilder sb, String label, Money m, String sign) {
        sb.append(String.format(Locale.US, "  | %-34s %13s |%n", label, sign + m));
    }
}
