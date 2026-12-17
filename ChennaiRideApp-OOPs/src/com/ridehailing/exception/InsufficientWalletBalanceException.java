package com.ridehailing.exception;

import com.ridehailing.model.common.Money;

public class InsufficientWalletBalanceException extends RideHailingException {
    private final Money balance;
    private final Money required;

    public InsufficientWalletBalanceException(Money balance, Money required) {
        super("Insufficient wallet balance: have " + balance + ", need " + required);
        this.balance = balance;
        this.required = required;
    }

    public Money getBalance() {
        return balance;
    }

    public Money getRequired() {
        return required;
    }
}
