package com.ridehailing.app;

import com.ridehailing.exception.InvalidOtpException;
import com.ridehailing.exception.RideHailingException;
import com.ridehailing.model.common.ChennaiPlaces;
import com.ridehailing.model.common.Location;
import com.ridehailing.model.common.Money;
import com.ridehailing.model.payment.PaymentMethod;
import com.ridehailing.model.payment.PaymentStatus;
import com.ridehailing.model.ride.FareEstimate;
import com.ridehailing.model.ride.FareReceipt;
import com.ridehailing.model.ride.Ride;
import com.ridehailing.model.ride.RideStatus;
import com.ridehailing.model.user.Captain;
import com.ridehailing.model.user.Customer;
import com.ridehailing.model.vehicle.VehicleType;
import com.ridehailing.service.RideService;
import com.ridehailing.time.SimulatedClock;

import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** One simulated working day in Chennai. Everything is deterministic (simulated clock + seeded Random). */
public class ChennaiRideApp {
    @FunctionalInterface
    private interface Action {
        void run() throws RideHailingException;
    }

    private static final DateTimeFormatter HM = DateTimeFormatter.ofPattern("HH:mm");

    private final ChennaiWorld world = new ChennaiWorld();
    private final RideService rides = world.getRideService();
    private final SimulatedClock clock = world.getClock();
    private final List<Ride> allRides = new ArrayList<>();

    public static void main(String[] args) {
        // UTF-8 so the rupee sign prints correctly on every console
        System.setOut(new PrintStream(new FileOutputStream(FileDescriptor.out), true, StandardCharsets.UTF_8));
        new ChennaiRideApp().runDay();
    }

    // ================================================================ the day

    public void runDay() {
        banner("CHENNAI RIDE APP - one simulated day");
        System.out.println("  Clock starts at " + clock.now().format(HM) + ". Customers: "
                + world.getCustomerService().all().size() + ", captains: " + world.getCaptainService().all().size());
        for (Captain c : world.getCaptainService().all()) {
            System.out.printf(Locale.US, "    %-26s %-12s %-18s dues %s, rating %s%n", c, c.getStatus().getLabel(),
                    c.getLocation(), c.getDuesOwed(), c.getRatingCount() == 0 ? "-"
                            : String.format(Locale.US, "%.1f (%d)", c.getAverageRating(), c.getRatingCount()));
        }
        // Arun's bank (HDFC) has an outage window in the afternoon
        world.getPaymentService().addBankOutage("okhdfcbank", at(12, 0), at(15, 30));

        scenario1FareEstimates();
        scenario2HappyPath();
        scenario3Rejections();
        scenario4LateCancellation();
        scenario5NoShow();
        scenario6Otp();
        scenario7ChangeDestinationAndEndEarly();
        scenario8UpiFailure();
        scenario9CashDues();
        scenario10NightRide();
        scenario11Ratings();
        scenario12Report();
    }

    // ================================================================ scenarios

    private void scenario1FareEstimates() {
        banner("1. Fare estimates: Egmore -> Tambaram at 9:10 AM");
        waitUntil(9, 10);
        try {
            List<FareEstimate> list = rides.estimates(ChennaiPlaces.EGMORE, ChennaiPlaces.TAMBARAM);
            System.out.printf(Locale.US, "  %-13s %8s %9s %7s %12s %12s%n", "Vehicle", "Distance", "Trip time", "Surge",
                    "Est. total", "Captain ETA");
            for (FareEstimate e : list) {
                System.out.printf(Locale.US, "  %-13s %5.1f km %6d min   x%-4s %12s %12s%n",
                        e.getVehicleType().getDisplayName(), e.getDistanceKm(), e.getTripMinutes(),
                        e.getSurge().toPlainString(), e.getEstimatedTotal(),
                        e.getCaptainEtaMinutes() < 0 ? "none nearby" : e.getCaptainEtaMinutes() + " min");
            }
        } catch (RideHailingException e) {
            fail(e);
        }

        sub("Booking guard rails (each one must be refused politely)");
        Customer arun = world.customer("arun");
        attempt("4 passengers on an Auto", () ->
                rides.bookRide(arun, ChennaiPlaces.EGMORE, ChennaiPlaces.TAMBARAM, VehicleType.AUTO, 4));
        attempt("drop in Bengaluru", () -> rides.bookRide(arun, ChennaiPlaces.EGMORE,
                new Location("Bengaluru", 12.9716, 77.5946), VehicleType.CAB_ECONOMY, 1));
        attempt("pickup 24 km from where Arun is", () ->
                rides.bookRide(arun, ChennaiPlaces.TAMBARAM, ChennaiPlaces.CHROMEPET, VehicleType.BIKE, 1));
        attempt("trip of 0 km", () ->
                rides.bookRide(arun, ChennaiPlaces.EGMORE, ChennaiPlaces.EGMORE, VehicleType.BIKE, 1));
        attempt("unknown coupon", () -> rides.bookRide(arun, ChennaiPlaces.EGMORE, ChennaiPlaces.T_NAGAR,
                VehicleType.BIKE, 1, PaymentMethod.CASH, "FREEFOREVER"));
    }

    private void scenario2HappyPath() {
        banner("2. Happy path: Cab Economy Egmore -> Tambaram, paid by Wallet");
        Customer arun = world.customer("arun");
        try {
            System.out.println("  Arun's wallet before: " + arun.getWalletBalance());
            Ride ride = rides.bookRide(arun, ChennaiPlaces.EGMORE, ChennaiPlaces.TAMBARAM,
                    VehicleType.CAB_ECONOMY, 2, PaymentMethod.WALLET);
            allRides.add(ride);
            Captain captain = rides.dispatchAndAssign(ride);
            System.out.println("  Assigned: " + captain + ", " + captain.getVehicle());
            System.out.println("  Offer log:");
            ride.getOfferLog().forEach(l -> System.out.println("    " + l));

            clock.advanceTo(ride.getEta());
            rides.captainArrives(ride);
            clock.advanceMinutes(1);                       // Arun walks to the car
            rides.startTrip(ride, ride.revealOtpTo(arun)); // Arun reads out his OTP
            clock.advanceTo(ride.getExpectedDropAt());
            rides.reachDestination(ride);
            PaymentStatus status = rides.payRide(ride);
            System.out.println("  Payment: " + status + " - " + lastPaymentLine(ride));
            printRide(ride);
            System.out.println("  Arun's wallet after: " + arun.getWalletBalance());
            world.getNotificationLog().printFor(arun, System.out);
        } catch (RideHailingException e) {
            fail(e);
        }
    }

    private void scenario3Rejections() {
        banner("3. Rejections: long Bike trip, nearest captain only takes short trips");
        reset();
        Customer bhavya = world.customer("bhavya");
        bhavya.updateLocation(ChennaiPlaces.T_NAGAR);
        try {
            Ride ride = rides.bookRide(bhavya, ChennaiPlaces.T_NAGAR, ChennaiPlaces.SHOLINGANALLUR,
                    VehicleType.BIKE, 1, PaymentMethod.CASH);
            allRides.add(ride);
            Captain captain = rides.dispatchAndAssign(ride);
            System.out.println("  Offer log:");
            ride.getOfferLog().forEach(l -> System.out.println("    " + l));
            System.out.println("  Murugan acceptance rate: "
                    + String.format(Locale.US, "%.0f%%", world.captain("murugan").getAcceptanceRate()));
            completeTrip(ride, 0);
            System.out.println("  Cash ride done. " + captain.getName() + " now owes the platform "
                    + captain.getDuesOwed());
            printReceipt(ride);
        } catch (RideHailingException e) {
            fail(e);
        }
    }

    private void scenario4LateCancellation() {
        banner("4. Late cancellation: customer cancels 4 minutes after assignment");
        reset();
        clock.advanceMinutes(10);
        Customer bhavya = world.customer("bhavya");
        bhavya.updateLocation(ChennaiPlaces.T_NAGAR);
        try {
            Ride ride = rides.bookRide(bhavya, ChennaiPlaces.T_NAGAR, ChennaiPlaces.CHROMEPET, VehicleType.AUTO, 2);
            allRides.add(ride);
            Captain captain = rides.dispatchAndAssign(ride);
            System.out.println("  " + captain.getName() + " assigned at " + clock.now().format(HM));
            clock.advanceMinutes(4);
            Money fee = rides.customerCancels(ride);
            System.out.println("  Bhavya cancels at " + clock.now().format(HM) + " -> fee " + fee
                    + " (not charged now, stored for her next ride)");
            System.out.println("  Outstanding fees: " + bhavya.getOutstandingFees());
            System.out.println("  " + captain.getName() + " is " + captain.getStatus().getLabel() + " again");
            System.out.println("  Timeline:\n" + ride.timelineAsText());
        } catch (RideHailingException e) {
            fail(e);
        }
    }

    private void scenario5NoShow() {
        banner("5. No-show: captain waits 5 minutes and cancels");
        reset();
        Customer divya = world.customer("divya");
        divya.updateLocation(ChennaiPlaces.ANNA_NAGAR);
        try {
            Ride ride = rides.bookRide(divya, ChennaiPlaces.ANNA_NAGAR, ChennaiPlaces.EGMORE, VehicleType.BIKE, 1);
            allRides.add(ride);
            Captain captain = rides.dispatchAndAssign(ride);
            clock.advanceTo(ride.getEta());
            rides.captainArrives(ride);
            System.out.println("  " + captain.getName() + " arrived at " + clock.now().format(HM) + " and waits...");
            clock.advanceMinutes(3);
            attempt("report no-show after 3 minutes", () -> rides.reportNoShow(ride));
            clock.advanceMinutes(2);
            Money fee = rides.reportNoShow(ride);
            System.out.println("  After 5 minutes the captain reports a no-show: fee " + fee);
            System.out.println("  Divya's outstanding fees: " + divya.getOutstandingFees());
            System.out.println("  Timeline:\n" + ride.timelineAsText());
        } catch (RideHailingException e) {
            fail(e);
        }
    }

    private void scenario6Otp() {
        banner("6. Wrong OTP twice then right; then a ride with 3 wrong OTPs");
        reset();
        clock.advanceMinutes(15);
        Customer karthik = world.customer("karthik");
        karthik.updateLocation(ChennaiPlaces.GUINDY);
        try {
            Ride ride = rides.bookRide(karthik, ChennaiPlaces.GUINDY, ChennaiPlaces.ADYAR, VehicleType.BIKE, 1);
            allRides.add(ride);
            rides.dispatchAndAssign(ride);
            clock.advanceTo(ride.getEta());
            rides.captainArrives(ride);
            for (String wrong : new String[]{"0000", "1111"}) {
                try {
                    rides.startTrip(ride, wrong);
                } catch (InvalidOtpException e) {
                    System.out.println("  OTP " + wrong + " -> " + e.getMessage());
                }
            }
            String right = ride.revealOtpTo(karthik);
            rides.startTrip(ride, right);
            System.out.println("  Correct OTP accepted, trip started at " + clock.now().format(HM));
            completeTripAfterStart(ride);
            printReceipt(ride);

            sub("Another ride: three wrong OTPs");
            reset();
            karthik.updateLocation(ChennaiPlaces.GUINDY);
            Ride second = rides.bookRide(karthik, ChennaiPlaces.GUINDY, ChennaiPlaces.VELACHERY, VehicleType.BIKE, 1);
            allRides.add(second);
            Captain captain = rides.dispatchAndAssign(second);
            clock.advanceTo(second.getEta());
            rides.captainArrives(second);
            for (String wrong : new String[]{"0001", "0002", "0003"}) {
                try {
                    rides.startTrip(second, wrong);
                } catch (InvalidOtpException e) {
                    System.out.println("  OTP " + wrong + " -> " + e.getMessage());
                }
            }
            System.out.println("  Ride is now " + second.getStatus().getLabel() + " (" + second.getCancelReason()
                    + ", fee " + second.getCancellationFee() + "); " + captain.getName() + " is "
                    + captain.getStatus().getLabel() + " again");
        } catch (RideHailingException e) {
            fail(e);
        }
    }

    private void scenario7ChangeDestinationAndEndEarly() {
        banner("7. Change destination mid-trip, and end early on another ride");
        reset();
        clock.advanceMinutes(20);
        Customer bhavya = world.customer("bhavya");
        bhavya.updateLocation(ChennaiPlaces.T_NAGAR);
        try {
            System.out.println("  Bhavya still owes: " + bhavya.getOutstandingFees());
            Ride ride = rides.bookRide(bhavya, ChennaiPlaces.T_NAGAR, ChennaiPlaces.CHENNAI_AIRPORT,
                    VehicleType.AUTO, 1, PaymentMethod.UPI);
            allRides.add(ride);
            rides.dispatchAndAssign(ride);
            clock.advanceTo(ride.getEta());
            rides.captainArrives(ride);
            rides.startTrip(ride, ride.revealOtpTo(bhavya));
            long half = (java.time.Duration.between(ride.getStartedAt(), ride.getExpectedDropAt()).toMinutes()) / 2;
            clock.advanceMinutes(half);
            System.out.println("  Halfway (" + clock.now().format(HM) + "): Bhavya changes the destination to Chromepet");
            rides.changeDestination(ride, ChennaiPlaces.CHROMEPET);
            attempt("change the destination a second time", () -> rides.changeDestination(ride, ChennaiPlaces.TAMBARAM));
            clock.advanceTo(ride.getExpectedDropAt());
            rides.reachDestination(ride);
            PaymentStatus st = rides.payRide(ride);
            System.out.println("  Payment: " + st + " - " + lastPaymentLine(ride));
            printRide(ride);

            sub("End early");
            reset();
            Customer fathima = world.customer("fathima");
            fathima.updateLocation(ChennaiPlaces.CHENNAI_CENTRAL);
            Ride early = rides.bookRide(fathima, ChennaiPlaces.CHENNAI_CENTRAL, ChennaiPlaces.CHENNAI_AIRPORT,
                    VehicleType.CAB_ECONOMY, 3, PaymentMethod.WALLET);
            allRides.add(early);
            rides.dispatchAndAssign(early);
            clock.advanceTo(early.getEta());
            rides.captainArrives(early);
            rides.startTrip(early, early.revealOtpTo(fathima));
            clock.advanceMinutes(9);
            System.out.println("  Fathima asks to stop at " + clock.now().format(HM) + " ("
                    + "planned drop was " + early.getExpectedDropAt().format(HM) + ")");
            rides.endRideEarly(early);
            rides.payRide(early);
            printRide(early);
        } catch (RideHailingException e) {
            fail(e);
        }
    }

    private void scenario8UpiFailure() {
        banner("8. UPI failure during a bank outage -> pending -> refused booking -> Cash retry");
        reset();
        waitUntil(14, 0);
        Customer eswar = world.customer("eswar");
        eswar.updateLocation(ChennaiPlaces.EGMORE);
        try {
            Ride ride = rides.bookRide(eswar, ChennaiPlaces.EGMORE, ChennaiPlaces.T_NAGAR,
                    VehicleType.BIKE, 1, PaymentMethod.UPI);
            allRides.add(ride);
            rides.dispatchAndAssign(ride);
            clock.advanceTo(ride.getEta());
            rides.captainArrives(ride);
            rides.startTrip(ride, ride.revealOtpTo(eswar));
            clock.advanceTo(ride.getExpectedDropAt());
            rides.reachDestination(ride);

            PaymentStatus st = rides.payRide(ride);
            System.out.println("  Pay by UPI at " + clock.now().format(HM) + ": " + st + " - " + ride.getPaymentNote());
            System.out.println("  Ride status: " + ride.getStatus().getLabel());
            attempt("Eswar tries to book another ride", () -> rides.bookRide(eswar, eswar.getLocation(),
                    ChennaiPlaces.EGMORE, VehicleType.BIKE, 1));
            st = rides.payRide(ride, PaymentMethod.CASH);
            System.out.println("  Retry with Cash: " + st + " - " + lastPaymentLine(ride));
            System.out.println("  Ride status: " + ride.getStatus().getLabel());
            attempt("pay the completed ride again", () -> rides.payRide(ride, PaymentMethod.CASH));
            printReceipt(ride);
        } catch (RideHailingException e) {
            fail(e);
        }
    }

    private void scenario9CashDues() {
        banner("9. Cash dues: Ravi crosses Rs.500 and is skipped for the next cash ride");
        reset();
        waitUntil(16, 0);
        Captain ravi = world.captain("ravi");
        Customer arun = world.customer("arun");
        arun.updateLocation(ChennaiPlaces.CHENNAI_CENTRAL);
        try {
            System.out.println("  Ravi's dues before: " + ravi.getDuesOwed() + " (limit " + Captain.CASH_DUES_LIMIT + ")");
            Ride first = rides.bookRide(arun, ChennaiPlaces.CHENNAI_CENTRAL, ChennaiPlaces.SHOLINGANALLUR,
                    VehicleType.AUTO, 1, PaymentMethod.CASH);
            allRides.add(first);
            Captain c1 = rides.dispatchAndAssign(first);
            completeTrip(first, 0);
            System.out.println("  " + c1.getName() + " did the cash ride (total " + first.getReceipt().total()
                    + "). Dues now " + ravi.getDuesOwed() + ", blocked for cash: " + ravi.isBlockedForCash());

            reset();
            Customer fathima = world.customer("fathima");
            fathima.updateLocation(ChennaiPlaces.CHENNAI_CENTRAL);
            Ride next = rides.bookRide(fathima, ChennaiPlaces.CHENNAI_CENTRAL, ChennaiPlaces.EGMORE,
                    VehicleType.AUTO, 1, PaymentMethod.CASH);
            allRides.add(next);
            Captain c2 = rides.dispatchAndAssign(next);
            System.out.println("  Next cash ride offer log:");
            next.getOfferLog().forEach(l -> System.out.println("    " + l));
            completeTrip(next, 0);
            System.out.println("  Done by " + c2.getName() + ".");

            ravi.settleDues();
            System.out.println("  Ravi settles his dues with the platform -> dues " + ravi.getDuesOwed()
                    + ", blocked: " + ravi.isBlockedForCash());
        } catch (RideHailingException e) {
            fail(e);
        }
    }

    private void scenario10NightRide() {
        banner("10. Night ride at 11:30 PM with coupon FIRSTRIDE (and Divya's old no-show fee)");
        waitUntil(23, 25);
        reset();
        waitUntil(23, 30);
        Customer divya = world.customer("divya");
        divya.updateLocation(ChennaiPlaces.MYLAPORE);
        try {
            System.out.println("  Divya owes: " + divya.getOutstandingFees());
            Ride ride = rides.bookRide(divya, ChennaiPlaces.MYLAPORE, ChennaiPlaces.GUINDY, VehicleType.AUTO, 2,
                    PaymentMethod.CASH, "firstride");
            allRides.add(ride);
            rides.dispatchAndAssign(ride);
            clock.advanceTo(ride.getEta());
            rides.captainArrives(ride);
            clock.advanceMinutes(6);                       // Divya comes down late: 6 minutes of waiting
            rides.startTrip(ride, ride.revealOtpTo(divya));
            clock.advanceTo(ride.getExpectedDropAt());
            rides.reachDestination(ride);
            rides.payRide(ride);
            printRide(ride);
            System.out.println("  Divya's outstanding fees now: " + divya.getOutstandingFees());
            attempt("Divya uses FIRSTRIDE again", () -> rides.bookRide(divya, divya.getLocation(),
                    ChennaiPlaces.ADYAR, VehicleType.AUTO, 1, PaymentMethod.CASH, "FIRSTRIDE"));
        } catch (RideHailingException e) {
            fail(e);
        }
    }

    private void scenario11Ratings() {
        banner("11. Ratings, leaderboard and flagged captains");
        int[] captainStars = {5, 4, 5, 3, 5, 4, 5, 4, 5, 5, 4};
        int[] customerStars = {5, 5, 4, 5, 4, 5, 5, 3, 5, 4, 5};
        int i = 0;
        for (Ride ride : allRides) {
            if (ride.getStatus() == RideStatus.COMPLETED) {
                try {
                    int stars = captainStars[i % captainStars.length];
                    world.getRatingService().rateCaptain(ride, stars);
                    world.getRatingService().rateCustomer(ride, customerStars[i % customerStars.length]);
                    System.out.println("  " + ride.getId() + ": " + ride.getRequest().getCustomer().getName()
                            + " rated " + ride.getCaptain().getName() + " " + stars + " stars");
                } catch (RideHailingException e) {
                    fail(e);
                }
                i++;
            }
        }
        Ride cancelled = null;
        Ride firstCompleted = null;
        for (Ride r : allRides) {
            if (r.getStatus() == RideStatus.CANCELLED && cancelled == null) cancelled = r;
            if (r.getStatus() == RideStatus.COMPLETED && firstCompleted == null) firstCompleted = r;
        }
        final Ride cancelledRide = cancelled;
        final Ride doneRide = firstCompleted;
        attempt("rate a cancelled ride", () -> world.getRatingService().rateCaptain(cancelledRide, 1));
        attempt("rate a ride twice", () -> world.getRatingService().rateCaptain(doneRide, 5));

        sub("Leaderboard (average, then number of ratings)");
        int rank = 1;
        for (Captain c : world.getRatingService().leaderboard()) {
            System.out.printf(Locale.US, "  %d. %-9s %-12s avg %.2f from %d rating(s), acceptance %.0f%%%n", rank++,
                    c.getName(), c.getVehicle().getType().getDisplayName(), c.getAverageRating(), c.getRatingCount(),
                    c.getAcceptanceRate());
        }
        sub("Flagged captains (average below 4.0 with 5+ ratings)");
        for (Captain c : world.getRatingService().flaggedCaptains()) {
            System.out.printf(Locale.US, "  FLAGGED: %s - average %.2f from %d ratings%n", c, c.getAverageRating(),
                    c.getRatingCount());
        }
    }

    private void scenario12Report() {
        banner("12. End-of-day report");
        sub("All rides");
        for (Ride r : allRides) {
            System.out.printf(Locale.US, "  %-10s %-8s %-15s %-12s %-10s %s%n", r.getId(),
                    r.getRequest().getCustomer().getName().split(" ")[0], r.getStatus().getLabel(),
                    r.getRequest().getVehicleType().getDisplayName(),
                    r.getReceipt() == null ? "-" : r.getReceipt().total().toString(),
                    r.getRequest().getPickup() + " -> " + r.getDrop());
        }
        sub("Earnings");
        System.out.println(world.getEarningsService().report());
    }

    // ================================================================ helpers

    private LocalDateTime at(int hour, int minute) {
        return clock.now().toLocalDate().atTime(hour, minute);
    }

    private void waitUntil(int hour, int minute) {
        LocalDateTime target = at(hour, minute);
        if (clock.now().isBefore(target)) {
            clock.advanceTo(target);
        }
    }

    /** Free captains drive back to their stands (a little time passes). */
    private void reset() {
        clock.advanceMinutes(5);
        world.returnCaptainsToStands();
    }

    /** Arrive, start with the right OTP, drive to the drop, pay with the booked method. */
    private void completeTrip(Ride ride, int customerDelayMinutes) throws RideHailingException {
        clock.advanceTo(ride.getEta());
        rides.captainArrives(ride);
        clock.advanceMinutes(customerDelayMinutes);
        rides.startTrip(ride, ride.revealOtpTo(ride.getRequest().getCustomer()));
        completeTripAfterStart(ride);
    }

    private void completeTripAfterStart(Ride ride) throws RideHailingException {
        clock.advanceTo(ride.getExpectedDropAt());
        rides.reachDestination(ride);
        PaymentStatus st = rides.payRide(ride);
        System.out.println("  Payment: " + st + " - " + lastPaymentLine(ride));
    }

    private String lastPaymentLine(Ride ride) {
        var tl = ride.getTimeline();
        return tl.get(tl.size() - 1).note();
    }

    private void printRide(Ride ride) {
        System.out.println("  Timeline of " + ride.getId() + ":");
        System.out.println(ride.timelineAsText());
        printReceipt(ride);
    }

    private void printReceipt(Ride ride) {
        FareReceipt r = ride.getReceipt();
        if (r != null) {
            System.out.println(r.toText());
        }
    }

    private void attempt(String label, Action action) {
        try {
            action.run();
            System.out.println("  Try: " + label + " -> allowed");
        } catch (RideHailingException e) {
            System.out.println("  Try: " + label + " -> REFUSED (" + e.getClass().getSimpleName() + "): "
                    + e.getMessage());
        }
    }

    private void fail(RideHailingException e) {
        System.out.println("  !! " + e.getClass().getSimpleName() + ": " + e.getMessage());
    }

    private void banner(String title) {
        System.out.println();
        System.out.println("==============================================================================");
        System.out.println("  " + title);
        System.out.println("==============================================================================");
    }

    private void sub(String title) {
        System.out.println();
        System.out.println("  --- " + title + " ---");
    }
}
