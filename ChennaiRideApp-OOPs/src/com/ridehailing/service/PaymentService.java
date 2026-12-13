package com.ridehailing.service;

import com.ridehailing.exception.RideHailingException;
import com.ridehailing.model.common.Money;
import com.ridehailing.model.payment.CashPayment;
import com.ridehailing.model.payment.Payable;
import com.ridehailing.model.payment.PaymentMethod;
import com.ridehailing.model.payment.PaymentStatus;
import com.ridehailing.model.payment.UpiPayment;
import com.ridehailing.model.payment.WalletPayment;
import com.ridehailing.model.user.Customer;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class PaymentService {
    private static final class Outage {
        private final LocalDateTime from;
        private final LocalDateTime to;

        private Outage(LocalDateTime from, LocalDateTime to) {
            this.from = from;
            this.to = to;
        }

        private boolean covers(LocalDateTime t) {
            return !t.isBefore(from) && t.isBefore(to);
        }
    }

    private final Random random;
    private final Map<String, List<Outage>> outages = new HashMap<>();

    public PaymentService(Random random) {
        this.random = random;
    }

    public void addBankOutage(String bank, LocalDateTime from, LocalDateTime to) {
        outages.computeIfAbsent(bank, k -> new ArrayList<>()).add(new Outage(from, to));
    }

    public boolean isBankDown(String bank, LocalDateTime at) {
        for (Outage o : outages.getOrDefault(bank, List.of())) {
            if (o.covers(at)) {
                return true;
            }
        }
        return false;
    }

    /** Factory: the only place that knows the concrete payment classes. */
    public Payable create(PaymentMethod method, Customer customer, LocalDateTime at) {
        switch (method) {
            case UPI:
                return new UpiPayment(customer.getUpiId(), isBankDown(customer.getUpiBank(), at), random);
            case WALLET:
                return new WalletPayment(customer);
            case CASH:
                return new CashPayment();
            default:
                throw new IllegalArgumentException("Unsupported payment method " + method);
        }
    }

    /**
     * Dynamic dispatch: we only know it is a Payable. No instanceof anywhere.
     * Business failures (like a low wallet) are turned into a FAILED status.
     */
    public PaymentStatus collect(Payable payable, Money amount) {
        try {
            return payable.pay(amount);
        } catch (RideHailingException e) {
            return payable.status();
        }
    }
}
