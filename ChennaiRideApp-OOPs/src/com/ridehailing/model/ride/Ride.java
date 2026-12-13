package com.ridehailing.model.ride;

import com.ridehailing.exception.CaptainNotEligibleException;
import com.ridehailing.exception.InvalidOtpException;
import com.ridehailing.exception.InvalidRideStatusException;
import com.ridehailing.model.common.Location;
import com.ridehailing.model.common.Money;
import com.ridehailing.model.payment.PaymentMethod;
import com.ridehailing.model.user.Captain;
import com.ridehailing.model.user.Customer;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * A single ride and its state machine. There is deliberately NO setStatus():
 * the status only changes through the transition methods below.
 */
public class Ride {
    public static final int MAX_OTP_ATTEMPTS = 3;
    private static int lastId = 5000; // static ID counter

    private static synchronized String nextId() {
        return "RIDE-" + (++lastId);
    }

    private final String id;
    private final RideRequest request;
    private final String otp;
    private final BigDecimal surge;       // locked at booking
    private final FareEstimate estimate;
    private final List<TimelineEntry> timeline = new ArrayList<>();
    private final List<String> offerLog = new ArrayList<>();
    private final Set<String> excludedCaptainIds = new HashSet<>();
    private final List<Location> route = new ArrayList<>(); // pickup ... current drop
    private List<OutstandingFee> appliedFees = new ArrayList<>();

    private RideStatus status = RideStatus.REQUESTED;
    private Captain captain;
    private LocalDateTime assignedAt;
    private LocalDateTime eta;
    private LocalDateTime arrivedAt;
    private LocalDateTime startedAt;
    private LocalDateTime expectedDropAt;
    private LocalDateTime tripEndedAt;
    private Location legStart;
    private LocalDateTime legStartTime;
    private long legMinutes;
    private int wrongOtpAttempts;
    private boolean destinationChanged;
    private FareReceipt receipt;
    private PaymentMethod paidWith;
    private String paymentNote = "";
    private CancellationReason cancelReason;
    private CancellationReason.Party cancelledBy;
    private Money cancellationFee = Money.ZERO;
    private boolean ratedByCustomer;
    private boolean ratedByCaptain;

    public Ride(RideRequest request, BigDecimal surge, FareEstimate estimate, String otp, LocalDateTime createdAt) {
        if (request == null || surge == null || estimate == null || createdAt == null) {
            throw new IllegalArgumentException("Incomplete ride");
        }
        if (otp == null || !otp.matches("\\d{4}")) {
            throw new IllegalArgumentException("OTP must be 4 digits");
        }
        this.id = nextId();
        this.request = request;
        this.surge = surge;
        this.estimate = estimate;
        this.otp = otp;
        route.add(request.getPickup());
        route.add(request.getDrop());
        log(createdAt, "Requested " + request.getVehicleType().getDisplayName() + ": "
                + request.getPickup() + " -> " + request.getDrop() + " (surge x" + surge.toPlainString() + ")");
    }

    // ------------------------------------------------------------------ transitions

    public void assignCaptain(Captain c, LocalDateTime at, LocalDateTime etaTime)
            throws InvalidRideStatusException, CaptainNotEligibleException {
        require("assign a captain", RideStatus.REQUESTED);
        if (c.getVehicle().getType() != request.getVehicleType()) {
            throw new CaptainNotEligibleException(c.getName() + " drives a " + c.getVehicle().getType().getDisplayName()
                    + ", not a " + request.getVehicleType().getDisplayName());
        }
        this.captain = c;
        this.assignedAt = at;
        this.eta = etaTime;
        this.status = RideStatus.CAPTAIN_ASSIGNED;
        log(at, c.getName() + " (" + c.getVehicle().getRegistrationNumber() + ") assigned, ETA "
                + etaTime.toLocalTime());
    }

    /** Time-only part of the arrival check (so a service can validate before moving the captain). */
    public void checkArrivalTime(LocalDateTime at) throws InvalidRideStatusException {
        require("mark arrival", RideStatus.CAPTAIN_ASSIGNED);
        if (at.isBefore(eta)) {
            throw new InvalidRideStatusException("No teleporting: captain cannot arrive before " + eta.toLocalTime());
        }
    }

    public void markArrived(LocalDateTime at) throws InvalidRideStatusException {
        checkArrivalTime(at);
        if (!captain.getLocation().isWithinMeters(request.getPickup(), 100)) {
            throw new InvalidRideStatusException(captain.getName() + " is not within 100 m of the pickup point");
        }
        this.arrivedAt = at;
        this.status = RideStatus.CAPTAIN_ARRIVED;
        log(at, captain.getName() + " arrived at " + request.getPickup());
    }

    /** Only the ride's own customer may see the OTP. */
    public String revealOtpTo(Customer who) {
        if (who == null || !who.equals(request.getCustomer())) {
            throw new IllegalArgumentException("Only the customer of " + id + " can see its OTP");
        }
        return otp;
    }

    public void start(String enteredOtp, LocalDateTime at, long expectedMinutes)
            throws InvalidRideStatusException, InvalidOtpException {
        require("start the trip", RideStatus.CAPTAIN_ARRIVED);
        if (!otp.equals(enteredOtp)) {
            wrongOtpAttempts++;
            int left = MAX_OTP_ATTEMPTS - wrongOtpAttempts;
            if (left <= 0) {
                cancel(CancellationReason.OTP_FAILED, CancellationReason.Party.SYSTEM, Money.ZERO, at);
            } else {
                log(at, "Wrong OTP entered (" + left + " attempt(s) left)");
            }
            throw new InvalidOtpException(Math.max(left, 0));
        }
        if (expectedMinutes < 1) {
            throw new IllegalArgumentException("Trip must take at least 1 minute");
        }
        this.startedAt = at;
        this.expectedDropAt = at.plusMinutes(expectedMinutes);
        this.legStart = request.getPickup();
        this.legStartTime = at;
        this.legMinutes = expectedMinutes;
        this.status = RideStatus.IN_PROGRESS;
        log(at, "OTP verified - trip started, expected drop " + expectedDropAt.toLocalTime());
    }

    public void changeDestination(Location newDrop, LocalDateTime at, long minutesToNewDrop)
            throws InvalidRideStatusException {
        requireOngoingTrip("change the destination");
        if (destinationChanged) {
            throw new InvalidRideStatusException("Destination can be changed only once per ride");
        }
        Location here = positionAt(at);
        route.set(route.size() - 1, here); // the old drop is replaced by where we are now
        route.add(newDrop);
        legStart = here;
        legStartTime = at;
        legMinutes = Math.max(1, minutesToNewDrop);
        expectedDropAt = at.plusMinutes(legMinutes);
        destinationChanged = true;
        log(at, "Destination changed near " + here + " -> new drop " + newDrop
                + ", expected drop " + expectedDropAt.toLocalTime());
    }

    public void endEarly(LocalDateTime at) throws InvalidRideStatusException {
        requireOngoingTrip("end the trip early");
        Location here = positionAt(at);
        route.set(route.size() - 1, here); // current position becomes the drop
        tripEndedAt = at;
        log(at, "Trip ended early at " + here);
    }

    public void reachDestination(LocalDateTime at) throws InvalidRideStatusException {
        requireOngoingTrip("reach the destination");
        if (at.isBefore(expectedDropAt)) {
            throw new InvalidRideStatusException("No teleporting: trip cannot end before "
                    + expectedDropAt.toLocalTime());
        }
        tripEndedAt = at;
        log(at, "Reached drop point " + getDrop());
    }

    public void attachReceipt(FareReceipt r, List<OutstandingFee> fees) throws InvalidRideStatusException {
        require("attach a receipt", RideStatus.IN_PROGRESS);
        if (tripEndedAt == null) {
            throw new InvalidRideStatusException("The trip has not ended yet");
        }
        if (receipt != null) {
            throw new InvalidRideStatusException("Receipt already generated for " + id);
        }
        this.receipt = r;
        this.appliedFees = new ArrayList<>(fees);
        log(tripEndedAt, "Receipt generated: total " + r.total());
    }

    public void markPaymentPending(PaymentMethod method, LocalDateTime at, String reason)
            throws InvalidRideStatusException {
        require("mark payment pending", RideStatus.IN_PROGRESS, RideStatus.PAYMENT_PENDING);
        this.status = RideStatus.PAYMENT_PENDING;
        this.paymentNote = reason;
        log(at, "Payment by " + method + " failed: " + reason);
    }

    public void complete(PaymentMethod method, LocalDateTime at) throws InvalidRideStatusException {
        require("complete the ride", RideStatus.IN_PROGRESS, RideStatus.PAYMENT_PENDING);
        if (receipt == null) {
            throw new InvalidRideStatusException("Cannot complete " + id + " without a receipt");
        }
        this.paidWith = method;
        this.status = RideStatus.COMPLETED;
        log(at, "Paid " + receipt.total() + " by " + method + " - ride completed");
    }

    public void cancel(CancellationReason reason, CancellationReason.Party party, Money fee, LocalDateTime at)
            throws InvalidRideStatusException {
        if (!status.canBeCancelled()) {
            throw new InvalidRideStatusException("Ride " + id + " cannot be cancelled while it is "
                    + status.getLabel());
        }
        if (reason.getAllowedParty() != party) {
            throw new IllegalArgumentException(reason + " can only be used by " + reason.getAllowedParty());
        }
        this.cancelReason = reason;
        this.cancelledBy = party;
        this.cancellationFee = fee;
        this.status = RideStatus.CANCELLED;
        log(at, "Cancelled by " + party + ": " + reason.getDescription()
                + (fee.isZero() ? " (no fee)" : " (fee " + fee + ")"));
    }

    /** Captain drops out after accepting: the ride goes back to matching and that captain is excluded. */
    public void captainWithdraws(Captain c, LocalDateTime at) throws InvalidRideStatusException {
        require("withdraw the captain", RideStatus.CAPTAIN_ASSIGNED, RideStatus.CAPTAIN_ARRIVED);
        if (!c.equals(captain)) {
            throw new IllegalArgumentException(c.getName() + " is not the captain of " + id);
        }
        excludedCaptainIds.add(c.getId());
        captain = null;
        assignedAt = null;
        eta = null;
        arrivedAt = null;
        status = RideStatus.REQUESTED;
        log(at, c.getName() + " cancelled after accepting - searching for another captain");
    }

    // ------------------------------------------------------------------ matching helpers

    public void recordRejection(Captain c, String why) {
        excludedCaptainIds.add(c.getId());
        offerLog.add("REJECTED  " + c.getId() + " " + c.getName() + ": " + why);
    }

    public void addOfferLog(String line) {
        offerLog.add(line);
    }

    public boolean isExcluded(Captain c) {
        return excludedCaptainIds.contains(c.getId());
    }

    // ------------------------------------------------------------------ queries

    /** Where the vehicle is at the given time (linear along the current leg). */
    public Location positionAt(LocalDateTime at) {
        double fraction = legMinutes <= 0 ? 1.0
                : Duration.between(legStartTime, at).toSeconds() / (legMinutes * 60.0);
        fraction = Math.max(0.0, Math.min(1.0, fraction));
        return legStart.pointTowards(route.get(route.size() - 1), fraction, "Mid-way point");
    }

    /** Sum of the legs actually travelled. The captain's drive to the pickup is never billed. */
    public double actualDistanceKm() {
        double km = 0;
        for (int i = 1; i < route.size(); i++) {
            km += route.get(i - 1).distanceTo(route.get(i));
        }
        return km;
    }

    public long actualMinutes() {
        if (startedAt == null || tripEndedAt == null) {
            throw new IllegalStateException("Trip is not finished");
        }
        long seconds = Duration.between(startedAt, tripEndedAt).toSeconds();
        return Math.max(1, (seconds + 59) / 60);
    }

    public long waitingMinutes() {
        if (arrivedAt == null || startedAt == null) {
            return 0;
        }
        return Duration.between(arrivedAt, startedAt).toMinutes();
    }

    public String timelineAsText() {
        StringBuilder sb = new StringBuilder();
        for (TimelineEntry e : timeline) {
            sb.append("  ").append(e).append('\n');
        }
        return sb.toString().stripTrailing();
    }

    public Location getDrop() { return route.get(route.size() - 1); }
    public String getId() { return id; }
    public RideRequest getRequest() { return request; }
    public RideStatus getStatus() { return status; }
    public Captain getCaptain() { return captain; }
    public BigDecimal getSurge() { return surge; }
    public FareEstimate getEstimate() { return estimate; }
    public LocalDateTime getAssignedAt() { return assignedAt; }
    public LocalDateTime getEta() { return eta; }
    public LocalDateTime getArrivedAt() { return arrivedAt; }
    public LocalDateTime getStartedAt() { return startedAt; }
    public LocalDateTime getExpectedDropAt() { return expectedDropAt; }
    public LocalDateTime getTripEndedAt() { return tripEndedAt; }
    public FareReceipt getReceipt() { return receipt; }
    public PaymentMethod getPaidWith() { return paidWith; }
    public String getPaymentNote() { return paymentNote; }
    public CancellationReason getCancelReason() { return cancelReason; }
    public CancellationReason.Party getCancelledBy() { return cancelledBy; }
    public Money getCancellationFee() { return cancellationFee; }
    public List<OutstandingFee> getAppliedFees() { return Collections.unmodifiableList(appliedFees); }
    public List<String> getOfferLog() { return Collections.unmodifiableList(offerLog); }
    public List<TimelineEntry> getTimeline() { return Collections.unmodifiableList(timeline); }
    public int getWrongOtpAttempts() { return wrongOtpAttempts; }
    public boolean isRatedByCustomer() { return ratedByCustomer; }
    public boolean isRatedByCaptain() { return ratedByCaptain; }
    public void markRatedByCustomer() { ratedByCustomer = true; }
    public void markRatedByCaptain() { ratedByCaptain = true; }

    // ------------------------------------------------------------------ internals

    private void require(String action, RideStatus... allowed) throws InvalidRideStatusException {
        for (RideStatus s : allowed) {
            if (status == s) {
                return;
            }
        }
        throw new InvalidRideStatusException("Cannot " + action + " while ride " + id + " is " + status.getLabel());
    }

    private void requireOngoingTrip(String action) throws InvalidRideStatusException {
        require(action, RideStatus.IN_PROGRESS);
        if (tripEndedAt != null) {
            throw new InvalidRideStatusException("Cannot " + action + ": the trip has already ended");
        }
    }

    private void log(LocalDateTime at, String note) {
        timeline.add(new TimelineEntry(at, status, note));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Ride)) return false;
        return id.equals(((Ride) o).id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return id + " [" + status.getLabel() + "] " + request.getPickup() + " -> " + getDrop();
    }
}
