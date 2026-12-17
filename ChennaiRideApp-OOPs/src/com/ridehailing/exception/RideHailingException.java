package com.ridehailing.exception;

/**
 * Root of all BUSINESS failures (checked on purpose: the caller must decide what to do).
 * Programming mistakes use IllegalArgumentException / IllegalStateException instead.
 */
public class RideHailingException extends Exception {
    public RideHailingException(String message) {
        super(message);
    }
}
