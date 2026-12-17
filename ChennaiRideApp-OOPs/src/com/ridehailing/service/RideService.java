package com.ridehailing.service;

import com.ridehailing.exception.ActiveRideExistsException;
import com.ridehailing.exception.InvalidBookingException;
import com.ridehailing.exception.InvalidOtpException;
import com.ridehailing.exception.InvalidRideStatusException;
import com.ridehailing.exception.NoCaptainAvailableException;
import com.ridehailing.exception.OutOfServiceAreaException;
import com.ridehailing.exception.PaymentPendingException;
import com.ridehailing.exception.RideHailingException;
import com.ridehailing.model.common.Location;
import com.ridehailing.model.common.Money;
import com.ridehailing.model.common.ServiceArea;
import com.ridehailing.model.payment.Payable;
import com.ridehailing.model.payment.PaymentMethod;
import com.ridehailing.model.payment.PaymentStatus;
import com.ridehailing.model.ride.CancellationReason;
import com.ridehailing.model.ride.FareEstimate;
import com.ridehailing.model.ride.FareReceipt;
import com.ridehailing.model.ride.OutstandingFee;
import com.ridehailing.model.ride.Ride;
import com.ridehailing.model.ride.RideRequest;
import com.ridehailing.model.ride.RideStatus;
import com.ridehailing.model.user.Captain;
import com.ridehailing.model.user.Customer;
import com.ridehailing.model.user.User;
import com.ridehailing.model.vehicle.Vehicle;
import com.ridehailing.model.vehicle.VehicleType;
import com.ridehailing.notification.Notifier;
import com.ridehailing.notification.RideEvent;
import com.ridehailing.time.SimulatedClock;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

/** Orchestrates the whole ride: book -> assign -> arrive -> start -> end -> pay, plus cancellations. */
public class RideService {
    public static final double MIN_TRIP_KM = 0.5;
    public static final double MAX_TRIP_KM = 60.0;
    public static final double PICKUP_TOLERANCE_KM = 1.0;
    public static final double DEMAND_RADIUS_KM = 3.0;
    public static final Duration FREE_CANCEL_WINDOW = Duration.ofMinutes(2);
    public static final Duration NO_SHOW_WAIT = Duration.ofMinutes(5);

    private final SimulatedClock clock;
    private final FareService fareService;
    private final CaptainService captainService;
    private final MatchingService matchingService;
    private final PaymentService paymentService;
    private final EarningsService earningsService;
    private final List<Notifier> notifiers;
    private final Random otpRandom;
    private final Map<String, Ride> rides = new LinkedHashMap<>();

    public RideService(SimulatedClock clock, FareService fareService, CaptainService captainService,
                       MatchingService matchingService, PaymentService paymentService,
                       EarningsService earningsService, List<Notifier> notifiers, Random otpRandom) {
        this.clock = clock;
        this.fareService = fareService;
        this.captainService = captainService;
        this.matchingService = matchingService;
        this.paymentService = paymentService;
        this.earningsService = earningsService;
        this.notifiers = new ArrayList<>(notifiers);
        this.otpRandom = otpRandom;
    }

    // =============================================================== estimates

    /** Fare estimates for every vehicle type for one trip. */
    public List<FareEstimate> estimates(Location pickup, Location drop)
            throws OutOfServiceAreaException, InvalidBookingException {
        validateTrip(pickup, drop);
        List<FareEstimate> result = new ArrayList<>();
        for (VehicleType type : VehicleType.values()) {
            result.add(estimateFor(pickup, drop, type));
        }
        return result;
    }

    private FareEstimate estimateFor(Location pickup, Location drop, VehicleType type) {
        LocalDateTime now = clock.now();
        double km = pickup.distanceTo(drop);
        boolean peak = ServiceArea.isPeakHour(now);
        boolean congested = ServiceArea.isCongested(pickup) || ServiceArea.isCongested(drop);
        Vehicle rate = fareService.rateCardFor(type);
        long minutes = rate.travelMinutes(km, peak, congested);

        List<Captain> free = captainService.freeCaptainsNear(pickup, type, now, MatchingService.MATCH_RADIUS_KM);
        BigDecimal surge = fareService.computeSurge(pickup, now, openRequestsNear(pickup), free.size());
        FareReceipt quote = fareService.buildReceipt(rate, km, minutes, 0, surge, now, null, Money.ZERO);

        long eta = -1;
        if (!free.isEmpty()) {
            double nearest = Double.MAX_VALUE;
            for (Captain c : free) {
                nearest = Math.min(nearest, c.getLocation().distanceTo(pickup));
            }
            eta = rate.travelMinutes(nearest, peak, ServiceArea.isCongested(pickup));
        }
        return new FareEstimate(type, km, minutes, surge, quote.total(), eta);
    }

    // =============================================================== booking (overloaded)

    /** No payment method given: defaults to Cash. */
    public Ride bookRide(Customer customer, Location pickup, Location drop, VehicleType type, int passengers)
            throws RideHailingException {
        return bookRide(customer, pickup, drop, type, passengers, PaymentMethod.CASH);
    }

    public Ride bookRide(Customer customer, Location pickup, Location drop, VehicleType type, int passengers,
                         PaymentMethod method) throws RideHailingException {
        return bookRide(customer, pickup, drop, type, passengers, method, null);
    }

    public Ride bookRide(Customer customer, Location pickup, Location drop, VehicleType type, int passengers,
                         PaymentMethod method, String couponCode) throws RideHailingException {
        validateTrip(pickup, drop);                                                          // rules 1, 2
        for (Ride r : customer.getRideHistory()) {
            if (r.getStatus().isActive()) {                                                  // rule 3
                throw new ActiveRideExistsException(customer.getName() + " already has an active ride (" + r.getId() + ")");
            }
        }
        for (Ride r : customer.getRideHistory()) {
            if (r.getStatus() == RideStatus.PAYMENT_PENDING) {                               // rule 4
                throw new PaymentPendingException(customer.getName() + " must first pay for " + r.getId()
                        + " (" + r.getReceipt().total() + " pending)");
            }
        }
        if (!type.canCarry(passengers)) {                                                    // rule 5
            throw new InvalidBookingException(type.getDisplayName() + " seats " + type.getSeats()
                    + ", but " + passengers + " passenger(s) requested");
        }
        if (!customer.getLocation().isWithinKm(pickup, PICKUP_TOLERANCE_KM)) {               // rule 6
            throw new InvalidBookingException(String.format(Locale.US,
                    "Pickup %s is %.1f km from %s's current location (max %.0f km)", pickup,
                    customer.getLocation().distanceTo(pickup), customer.getName(), PICKUP_TOLERANCE_KM));
        }
        if (couponCode != null) {                                                            // rule 7
            if (!FareService.isKnownCoupon(couponCode)) {
                throw new InvalidBookingException("Unknown coupon: " + couponCode);
            }
            if (customer.hasUsedCoupon(couponCode)) {
                throw new InvalidBookingException("Coupon " + couponCode.toUpperCase() + " was already used by "
                        + customer.getName());
            }
        }

        LocalDateTime now = clock.now();
        FareEstimate estimate = estimateFor(pickup, drop, type);
        String otp = String.format(Locale.US, "%04d", 1000 + otpRandom.nextInt(9000));
        RideRequest request = new RideRequest(customer, pickup, drop, type, passengers, method, couponCode, now);
        Ride ride = new Ride(request, estimate.getSurge(), estimate, otp, now); // surge locked here
        rides.put(ride.getId(), ride);
        customer.addToHistory(ride);
        notifyUser(customer, RideEvent.RIDE_REQUESTED, ride.getId() + ": looking for a " + type.getDisplayName()
                + " (surge x" + estimate.getSurge().toPlainString() + ")");
        return ride;
    }

    private void validateTrip(Location pickup, Location drop) throws OutOfServiceAreaException, InvalidBookingException {
        if (!ServiceArea.contains(pickup)) {
            throw new OutOfServiceAreaException("Pickup " + pickup + " is outside the Chennai Metro service area");
        }
        if (!ServiceArea.contains(drop)) {
            throw new OutOfServiceAreaException("Drop " + drop + " is outside the Chennai Metro service area");
        }
        double km = pickup.distanceTo(drop);
        if (km < MIN_TRIP_KM || km > MAX_TRIP_KM) {
            throw new InvalidBookingException(String.format(Locale.US,
                    "Trip of %.1f km is not allowed (between %.1f and %.0f km)", km, MIN_TRIP_KM, MAX_TRIP_KM));
        }
    }

    private int openRequestsNear(Location pickup) {
        int count = 0;
        for (Ride r : rides.values()) {
            if (r.getStatus() == RideStatus.REQUESTED
                    && r.getRequest().getPickup().isWithinKm(pickup, DEMAND_RADIUS_KM)) {
                count++;
            }
        }
        return count;
    }

    // =============================================================== matching

    public Captain dispatchAndAssign(Ride ride) throws RideHailingException {
        try {
            Captain captain = matchingService.dispatch(ride, clock.now());
            Customer customer = ride.getRequest().getCustomer();
            notifyUser(customer, RideEvent.CAPTAIN_ASSIGNED, captain.getName() + " ("
                    + captain.getVehicle().getModel() + " " + captain.getVehicle().getRegistrationNumber()
                    + ") is coming, ETA " + ride.getEta().toLocalTime() + ". Your OTP is "
                    + ride.revealOtpTo(customer));
            notifyUser(captain, RideEvent.CAPTAIN_ASSIGNED, "New ride " + ride.getId() + ": pick up "
                    + customer.getName() + " at " + ride.getRequest().getPickup());
            return captain;
        } catch (NoCaptainAvailableException e) {
            notifyUser(ride.getRequest().getCustomer(), RideEvent.RIDE_CANCELLED,
                    ride.getId() + " cancelled: " + e.getMessage());
            throw e;
        }
    }

    // =============================================================== the trip

    public void captainArrives(Ride ride) throws RideHailingException {
        LocalDateTime now = clock.now();
        ride.checkArrivalTime(now);                                  // "no teleporting"
        ride.getCaptain().reachPickup(ride.getRequest().getPickup());
        ride.markArrived(now);
        notifyUser(ride.getRequest().getCustomer(), RideEvent.CAPTAIN_ARRIVED,
                ride.getCaptain().getName() + " has arrived at " + ride.getRequest().getPickup());
    }

    public void startTrip(Ride ride, String otp) throws RideHailingException {
        LocalDateTime now = clock.now();
        Location pickup = ride.getRequest().getPickup();
        Location drop = ride.getRequest().getDrop();
        long minutes = ride.getCaptain().getVehicle().travelMinutes(pickup.distanceTo(drop),
                ServiceArea.isPeakHour(now), ServiceArea.isCongested(pickup) || ServiceArea.isCongested(drop));
        try {
            ride.start(otp, now, minutes);
        } catch (InvalidOtpException e) {
            if (ride.getStatus() == RideStatus.CANCELLED) {          // 3rd wrong OTP: system cancelled the ride
                releaseCaptain(ride, now);
                notifyUser(ride.getRequest().getCustomer(), RideEvent.RIDE_CANCELLED,
                        ride.getId() + " cancelled automatically after 3 wrong OTPs (no fee)");
                notifyUser(ride.getCaptain(), RideEvent.RIDE_CANCELLED, ride.getId() + " cancelled: wrong OTP x3");
            }
            throw e;
        }
        notifyUser(ride.getRequest().getCustomer(), RideEvent.RIDE_STARTED, "Trip started, expected drop "
                + ride.getExpectedDropAt().toLocalTime());
    }

    public void changeDestination(Ride ride, Location newDrop) throws RideHailingException {
        LocalDateTime now = clock.now();
        if (!ServiceArea.contains(newDrop)) {
            throw new OutOfServiceAreaException("New drop " + newDrop + " is outside the Chennai Metro service area");
        }
        Location here = ride.positionAt(now);
        long minutes = ride.getCaptain().getVehicle().travelMinutes(here.distanceTo(newDrop),
                ServiceArea.isPeakHour(now), ServiceArea.isCongested(newDrop));
        ride.changeDestination(newDrop, now, minutes);
        notifyUser(ride.getRequest().getCustomer(), RideEvent.DESTINATION_CHANGED,
                "New destination " + newDrop + ", expected drop " + ride.getExpectedDropAt().toLocalTime());
    }

    /** Normal end of trip: captain reaches the drop; receipt is generated. */
    public FareReceipt reachDestination(Ride ride) throws RideHailingException {
        ride.reachDestination(clock.now());
        return finishTrip(ride);
    }

    /** Customer asks to stop right here; they only pay for what was travelled. */
    public FareReceipt endRideEarly(Ride ride) throws RideHailingException {
        ride.endEarly(clock.now());
        return finishTrip(ride);
    }

    private FareReceipt finishTrip(Ride ride) throws RideHailingException {
        LocalDateTime now = clock.now();
        Captain captain = ride.getCaptain();
        Customer customer = ride.getRequest().getCustomer();
        captain.finishRide(ride.getDrop(), now);
        customer.updateLocation(ride.getDrop());

        List<OutstandingFee> fees = customer.getOutstandingFees();
        FareReceipt receipt = fareService.buildReceipt(captain.getVehicle(), ride.actualDistanceKm(),
                ride.actualMinutes(), ride.waitingMinutes(), ride.getSurge(), ride.getStartedAt(),
                ride.getRequest().getCouponCode(), customer.totalOutstandingFees());
        ride.attachReceipt(receipt, fees);
        notifyUser(customer, RideEvent.TRIP_ENDED, "You have reached " + ride.getDrop() + ". Amount due "
                + receipt.total());
        return receipt;
    }

    // =============================================================== payment

    public PaymentStatus payRide(Ride ride) throws RideHailingException {
        return payRide(ride, ride.getRequest().getPaymentMethod());
    }

    /** Pay (or retry) with any method. A completed ride can never be paid twice. */
    public PaymentStatus payRide(Ride ride, PaymentMethod method) throws RideHailingException {
        if (ride.getStatus() != RideStatus.IN_PROGRESS && ride.getStatus() != RideStatus.PAYMENT_PENDING) {
            throw new InvalidRideStatusException("Nothing to pay: " + ride.getId() + " is "
                    + ride.getStatus().getLabel());
        }
        if (ride.getReceipt() == null) {
            throw new InvalidRideStatusException("The trip of " + ride.getId() + " has not ended yet");
        }
        LocalDateTime now = clock.now();
        Customer customer = ride.getRequest().getCustomer();
        FareReceipt receipt = ride.getReceipt();

        Payable payable = paymentService.create(method, customer, now);
        PaymentStatus status = paymentService.collect(payable, receipt.total()); // dynamic dispatch
        if (status == PaymentStatus.SUCCESS) {
            ride.complete(method, now);
            earningsService.recordPayment(ride, method, now);
            customer.settleFees(ride.getAppliedFees());
            if (receipt.getCouponCode() != null) {
                customer.markCouponUsed(receipt.getCouponCode());
            }
            notifyUser(customer, RideEvent.PAYMENT_SUCCESS, payable.resultMessage());
            notifyUser(customer, RideEvent.RIDE_COMPLETED, ride.getId() + " completed. Thank you for riding!");
            notifyUser(ride.getCaptain(), RideEvent.RIDE_COMPLETED, ride.getId() + " completed ("
                    + method.getLabel() + ")");
        } else {
            ride.markPaymentPending(method, now, payable.resultMessage());
            notifyUser(customer, RideEvent.PAYMENT_FAILED, payable.resultMessage()
                    + ". Please retry with any payment method.");
        }
        return status;
    }

    // =============================================================== cancellations

    /** Customer cancels. Fee rules: free while searching or within 2 minutes of assignment. */
    public Money customerCancels(Ride ride) throws RideHailingException {
        LocalDateTime now = clock.now();
        Customer customer = ride.getRequest().getCustomer();
        VehicleType type = ride.getRequest().getVehicleType();

        Money fee = Money.ZERO;
        if (ride.getStatus() == RideStatus.CAPTAIN_ARRIVED) {
            fee = type.getLateCancelFee();
        } else if (ride.getStatus() == RideStatus.CAPTAIN_ASSIGNED
                && Duration.between(ride.getAssignedAt(), now).compareTo(FREE_CANCEL_WINDOW) > 0) {
            fee = type.getLateCancelFee();
        }
        Captain captain = ride.getCaptain();
        ride.cancel(CancellationReason.CUSTOMER_CHANGED_PLANS, CancellationReason.Party.CUSTOMER, fee, now);
        if (!fee.isZero()) {
            customer.addOutstandingFee(new OutstandingFee(fee, captain, ride.getId(),
                    CancellationReason.CUSTOMER_CHANGED_PLANS, now));
        }
        releaseCaptain(ride, now);
        notifyUser(customer, RideEvent.RIDE_CANCELLED, ride.getId() + " cancelled. "
                + (fee.isZero() ? "No fee." : "Fee " + fee + " will be added to your next ride."));
        if (captain != null) {
            notifyUser(captain, RideEvent.RIDE_CANCELLED, ride.getId() + " cancelled by the customer");
        }
        return fee;
    }

    /** Captain waited 5+ minutes at the pickup and the customer never came. */
    public Money reportNoShow(Ride ride) throws RideHailingException {
        LocalDateTime now = clock.now();
        if (ride.getStatus() != RideStatus.CAPTAIN_ARRIVED) {
            throw new InvalidRideStatusException("A no-show can only be reported after the captain has arrived; "
                    + ride.getId() + " is " + ride.getStatus().getLabel());
        }
        Duration waited = Duration.between(ride.getArrivedAt(), now);
        if (waited.compareTo(NO_SHOW_WAIT) < 0) {
            throw new InvalidRideStatusException("Captain must wait 5 minutes before reporting a no-show (waited "
                    + waited.toMinutes() + ")");
        }
        Customer customer = ride.getRequest().getCustomer();
        Captain captain = ride.getCaptain();
        Money fee = ride.getRequest().getVehicleType().getNoShowFee();
        ride.cancel(CancellationReason.CUSTOMER_NO_SHOW, CancellationReason.Party.CAPTAIN, fee, now);
        customer.addOutstandingFee(new OutstandingFee(fee, captain, ride.getId(),
                CancellationReason.CUSTOMER_NO_SHOW, now));
        releaseCaptain(ride, now);
        notifyUser(customer, RideEvent.RIDE_CANCELLED, ride.getId() + " cancelled: you did not show up. No-show fee "
                + fee + " will be added to your next ride.");
        return fee;
    }

    /** Captain cancels after accepting: free for the customer, ride goes back to matching without that captain. */
    public Captain captainCancels(Ride ride) throws RideHailingException {
        LocalDateTime now = clock.now();
        Captain captain = ride.getCaptain();
        ride.captainWithdraws(captain, now);
        captain.finishRide(captain.getLocation(), now);
        notifyUser(ride.getRequest().getCustomer(), RideEvent.RIDE_REQUESTED,
                captain.getName() + " had to cancel. Finding you another captain...");
        return dispatchAndAssign(ride);
    }

    private void releaseCaptain(Ride ride, LocalDateTime now) {
        Captain captain = ride.getCaptain();
        if (captain != null) {
            captain.finishRide(captain.getLocation(), now);
        }
    }

    // =============================================================== queries / notifications

    public Ride findRide(String id) {
        return rides.get(id);
    }

    public List<Ride> allRides() {
        return Collections.unmodifiableList(new ArrayList<>(rides.values()));
    }

    public List<Ride> ridesWithStatus(RideStatus status) {
        List<Ride> result = new ArrayList<>();
        for (Ride r : rides.values()) {
            if (r.getStatus() == status) {
                result.add(r);
            }
        }
        return result;
    }

    /** The service never asks which kind of Notifier it holds. */
    private void notifyUser(User recipient, RideEvent event, String message) {
        for (Notifier n : notifiers) {
            if (n.handles(event)) {
                n.notify(recipient, event, message);
            }
        }
    }
}
