package com.ridehailing.model.user;

import com.ridehailing.exception.CaptainBusyException;
import com.ridehailing.exception.CaptainNotEligibleException;
import com.ridehailing.model.common.Location;
import com.ridehailing.model.common.Money;
import com.ridehailing.model.vehicle.Vehicle;

import java.time.LocalDateTime;
import java.util.Locale;

public class Captain extends User {
    public static final Money CASH_DUES_LIMIT = Money.of(500);
    public static final double DEFAULT_MAX_TRIP_KM = 60.0;
    private static final int FLAG_MIN_RATINGS = 5;
    private static final double FLAG_BELOW_AVERAGE = 4.0;

    private static int lastId = 2000; // static ID counter

    private static synchronized String nextId() {
        return "CAP-" + (++lastId);
    }

    private final Vehicle vehicle; // composition: set once, never changes
    private CaptainStatus status = CaptainStatus.KYC_PENDING;
    private final double maxPreferredTripKm;
    private Money duesOwed;
    private int offersReceived;
    private int offersAccepted;
    private LocalDateTime availableFrom;
    private String currentRideId;

    /** Simple captain. */
    public Captain(String name, String phone, Vehicle vehicle, Location home) {
        this(name, phone, vehicle, home, DEFAULT_MAX_TRIP_KM);
    }

    /** Captain with a preferred maximum trip length. */
    public Captain(String name, String phone, Vehicle vehicle, Location home, double maxPreferredTripKm) {
        this(name, phone, vehicle, home, maxPreferredTripKm, 0, 0, Money.ZERO);
    }

    /** Existing captain bringing past ratings and opening dues. */
    public Captain(String name, String phone, Vehicle vehicle, Location home, double maxPreferredTripKm,
                   int pastRatingCount, int pastRatingTotal, Money openingDues) {
        super(nextId(), name, phone, home, pastRatingCount, pastRatingTotal);
        if (vehicle == null) {
            throw new IllegalArgumentException("A captain needs a vehicle");
        }
        if (maxPreferredTripKm <= 0) {
            throw new IllegalArgumentException("Preferred trip length must be positive");
        }
        this.vehicle = vehicle;
        this.maxPreferredTripKm = maxPreferredTripKm;
        this.duesOwed = openingDues;
    }

    @Override
    public String getRole() {
        return "Captain";
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public CaptainStatus getStatus() {
        return status;
    }

    public double getMaxPreferredTripKm() {
        return maxPreferredTripKm;
    }

    public Money getDuesOwed() {
        return duesOwed;
    }

    public LocalDateTime getAvailableFrom() {
        return availableFrom;
    }

    public String getCurrentRideId() {
        return currentRideId;
    }

    // ---- life cycle ----
    public void verifyKyc() {
        if (status != CaptainStatus.KYC_PENDING) {
            throw new IllegalStateException(getName() + " is already KYC verified");
        }
        status = CaptainStatus.OFFLINE;
    }

    public void goOnline(Location where, LocalDateTime time) throws CaptainNotEligibleException {
        if (status == CaptainStatus.KYC_PENDING) {
            throw new CaptainNotEligibleException(getName() + " cannot go online: KYC is pending");
        }
        if (status != CaptainStatus.OFFLINE) {
            throw new CaptainNotEligibleException(getName() + " is already online");
        }
        moveTo(where);
        status = CaptainStatus.AVAILABLE;
        availableFrom = time;
    }

    public void goOffline() throws CaptainBusyException {
        if (status == CaptainStatus.ON_RIDE) {
            throw new CaptainBusyException(getName() + " is on a ride and cannot go offline");
        }
        if (status == CaptainStatus.AVAILABLE) {
            status = CaptainStatus.OFFLINE;
        }
    }

    public void receiveOffer() {
        offersReceived++;
    }

    public void acceptRide(String rideId, LocalDateTime time) throws CaptainBusyException {
        if (status != CaptainStatus.AVAILABLE) {
            throw new CaptainBusyException(getName() + " cannot accept a ride while " + status.getLabel());
        }
        status = CaptainStatus.ON_RIDE;
        currentRideId = rideId;
        offersAccepted++;
    }

    public void reachPickup(Location pickup) {
        if (status != CaptainStatus.ON_RIDE) {
            throw new IllegalStateException(getName() + " has no ride to drive for");
        }
        moveTo(pickup);
    }

    public void finishRide(Location where, LocalDateTime time) {
        if (status != CaptainStatus.ON_RIDE) {
            throw new IllegalStateException(getName() + " is not on a ride");
        }
        moveTo(where);
        status = CaptainStatus.AVAILABLE;
        availableFrom = time;
        currentRideId = null;
    }

    // ---- money ----
    public void addDues(Money amount) {
        duesOwed = duesOwed.plus(amount);
    }

    public void settleDues() {
        duesOwed = Money.ZERO;
    }

    /** Blocked from cash rides once dues are ABOVE the limit. */
    public boolean isBlockedForCash() {
        return duesOwed.isGreaterThan(CASH_DUES_LIMIT);
    }

    // ---- quality ----
    public boolean isFlagged() {
        return getRatingCount() >= FLAG_MIN_RATINGS && getAverageRating() < FLAG_BELOW_AVERAGE;
    }

    public double getAcceptanceRate() {
        return offersReceived == 0 ? 100.0 : offersAccepted * 100.0 / offersReceived;
    }

    public int getOffersReceived() {
        return offersReceived;
    }

    public int getOffersAccepted() {
        return offersAccepted;
    }

    @Override
    public String toString() {
        return String.format(Locale.US, "%s %s (%s)", getId(), getName(), vehicle.getType().getDisplayName());
    }
}
