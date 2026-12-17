package com.ridehailing.model.ride;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** One line of a ride's history. Immutable. */
public record TimelineEntry(LocalDateTime time, RideStatus status, String note) {
    private static final DateTimeFormatter HM = DateTimeFormatter.ofPattern("HH:mm");

    @Override
    public String toString() {
        return String.format("%s  %-16s %s", time.format(HM), status.getLabel(), note);
    }
}
