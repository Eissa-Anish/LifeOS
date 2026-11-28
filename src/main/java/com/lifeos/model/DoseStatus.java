package com.lifeos.model;

public enum DoseStatus {
    TAKEN("Taken"),
    MISSED("Missed");

    private final String displayName;

    DoseStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
