package com.ridehailing.check;

import com.ridehailing.app.ChennaiWorld;
import com.ridehailing.exception.ActiveRideExistsException;
import com.ridehailing.exception.CaptainBusyException;
import com.ridehailing.exception.InsufficientWalletBalanceException;
import com.ridehailing.exception.InvalidBookingException;
import com.ridehailing.exception.InvalidOtpException;
import com.ridehailing.exception.InvalidRideStatusException;
import com.ridehailing.exception.OutOfServiceAreaException;
import com.ridehailing.model.common.ChennaiPlaces;
import com.ridehailing.model.common.Location;
import com.ridehailing.model.common.Money;
import com.ridehailing.model.payment.PaymentMethod;
import com.ridehailing.model.payment.WalletPayment;
import com.ridehailing.model.ride.CancellationReason;
import com.ridehailing.model.ride.FareReceipt;
import com.ridehailing.model.ride.OutstandingFee;
import com.ridehailing.model.ride.Ride;
import com.ridehailing.model.ride.RideStatus;
import com.ridehailing.model.user.Captain;
import com.ridehailing.model.user.Customer;
import com.ridehailing.model.vehicle.Auto;
import com.ridehailing.model.vehicle.Bike;
import com.ridehailing.model.vehicle.CabEconomy;
import com.ridehailing.model.vehicle.CabPremium;
import com.ridehailing.model.vehicle.Vehicle;
import com.ridehailing.model.vehicle.VehicleType;
import com.ridehailing.notification.RideEvent;
import com.ridehailing.notification.SmsNotifier;
import com.ridehailing.service.EarningsService;
import com.ridehailing.service.FareService;
import com.ridehailing.service.RideService;

import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;

/** Tiny test runner: check(name, condition) prints PASS / FAIL and a final count. */
public class SelfCheck {
    @FunctionalInterface
    private interface Throwing {
        void run() throws Exception;
    }

    private static int passed;
    private static int failed;

    public static void main(String[] args) {
        System.setOut(new PrintStream(new FileOutputStream(FileDescriptor.out), true, StandardCharsets.UTF_8));
        System.out.println("SelfCheck - Chennai Ride App");
        System.out.println("----------------------------------------------------------------");
        try {
            runAll();
        } catch (Exception e) {
            failed++;
            System.out.println("FAIL  unexpected exception in the checks: " + e);
        }
        System.out.println("----------------------------------------------------------------");
        System.out.println("Result: " + passed + " PASS, " + failed + " FAIL (total " + (passed + failed) + ")");
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void check(String name, boolean condition) {
        if (condition) {
            passed++;
        } else {
            failed++;
        }
        System.out.println((condition ? "PASS  " : "FAIL  ") + name);
    }

    /** true when the code throws exactly this exception type (or a subclass). */
    private static boolean throwsA(Class<? extends Throwable> type, Throwing code) {
        try {
            code.run();
            return false;
        } catch (Throwable t) {
            return type.isInstance(t);
        }
    }

    // ------------------------------------------------------------------ helpers

    private static Ride bookAndAssign(ChennaiWorld w, Customer c, Location from, Location to, VehicleType t,
                                      PaymentMethod pm) throws Exception {
        c.updateLocation(from);
        Ride r = w.getRideService().bookRide(c, from, to, t, 1, pm);
        w.getRideService().dispatchAndAssign(r);
        return r;
    }

    private static Ride startedRide(ChennaiWorld w, Customer c, Location from, Location to, VehicleType t,
                                    PaymentMethod pm) throws Exception {
        Ride r = bookAndAssign(w, c, from, to, t, pm);
        w.getClock().advanceTo(r.getEta());
        w.getRideService().captainArrives(r);
        w.getRideService().startTrip(r, r.revealOtpTo(c));
        return r;
    }

    private static Ride completedRide(ChennaiWorld w, Customer c, Location from, Location to, VehicleType t,
                                      PaymentMethod pm) throws Exception {
        Ride r = startedRide(w, c, from, to, t, pm);
        w.getClock().advanceTo(r.getExpectedDropAt());
        w.getRideService().reachDestination(r);
        w.getRideService().payRide(r);
        return r;
    }

    private static boolean money(Money actual, String expected) {
        return actual.equals(Money.of(expected));
    }

    // ------------------------------------------------------------------ the checks

    private static void runAll() throws Exception {
        FareService fares = new FareService();
        LocalDateTime day = LocalDateTime.of(2025, 6, 16, 12, 0);
        LocalDateTime night = LocalDateTime.of(2025, 6, 16, 23, 30);

        // ---- Value objects
        check("01 Money.of(\"10.005\") rounds HALF_UP to 10.01", money(Money.of("10.005"), "10.01"));
        check("02 Money.of(10).minus(Money.of(20)) -> IllegalArgumentException",
                throwsA(IllegalArgumentException.class, () -> Money.of(10).minus(Money.of(20))));
        check("03 Bike with a Karnataka plate -> IllegalArgumentException",
                throwsA(IllegalArgumentException.class, () -> new Bike("KA-01-AB-1234", "Splendor")));
        check("04 Bike, 1 km, 3 min -> minimum fare 25.00",
                money(new Bike("TN-09-AB-1234", "Splendor").calculateBaseFare(1, 3), "25.00"));

        // ---- Worked examples
        Vehicle economy = new CabEconomy("TN-10-EF-0001", "Dzire");
        FareReceipt ex1 = fares.buildReceipt(economy, 10, 25, 0, new BigDecimal("1.0"), day, null, Money.ZERO);
        check("05 Worked Example 1: subtotal 227.50, GST 11.38, total 238.88",
                money(ex1.subtotal(), "227.50") && money(ex1.gst(), "11.38") && money(ex1.total(), "238.88"));

        Vehicle auto = new Auto("TN-07-CD-0001", "Bajaj RE");
        FareReceipt ex2 = fares.buildReceipt(auto, 8, 20, 6, new BigDecimal("1.2"), night, "FIRSTRIDE",
                Money.of(25));
        check("06 Worked Example 2: trip fare 194.52, subtotal 169.52, GST 8.48, total 178.00",
                money(ex2.tripFare(), "194.52") && money(ex2.subtotal(), "169.52")
                        && money(ex2.gst(), "8.48") && money(ex2.total(), "178.00"));
        check("06b Example 2 lines: waiting 3.00, surge 26.60, night 31.92, coupon 50.00",
                money(ex2.getWaitingCharge(), "3.00") && money(ex2.getSurgeCharge(), "26.60")
                        && money(ex2.getNightCharge(), "31.92") && money(ex2.getCouponDiscount(), "50.00"));

        // ---- Surge
        check("07 Surge: peak + hotspot + 4 open requests + 2 free captains = 1.8",
                fares.computeSurge(ChennaiPlaces.CHENNAI_CENTRAL, LocalDateTime.of(2025, 6, 16, 9, 0), 4, 2)
                        .compareTo(new BigDecimal("1.8")) == 0);
        check("08 Surge: 0 free captains at 3 PM = 1.5",
                fares.computeSurge(ChennaiPlaces.EGMORE, LocalDateTime.of(2025, 6, 16, 15, 0), 0, 0)
                        .compareTo(new BigDecimal("1.5")) == 0);
        check("08b Surge is capped at 2.0",
                fares.computeSurge(ChennaiPlaces.CHENNAI_CENTRAL, LocalDateTime.of(2025, 6, 16, 9, 0), 50, 1)
                        .compareTo(new BigDecimal("2.0")) == 0);

        // ---- Booking rules
        ChennaiWorld w = new ChennaiWorld();
        RideService rs = w.getRideService();
        Customer arun = w.customer("arun");
        Ride first = rs.bookRide(arun, ChennaiPlaces.EGMORE, ChennaiPlaces.T_NAGAR, VehicleType.BIKE, 1);
        check("09 Booking while a ride is active -> ActiveRideExistsException",
                throwsA(ActiveRideExistsException.class,
                        () -> rs.bookRide(arun, ChennaiPlaces.EGMORE, ChennaiPlaces.T_NAGAR, VehicleType.BIKE, 1)));
        Customer eswar = w.customer("eswar");
        check("10 4 passengers on an Auto -> InvalidBookingException",
                throwsA(InvalidBookingException.class,
                        () -> rs.bookRide(eswar, ChennaiPlaces.EGMORE, ChennaiPlaces.T_NAGAR, VehicleType.AUTO, 4)));
        check("10b Drop outside Chennai -> OutOfServiceAreaException",
                throwsA(OutOfServiceAreaException.class, () -> rs.bookRide(eswar, ChennaiPlaces.EGMORE,
                        new Location("Bengaluru", 12.97, 77.59), VehicleType.BIKE, 1)));
        check("10c Unknown coupon -> InvalidBookingException",
                throwsA(InvalidBookingException.class, () -> rs.bookRide(eswar, ChennaiPlaces.EGMORE,
                        ChennaiPlaces.T_NAGAR, VehicleType.BIKE, 1, PaymentMethod.CASH, "NOPE")));
        check("10d bookRide without payment method defaults to Cash",
                first.getRequest().getPaymentMethod() == PaymentMethod.CASH);

        // ---- State machine
        ChennaiWorld w2 = new ChennaiWorld();
        Customer bhavya = w2.customer("bhavya");
        Ride assigned = bookAndAssign(w2, bhavya, ChennaiPlaces.T_NAGAR, ChennaiPlaces.GUINDY, VehicleType.AUTO,
                PaymentMethod.CASH);
        check("11 start() while CAPTAIN_ASSIGNED -> InvalidRideStatusException",
                throwsA(InvalidRideStatusException.class,
                        () -> assigned.start("0000", w2.getClock().now(), 10)));
        check("11b Arriving before the ETA -> InvalidRideStatusException (no teleporting)",
                throwsA(InvalidRideStatusException.class, () -> w2.getRideService().captainArrives(assigned)));
        check("15 Customer cancels within 2 minutes -> fee 0",
                w2.getRideService().customerCancels(assigned).isZero()
                        && assigned.getStatus() == RideStatus.CANCELLED);

        ChennaiWorld w3 = new ChennaiWorld();
        Customer karthik = w3.customer("karthik");
        Ride moving = startedRide(w3, karthik, ChennaiPlaces.GUINDY, ChennaiPlaces.ADYAR, VehicleType.BIKE,
                PaymentMethod.CASH);
        check("12 Cancelling an IN_PROGRESS ride -> InvalidRideStatusException",
                throwsA(InvalidRideStatusException.class, () -> w3.getRideService().customerCancels(moving)));
        Captain onRide = moving.getCaptain();
        check("19 Captain on a ride calls goOffline() -> CaptainBusyException",
                throwsA(CaptainBusyException.class, onRide::goOffline));
        w3.getRideService().changeDestination(moving, ChennaiPlaces.VELACHERY);
        check("14 Changing destination twice -> second call throws",
                throwsA(InvalidRideStatusException.class,
                        () -> w3.getRideService().changeDestination(moving, ChennaiPlaces.TAMBARAM)));
        check("14b Ride has no setStatus() method (encapsulation)", !hasMethod(Ride.class, "setStatus"));

        ChennaiWorld w4 = new ChennaiWorld();
        Customer divya = w4.customer("divya");
        Ride otpRide = bookAndAssign(w4, divya, ChennaiPlaces.ANNA_NAGAR, ChennaiPlaces.EGMORE, VehicleType.BIKE,
                PaymentMethod.CASH);
        w4.getClock().advanceTo(otpRide.getEta());
        w4.getRideService().captainArrives(otpRide);
        for (String wrong : new String[]{"0000", "0001", "0002"}) {
            throwsA(InvalidOtpException.class, () -> w4.getRideService().startTrip(otpRide, wrong));
        }
        check("13 Third wrong OTP -> CANCELLED, OTP_FAILED, fee 0",
                otpRide.getStatus() == RideStatus.CANCELLED
                        && otpRide.getCancelReason() == CancellationReason.OTP_FAILED
                        && otpRide.getCancellationFee().isZero());
        check("13b Captain is free again after the OTP cancellation",
                otpRide.getCaptain().getStatus().canReceiveOffers());
        check("20 Rating a cancelled ride -> InvalidRideStatusException",
                throwsA(InvalidRideStatusException.class, () -> w4.getRatingService().rateCaptain(otpRide, 5)));
        check("22 Another customer asks for the OTP -> IllegalArgumentException",
                throwsA(IllegalArgumentException.class, () -> otpRide.revealOtpTo(w4.customer("arun"))));

        // ---- Payments
        Customer poor = w4.customer("karthik"); // wallet Rs.50
        check("16 Wallet 50 vs fare 238.88 -> InsufficientWalletBalanceException, balance still 50",
                throwsA(InsufficientWalletBalanceException.class,
                        () -> new WalletPayment(poor).pay(Money.of("238.88")))
                        && poor.getWalletBalance().equals(Money.of(50)));

        ChennaiWorld w5 = new ChennaiWorld();
        Customer fathima = w5.customer("fathima");
        Ride done = completedRide(w5, fathima, ChennaiPlaces.CHENNAI_CENTRAL, ChennaiPlaces.EGMORE,
                VehicleType.CAB_ECONOMY, PaymentMethod.WALLET);
        check("17 Paying a COMPLETED ride again -> InvalidRideStatusException",
                done.getStatus() == RideStatus.COMPLETED
                        && throwsA(InvalidRideStatusException.class, () -> w5.getRideService().payRide(done)));
        check("17b A payment object can be used only once -> IllegalStateException",
                throwsA(IllegalStateException.class, () -> {
                    var p = w5.getPaymentService().create(PaymentMethod.CASH, fathima, w5.getClock().now());
                    p.pay(Money.of(10));
                    p.pay(Money.of(10));
                }));
        check("23 getRideHistory().add(...) -> UnsupportedOperationException",
                throwsA(UnsupportedOperationException.class, () -> fathima.getRideHistory().add(done)));

        // ---- Captains and matching
        ChennaiWorld w6 = new ChennaiWorld();
        Customer d6 = w6.customer("divya");
        Ride probe = w6.getRideService().bookRide(d6, ChennaiPlaces.ANNA_NAGAR, ChennaiPlaces.EGMORE,
                VehicleType.CAB_ECONOMY, 1, PaymentMethod.CASH);
        Captain prakash = w6.captain("prakash"); // owes Rs.540
        String reason = w6.getMatchingService().ineligibilityReason(prakash, probe, w6.getClock().now());
        check("18 Captain with 540 dues on a cash ride -> not eligible (" + reason + ")",
                reason != null && reason.startsWith("blocked for cash"));
        check("18b Same captain is fine for a non-cash ride",
                w6.getMatchingService().ineligibilityReason(prakash,
                        w6.getRideService().bookRide(w6.customer("arun"), ChennaiPlaces.EGMORE, ChennaiPlaces.T_NAGAR,
                                VehicleType.CAB_ECONOMY, 1, PaymentMethod.WALLET), w6.getClock().now()) == null);
        check("18c KYC-pending captain is not eligible",
                "KYC pending".equals(w6.getMatchingService().ineligibilityReason(w6.captain("suresh"), probe,
                        w6.getClock().now())));
        check("18d Captain flagged only with 5+ ratings below 4.0", prakash.isFlagged()
                && !w6.captain("dinesh").isFlagged());

        ChennaiWorld w7 = new ChennaiWorld();
        Ride rematch = bookAndAssign(w7, w7.customer("bhavya"), ChennaiPlaces.T_NAGAR, ChennaiPlaces.GUINDY,
                VehicleType.AUTO, PaymentMethod.CASH);
        Captain quitter = rematch.getCaptain();
        Captain replacement = w7.getRideService().captainCancels(rematch);
        check("24b Captain cancels after accepting -> re-matched with a different captain",
                !quitter.equals(replacement) && rematch.getStatus() == RideStatus.CAPTAIN_ASSIGNED);

        // ---- Notifications, equality
        check("21 SmsNotifier.handles(RIDE_STARTED) is false and handles(RIDE_COMPLETED) is true",
                !new SmsNotifier(null).handles(RideEvent.RIDE_STARTED)
                        && new SmsNotifier(null).handles(RideEvent.RIDE_COMPLETED));
        check("24 Two Money.of(20) objects are equal with the same hashCode",
                Money.of(20).equals(Money.of(20)) && Money.of(20).hashCode() == Money.of(20).hashCode());
        check("24f Locations are equal by coordinates, not by name",
                new Location("A", 13.0, 80.1).equals(new Location("B", 13.0, 80.1)));
        check("24c Egmore -> Tambaram haversine distance is about 24 km",
                Math.abs(ChennaiPlaces.EGMORE.distanceTo(ChennaiPlaces.TAMBARAM) - 23.8) < 0.5);
        check("24d Vehicle.calculateBaseFare is final", isFinal(Vehicle.class, "calculateBaseFare", double.class,
                long.class));
        check("24e CabPremium overrides the average speed (42) while CabEconomy keeps 40",
                new CabPremium("TN-11-GH-0001", "Innova").averageSpeedKmph() == 42
                        && economy.averageSpeedKmph() == 40);

        // ---- Earnings: Worked Example 3 and a full day
        EarningsService earnings = new EarningsService();
        Captain rideCaptain = new Captain("Ride Captain", "+91 90000 00001", new Auto("TN-07-CD-0002", "Ape"),
                ChennaiPlaces.MYLAPORE);
        Captain noShowCaptain = new Captain("NoShow Captain", "+91 90000 00002", new Bike("TN-09-AB-0002", "Shine"),
                ChennaiPlaces.MYLAPORE);
        OutstandingFee oldFee = new OutstandingFee(Money.of(25), noShowCaptain, "RIDE-0",
                CancellationReason.CUSTOMER_NO_SHOW, night);
        earnings.recordPayment(rideCaptain, ex2, List.of(oldFee), PaymentMethod.CASH, night);
        LocalDateTime sameDay = night;
        check("25a Worked Example 3: ride captain earns 115.62",
                money(earnings.earningsOf(rideCaptain, sameDay.toLocalDate()).getEarnings(), "115.62"));
        check("25b Worked Example 3: no-show captain earns 20.00, commission 33.90, GST 8.48",
                money(earnings.earningsOf(noShowCaptain, sameDay.toLocalDate()).getEarnings(), "20.00")
                        && money(earnings.getCommission(), "33.90") && money(earnings.getGst(), "8.48"));
        check("25c Worked Example 3: ride captain adds 62.38 to dues", money(rideCaptain.getDuesOwed(), "62.38"));
        check("25d Example 3 books balance", earnings.isBalanced());

        ChennaiWorld w8 = new ChennaiWorld();
        completedRide(w8, w8.customer("arun"), ChennaiPlaces.EGMORE, ChennaiPlaces.TAMBARAM,
                VehicleType.CAB_ECONOMY, PaymentMethod.WALLET);
        w8.returnCaptainsToStands();
        completedRide(w8, w8.customer("bhavya"), ChennaiPlaces.T_NAGAR, ChennaiPlaces.GUINDY, VehicleType.AUTO,
                PaymentMethod.CASH);
        w8.returnCaptainsToStands();
        completedRide(w8, w8.customer("eswar"), ChennaiPlaces.EGMORE, ChennaiPlaces.T_NAGAR, VehicleType.BIKE,
                PaymentMethod.UPI);
        check("25 End of the day: EarningsService.isBalanced() is true", w8.getEarningsService().isBalanced()
                && !w8.getEarningsService().getTotalPaid().isZero());
    }

    private static boolean hasMethod(Class<?> type, String name) {
        for (Method m : type.getDeclaredMethods()) {
            if (m.getName().equals(name)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isFinal(Class<?> type, String name, Class<?>... params) throws NoSuchMethodException {
        return Modifier.isFinal(type.getDeclaredMethod(name, params).getModifiers());
    }
}
