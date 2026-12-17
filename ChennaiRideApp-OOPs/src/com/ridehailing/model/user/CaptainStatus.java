package com.ridehailing.model.user;

public enum CaptainStatus {
    KYC_PENDING("KYC pending", false),
    OFFLINE("Offline", false),
    AVAILABLE("Available", true),
    ON_RIDE("On a ride", false);

    private final String label;
    private final boolean receivesOffers;

    CaptainStatus(String label, boolean receivesOffers) {
        this.label = label;
        this.receivesOffers = receivesOffers;
    }

    public String getLabel() {
        return label;
    }

    public boolean canReceiveOffers() {
        return receivesOffers;
    }
}
