package com.ridehailing.app;

import com.ridehailing.exception.RideHailingException;
import com.ridehailing.model.common.ChennaiPlaces;
import com.ridehailing.model.common.Location;
import com.ridehailing.model.common.Money;
import com.ridehailing.model.user.Captain;
import com.ridehailing.model.user.Customer;
import com.ridehailing.model.vehicle.Auto;
import com.ridehailing.model.vehicle.Bike;
import com.ridehailing.model.vehicle.CabEconomy;
import com.ridehailing.model.vehicle.CabPremium;
import com.ridehailing.notification.NotificationLog;
import com.ridehailing.notification.Notifier;
import com.ridehailing.notification.PushNotifier;
import com.ridehailing.notification.SmsNotifier;
import com.ridehailing.service.CaptainService;
import com.ridehailing.service.CustomerService;
import com.ridehailing.service.EarningsService;
import com.ridehailing.service.FareService;
import com.ridehailing.service.MatchingService;
import com.ridehailing.service.PaymentService;
import com.ridehailing.service.RatingService;
import com.ridehailing.service.RideService;
import com.ridehailing.time.SimulatedClock;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/** Wires every service together and seeds the city with customers and captains. */
public class ChennaiWorld {
    public static final LocalDateTime DAY_START = LocalDateTime.of(2025, 6, 16, 8, 30);

    private final SimulatedClock clock = new SimulatedClock(DAY_START);
    private final NotificationLog notificationLog = new NotificationLog(clock);
    private final CustomerService customerService = new CustomerService();
    private final CaptainService captainService = new CaptainService();
    private final FareService fareService = new FareService();
    private final MatchingService matchingService = new MatchingService(captainService);
    private final PaymentService paymentService = new PaymentService(new Random(7));   // seeded
    private final EarningsService earningsService = new EarningsService();
    private final RatingService ratingService = new RatingService(captainService);
    private final RideService rideService;

    private final Map<String, Customer> customers = new LinkedHashMap<>();
    private final Map<String, Captain> captains = new LinkedHashMap<>();
    private final Map<String, Location> stands = new LinkedHashMap<>(); // captain id -> home stand

    public ChennaiWorld() {
        List<Notifier> notifiers = List.of(new PushNotifier(notificationLog), new SmsNotifier(notificationLog));
        this.rideService = new RideService(clock, fareService, captainService, matchingService, paymentService,
                earningsService, notifiers, new Random(42)); // seeded OTPs
        seedCustomers();
        seedCaptains();
    }

    private void seedCustomers() {
        addCustomer("arun", new Customer("Arun Kumar", "+91 98401 23456", "arun@okhdfcbank", ChennaiPlaces.EGMORE), 1000);
        addCustomer("bhavya", new Customer("Bhavya Raj", "+91 98402 34567", "bhavya@oksbi", ChennaiPlaces.T_NAGAR), 500);
        addCustomer("karthik", new Customer("Karthik S", "+91 98403 45678", "karthik@okicici", ChennaiPlaces.GUINDY), 50);
        addCustomer("divya", new Customer("Divya M", "+91 98404 56789", "divya@okaxis", ChennaiPlaces.ANNA_NAGAR), 300);
        addCustomer("eswar", new Customer("Eswar P", "+91 98405 67890", "eswar@okhdfcbank", ChennaiPlaces.EGMORE), 0);
        addCustomer("fathima", new Customer("Fathima N", "+91 98406 78901", "fathima@okicici", ChennaiPlaces.CHENNAI_CENTRAL), 800);
    }

    private void addCustomer(String key, Customer c, long wallet) {
        customerService.register(c);
        if (wallet > 0) {
            c.topUpWallet(Money.of(wallet));
        }
        customers.put(key, c);
    }

    private void seedCaptains() {
        // key, captain, home stand, goes online?
        addCaptain("murugan", new Captain("Murugan", "+91 90001 00001",
                new Bike("TN-09-AB-1001", "Honda Shine", "Black"), ChennaiPlaces.T_NAGAR, 8.0), ChennaiPlaces.T_NAGAR, true);   // short trips only
        addCaptain("selvam", new Captain("Selvam", "+91 90001 00002",
                new Bike("TN-09-AB-1002", "Bajaj Pulsar", "Red"), ChennaiPlaces.NUNGAMBAKKAM), ChennaiPlaces.NUNGAMBAKKAM, true);
        addCaptain("ravi", new Captain("Ravi", "+91 90001 00003",
                new Auto("TN-07-CD-2001", "Bajaj RE", "Yellow"), ChennaiPlaces.CHENNAI_CENTRAL, 60.0, 0, 0,
                Money.of(470)), ChennaiPlaces.CHENNAI_CENTRAL, true);                                                           // close to the cash limit
        addCaptain("siva", new Captain("Siva", "+91 90001 00004",
                new Auto("TN-07-CD-2002", "Piaggio Ape", "Yellow"), ChennaiPlaces.MYLAPORE), ChennaiPlaces.MYLAPORE, true);
        addCaptain("dinesh", new Captain("Dinesh", "+91 90001 00005",
                new CabEconomy("TN-10-EF-3001", "Maruti Dzire"), ChennaiPlaces.CHENNAI_CENTRAL), ChennaiPlaces.CHENNAI_CENTRAL, true);
        addCaptain("prakash", new Captain("Prakash", "+91 90001 00006",
                new CabEconomy("TN-10-EF-3002", "Hyundai Xcent", "Silver"), ChennaiPlaces.ANNA_NAGAR, 60.0, 6, 21,
                Money.of(540)), ChennaiPlaces.ANNA_NAGAR, true);                                                                // high dues + poor ratings
        addCaptain("arjun", new Captain("Arjun", "+91 90001 00007",
                new CabPremium("TN-11-GH-4001", "Toyota Innova", "Grey"), ChennaiPlaces.ADYAR), ChennaiPlaces.ADYAR, true);
        addCaptain("suresh", new Captain("Suresh", "+91 90001 00008",
                new CabPremium("TN-11-GH-4002", "Honda City", "Black"), ChennaiPlaces.KOYAMBEDU), ChennaiPlaces.KOYAMBEDU, false); // KYC pending
    }

    private void addCaptain(String key, Captain c, Location stand, boolean online) {
        captainService.register(c);
        if (online) {
            try {
                captainService.onboard(c, stand, clock.now());
            } catch (RideHailingException e) {
                throw new IllegalStateException("Seed data is wrong: " + e.getMessage(), e);
            }
        }
        captains.put(key, c);
        stands.put(c.getId(), stand);
    }

    /** Every free captain drives back to their usual stand (offline -> online at the stand). */
    public void returnCaptainsToStands() {
        for (Captain c : captains.values()) {
            if (c.getStatus().canReceiveOffers()) {
                try {
                    c.goOffline();
                    c.goOnline(stands.get(c.getId()), clock.now());
                } catch (RideHailingException e) {
                    throw new IllegalStateException(e.getMessage(), e);
                }
            }
        }
    }

    public Customer customer(String key) { return customers.get(key); }
    public Captain captain(String key) { return captains.get(key); }
    public SimulatedClock getClock() { return clock; }
    public NotificationLog getNotificationLog() { return notificationLog; }
    public CustomerService getCustomerService() { return customerService; }
    public CaptainService getCaptainService() { return captainService; }
    public FareService getFareService() { return fareService; }
    public MatchingService getMatchingService() { return matchingService; }
    public PaymentService getPaymentService() { return paymentService; }
    public EarningsService getEarningsService() { return earningsService; }
    public RatingService getRatingService() { return ratingService; }
    public RideService getRideService() { return rideService; }
}
