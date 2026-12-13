package com.ridehailing.notification;

import com.ridehailing.model.user.User;

import java.util.EnumSet;
import java.util.Set;

/** SMS costs money, so only important events are sent. */
public class SmsNotifier implements Notifier {
    private static final Set<RideEvent> IMPORTANT = EnumSet.of(RideEvent.CAPTAIN_ASSIGNED,
            RideEvent.RIDE_COMPLETED, RideEvent.PAYMENT_SUCCESS, RideEvent.PAYMENT_FAILED, RideEvent.RIDE_CANCELLED);

    private final NotificationLog log;

    public SmsNotifier(NotificationLog log) {
        this.log = log;
    }

    @Override
    public void notify(User recipient, RideEvent event, String message) {
        log.record("SMS", recipient, event, message);
    }

    @Override
    public boolean handles(RideEvent event) {
        return IMPORTANT.contains(event);
    }
}
