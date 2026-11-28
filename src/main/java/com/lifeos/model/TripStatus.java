package com.lifeos.model;

public enum TripStatus {
    PLANNED("Planned"),
    BOOKED("Booked"),
    COMPLETED("Completed");

    private final String displayName;

    TripStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() { return displayName; }
}
