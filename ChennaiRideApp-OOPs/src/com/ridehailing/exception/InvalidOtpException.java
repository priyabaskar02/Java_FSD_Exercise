package com.ridehailing.exception;

public class InvalidOtpException extends RideHailingException {
    private final int attemptsLeft;

    public InvalidOtpException(int attemptsLeft) {
        super(attemptsLeft > 0
                ? "Wrong OTP - " + attemptsLeft + " attempt(s) left"
                : "Wrong OTP 3 times - ride cancelled automatically (no fee)");
        this.attemptsLeft = attemptsLeft;
    }

    public int getAttemptsLeft() {
        return attemptsLeft;
    }
}
