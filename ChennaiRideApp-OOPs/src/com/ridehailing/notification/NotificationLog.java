package com.ridehailing.notification;

import com.ridehailing.model.user.User;
import com.ridehailing.time.SimulatedClock;

import java.io.PrintStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Stores every message sent so it can be printed per user. */
public class NotificationLog {
    public record Entry(LocalDateTime time, String channel, User recipient, RideEvent event, String message) {
        @Override
        public String toString() {
            return String.format("%s [%-4s] %-19s %s", time.format(DateTimeFormatter.ofPattern("HH:mm")),
                    channel, event, message);
        }
    }

    private final SimulatedClock clock;
    private final List<Entry> entries = new ArrayList<>();

    public NotificationLog(SimulatedClock clock) {
        this.clock = clock;
    }

    public void record(String channel, User recipient, RideEvent event, String message) {
        entries.add(new Entry(clock.now(), channel, recipient, event, message));
    }

    public List<Entry> entriesFor(User user) {
        List<Entry> result = new ArrayList<>();
        for (Entry e : entries) {
            if (e.recipient().equals(user)) {
                result.add(e);
            }
        }
        return Collections.unmodifiableList(result);
    }

    public int size() {
        return entries.size();
    }

    public void printFor(User user, PrintStream out) {
        out.println("  Notifications for " + user.getName() + " (" + user.getId() + "):");
        for (Entry e : entriesFor(user)) {
            out.println("    " + e);
        }
    }
}
