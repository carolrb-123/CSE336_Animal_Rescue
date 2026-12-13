
package com.rescue.modules.donation.factory;

public enum DonationType {

    ONLINE("Online"),
    CHEQUE("Cheque"),
    IN_KIND("In-kind");

    private final String displayName;

    DonationType(String displayName) {
        this.displayName = displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
