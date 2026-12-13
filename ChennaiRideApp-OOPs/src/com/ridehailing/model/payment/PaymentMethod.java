package com.ridehailing.model.payment;

public enum PaymentMethod {
    UPI("UPI", true),
    CASH("Cash", false),
    WALLET("Wallet", true);

    private final String label;
    private final boolean digital;

    PaymentMethod(String label, boolean digital) {
        this.label = label;
        this.digital = digital;
    }

    public String getLabel() {
        return label;
    }

    public boolean isDigital() {
        return digital;
    }
}
