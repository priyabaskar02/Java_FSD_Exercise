package com.ridehailing.model.payment;

import com.ridehailing.exception.RideHailingException;
import com.ridehailing.model.common.Money;

/** Anything a ride can be paid with. One-shot: a second pay() throws IllegalStateException. */
public interface Payable {
    PaymentStatus pay(Money amount) throws RideHailingException;

    PaymentMethod method();

    PaymentStatus status();

    String resultMessage();
}
