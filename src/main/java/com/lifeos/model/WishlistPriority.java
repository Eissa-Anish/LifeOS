package com.lifeos.model;

public enum WishlistPriority {
    LOW("Low"),
    MEDIUM("Medium"),
    HIGH("High");

    private final String displayName;

    WishlistPriority(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() { return displayName; }
}
