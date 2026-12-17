package com.ridehailing.model.ride;

public enum CancellationReason {
    CUSTOMER_CHANGED_PLANS("Customer changed plans", Party.CUSTOMER),
    CUSTOMER_NO_SHOW("Customer did not show up", Party.CAPTAIN),
    OTP_FAILED("Wrong OTP entered 3 times", Party.SYSTEM),
    NO_CAPTAIN_AVAILABLE("No captain available", Party.SYSTEM);

    /** Who is allowed to cancel with this reason. */
    public enum Party { CUSTOMER, CAPTAIN, SYSTEM }

    private final String description;
    private final Party allowedParty;

    CancellationReason(String description, Party allowedParty) {
        this.description = description;
        this.allowedParty = allowedParty;
    }

    public String getDescription() {
        return description;
    }

    public Party getAllowedParty() {
        return allowedParty;
    }
}
