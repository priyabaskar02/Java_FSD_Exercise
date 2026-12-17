package com.ridehailing.service;

import com.ridehailing.exception.CaptainBusyException;
import com.ridehailing.exception.InvalidRideStatusException;
import com.ridehailing.exception.NoCaptainAvailableException;
import com.ridehailing.exception.RideHailingException;
import com.ridehailing.model.common.Location;
import com.ridehailing.model.common.ServiceArea;
import com.ridehailing.model.payment.PaymentMethod;
import com.ridehailing.model.ride.CancellationReason;
import com.ridehailing.model.ride.Ride;
import com.ridehailing.model.common.Money;
import com.ridehailing.model.user.Captain;
import com.ridehailing.model.user.CaptainStatus;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class MatchingService {
    public static final double MATCH_RADIUS_KM = 7.5;
    public static final int MAX_REJECTIONS = 3;

    private final CaptainService captainService;

    public MatchingService(CaptainService captainService) {
        this.captainService = captainService;
    }

    /** null = eligible, otherwise a readable reason. All six rules from the handout live here. */
    public String ineligibilityReason(Captain c, Ride ride, LocalDateTime now) {
        Location pickup = ride.getRequest().getPickup();
        // 1. KYC verified, online and AVAILABLE
        if (c.getStatus() == CaptainStatus.KYC_PENDING) return "KYC pending";
        if (c.getStatus() == CaptainStatus.OFFLINE) return "offline";
        if (c.getStatus() == CaptainStatus.ON_RIDE) return "already on a ride";
        // 2. free since before "now"
        if (c.getAvailableFrom().isAfter(now)) {
            return "busy until " + c.getAvailableFrom().format(DateTimeFormatter.ofPattern("HH:mm"));
        }
        // 3. same vehicle type
        if (c.getVehicle().getType() != ride.getRequest().getVehicleType()) {
            return "drives a " + c.getVehicle().getType().getDisplayName();
        }
        // 4. within 7.5 km of the pickup
        double km = c.getLocation().distanceTo(pickup);
        if (km > MATCH_RADIUS_KM) {
            return String.format(Locale.US, "too far (%.1f km at %s)", km, c.getLocation());
        }
        // 5. not blocked for cash (only on cash rides)
        if (ride.getRequest().getPaymentMethod() == PaymentMethod.CASH && c.isBlockedForCash()) {
            return "blocked for cash rides (owes " + c.getDuesOwed() + ")";
        }
        // 6. has not already rejected or cancelled this ride
        if (ride.isExcluded(c)) return "already rejected / cancelled this ride";
        return null;
    }

    /**
     * Offers the ride to eligible captains, nearest first (ties by id).
     * Returns the captain who accepted. After 3 rejections or when nobody is left,
     * the ride is cancelled (NO_CAPTAIN_AVAILABLE) and NoCaptainAvailableException is thrown.
     */
    public Captain dispatch(Ride ride, LocalDateTime now) throws NoCaptainAvailableException,
            InvalidRideStatusException {
        Location pickup = ride.getRequest().getPickup();
        double tripKm = pickup.distanceTo(ride.getRequest().getDrop());

        List<Captain> eligible = new ArrayList<>();
        for (Captain c : captainService.all()) {
            String why = ineligibilityReason(c, ride, now);
            if (why == null) {
                eligible.add(c);
            } else if (c.getVehicle().getType() == ride.getRequest().getVehicleType()) {
                ride.addOfferLog("SKIPPED   " + c.getId() + " " + c.getName() + ": " + why);
            }
        }
        eligible.sort(Comparator.comparingDouble((Captain c) -> c.getLocation().distanceTo(pickup))
                .thenComparing(Captain::getId));

        int rejections = 0;
        for (Captain c : eligible) {
            double away = c.getLocation().distanceTo(pickup);
            c.receiveOffer();
            ride.addOfferLog(String.format(Locale.US, "OFFERED   %s %s (%.1f km away)", c.getId(), c.getName(), away));
            if (tripKm > c.getMaxPreferredTripKm()) {
                ride.recordRejection(c, String.format(Locale.US, "trip is %.1f km, prefers up to %.0f km",
                        tripKm, c.getMaxPreferredTripKm()));
                rejections++;
                if (rejections >= MAX_REJECTIONS) {
                    break;
                }
                continue;
            }
            try {
                long etaMinutes = c.getVehicle().travelMinutes(away, ServiceArea.isPeakHour(now),
                        ServiceArea.isCongested(pickup));
                c.acceptRide(ride.getId(), now);
                ride.assignCaptain(c, now, now.plusMinutes(etaMinutes));
                ride.addOfferLog(String.format(Locale.US, "ACCEPTED  %s %s (ETA %d min)", c.getId(), c.getName(),
                        etaMinutes));
                return c;
            } catch (CaptainBusyException e) {
                ride.addOfferLog("SKIPPED   " + c.getId() + " " + c.getName() + ": " + e.getMessage());
            } catch (RideHailingException e) {
                c.finishRide(c.getLocation(), now);
                ride.addOfferLog("SKIPPED   " + c.getId() + " " + c.getName() + ": " + e.getMessage());
            }
        }
        ride.cancel(CancellationReason.NO_CAPTAIN_AVAILABLE, CancellationReason.Party.SYSTEM, Money.ZERO, now);
        throw new NoCaptainAvailableException(rejections >= MAX_REJECTIONS
                ? "No captain accepted after " + MAX_REJECTIONS + " rejections"
                : "No eligible captain within " + MATCH_RADIUS_KM + " km of " + pickup);
    }
}
