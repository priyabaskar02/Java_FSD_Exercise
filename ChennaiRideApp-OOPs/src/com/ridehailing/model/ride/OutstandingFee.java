package com.ridehailing.model.ride;

import com.ridehailing.model.common.Money;
import com.ridehailing.model.user.Captain;

import java.time.LocalDateTime;

/** Unpaid cancellation / no-show fee. The money belongs to the captain who lost their time. */
public final class OutstandingFee {
    private final Money amount;
    private final Captain captain;
    private final String rideId;
    private final CancellationReason reason;
    private final LocalDateTime createdAt;

    public OutstandingFee(Money amount, Captain captain, String rideId, CancellationReason reason,
                          LocalDateTime createdAt) {
        if (amount == null || captain == null || rideId == null || reason == null) {
            throw new IllegalArgumentException("Incomplete fee");
        }
        this.amount = amount;
        this.captain = captain;
        this.rideId = rideId;
        this.reason = reason;
        this.createdAt = createdAt;
    }

    public Money getAmount() { return amount; }
    public Captain getCaptain() { return captain; }
    public String getRideId() { return rideId; }
    public CancellationReason getReason() { return reason; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    @Override
    public String toString() {
        return amount + " (" + reason.getDescription() + ", " + rideId + ", owed to " + captain.getName() + ")";
    }
}
