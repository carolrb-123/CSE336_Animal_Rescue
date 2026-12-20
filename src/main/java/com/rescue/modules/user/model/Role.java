package com.rescue.modules.user.model;

public enum Role {
    ADMIN("Admin"),
    VOLUNTEER("Volunteer"),
    DONOR("Donor");

    private final String displayName;

    Role(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static Role fromString(String text) {
        for (Role role : values()) {
            if (role.name().equalsIgnoreCase(text) || role.displayName.equalsIgnoreCase(text)) {
                return role;
            }
        }
        throw new IllegalArgumentException("Unknown role: " + text);
    }

    @Override
    public String toString() {
        return displayName;
    }
}