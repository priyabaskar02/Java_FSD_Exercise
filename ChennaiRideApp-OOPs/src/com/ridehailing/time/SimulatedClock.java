package com.ridehailing.time;

import java.time.LocalDateTime;

/** Fake clock so every run prints exactly the same output. */
public class SimulatedClock {
    private LocalDateTime now;

    public SimulatedClock(LocalDateTime start) {
        if (start == null) {
            throw new IllegalArgumentException("Start time is required");
        }
        this.now = start;
    }

    public LocalDateTime now() {
        return now;
    }

    public void advanceMinutes(long minutes) {
        if (minutes < 0) {
            throw new IllegalArgumentException("Time cannot go backwards");
        }
        now = now.plusMinutes(minutes);
    }

    public void advanceTo(LocalDateTime target) {
        if (target.isBefore(now)) {
            throw new IllegalArgumentException("Time cannot go backwards: " + target + " < " + now);
        }
        now = target;
    }
}
