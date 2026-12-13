package com.ridehailing.model.payment;

import com.ridehailing.model.common.Money;

import java.util.Locale;
import java.util.Random;

public class UpiPayment implements Payable {
    private final String upiId;
    private final boolean bankDown;
    private final Random random; // seeded, so the reference is repeatable
    private PaymentStatus status = PaymentStatus.NOT_ATTEMPTED;
    private String message = "Not attempted";

    public UpiPayment(String upiId, boolean bankDown, Random random) {
        this.upiId = upiId;
        this.bankDown = bankDown;
        this.random = random;
    }

    /** Narrower than the interface: declares NO checked exception. */
    @Override
    public PaymentStatus pay(Money amount) {
        if (status != PaymentStatus.NOT_ATTEMPTED) {
            throw new IllegalStateException("This UPI payment object was already used");
        }
        if (bankDown) {
            status = PaymentStatus.FAILED;
            message = "UPI failed: the bank behind " + upiId + " is facing an outage";
        } else {
            long reference = Math.floorMod(random.nextLong(), 1_000_000_000_000L);
            status = PaymentStatus.SUCCESS;
            message = String.format(Locale.US, "UPI paid %s from %s, ref %012d", amount, upiId, reference);
        }
        return status;
    }

    @Override public PaymentMethod method() { return PaymentMethod.UPI; }
    @Override public PaymentStatus status() { return status; }
    @Override public String resultMessage() { return message; }
}
