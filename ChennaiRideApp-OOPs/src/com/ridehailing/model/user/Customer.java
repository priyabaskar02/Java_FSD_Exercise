package com.ridehailing.model.user;

import com.ridehailing.exception.InsufficientWalletBalanceException;
import com.ridehailing.model.common.Location;
import com.ridehailing.model.common.Money;
import com.ridehailing.model.ride.OutstandingFee;
import com.ridehailing.model.ride.Ride;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Customer extends User {
    private static final Money MAX_TOP_UP = Money.of(10_000);
    private static int lastId = 1000; // static ID counter

    private static synchronized String nextId() {
        return "CUS-" + (++lastId);
    }

    private final String upiId;
    private Money walletBalance = Money.ZERO;
    private final List<Ride> rideHistory = new ArrayList<>();
    private final List<OutstandingFee> outstandingFees = new ArrayList<>();
    private final Set<String> usedCoupons = new HashSet<>();

    public Customer(String name, String phone, String upiId, Location location) {
        super(nextId(), name, phone, location);
        if (upiId == null || !upiId.contains("@")) {
            throw new IllegalArgumentException("UPI id must contain '@': " + upiId);
        }
        this.upiId = upiId;
    }

    @Override
    public String getRole() {
        return "Customer";
    }

    public String getUpiId() {
        return upiId;
    }

    /** The bank part of the UPI id, e.g. 'okhdfcbank'. */
    public String getUpiBank() {
        return upiId.substring(upiId.indexOf('@') + 1);
    }

    /** The customer walks / travels somewhere. */
    public void updateLocation(Location newLocation) {
        moveTo(newLocation);
    }

    // ---- wallet ----
    public Money getWalletBalance() {
        return walletBalance;
    }

    public void topUpWallet(Money amount) {
        if (amount.isZero() || amount.isGreaterThan(MAX_TOP_UP)) {
            throw new IllegalArgumentException("Top-up must be above 0 and at most " + MAX_TOP_UP);
        }
        walletBalance = walletBalance.plus(amount);
    }

    /** All or nothing. */
    public void debitWallet(Money amount) throws InsufficientWalletBalanceException {
        if (amount.isGreaterThan(walletBalance)) {
            throw new InsufficientWalletBalanceException(walletBalance, amount);
        }
        walletBalance = walletBalance.minus(amount);
    }

    // ---- history ----
    public void addToHistory(Ride ride) {
        rideHistory.add(ride);
    }

    public List<Ride> getRideHistory() {
        return Collections.unmodifiableList(rideHistory);
    }

    // ---- outstanding cancellation / no-show fees ----
    public void addOutstandingFee(OutstandingFee fee) {
        outstandingFees.add(fee);
    }

    public List<OutstandingFee> getOutstandingFees() {
        return Collections.unmodifiableList(new ArrayList<>(outstandingFees));
    }

    public Money totalOutstandingFees() {
        Money total = Money.ZERO;
        for (OutstandingFee f : outstandingFees) {
            total = total.plus(f.getAmount());
        }
        return total;
    }

    public void settleFees(List<OutstandingFee> paid) {
        outstandingFees.removeAll(paid);
    }

    // ---- coupons ----
    public boolean hasUsedCoupon(String code) {
        return usedCoupons.contains(code.toUpperCase());
    }

    public void markCouponUsed(String code) {
        usedCoupons.add(code.toUpperCase());
    }
}
