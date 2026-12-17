package com.ridehailing.model.payment;

import com.ridehailing.exception.InsufficientWalletBalanceException;
import com.ridehailing.model.common.Money;
import com.ridehailing.model.user.Customer;

public class WalletPayment implements Payable {
    private final Customer customer;
    private PaymentStatus status = PaymentStatus.NOT_ATTEMPTED;
    private String message = "Not attempted";

    public WalletPayment(Customer customer) {
        this.customer = customer;
    }

    /** Narrows the interface's RideHailingException to the specific InsufficientWalletBalanceException. */
    @Override
    public PaymentStatus pay(Money amount) throws InsufficientWalletBalanceException {
        if (status != PaymentStatus.NOT_ATTEMPTED) {
            throw new IllegalStateException("This wallet payment object was already used");
        }
        try {
            customer.debitWallet(amount);
        } catch (InsufficientWalletBalanceException e) {
            status = PaymentStatus.FAILED;
            message = "Wallet failed: " + e.getMessage();
            throw e;
        }
        status = PaymentStatus.SUCCESS;
        message = "Wallet debited " + amount + ", balance now " + customer.getWalletBalance();
        return status;
    }

    @Override public PaymentMethod method() { return PaymentMethod.WALLET; }
    @Override public PaymentStatus status() { return status; }
    @Override public String resultMessage() { return message; }
}
