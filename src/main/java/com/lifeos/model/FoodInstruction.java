package com.lifeos.model;

public enum FoodInstruction {
    BEFORE_FOOD("Before Food"),
    AFTER_FOOD("After Food"),
    WITH_FOOD("With Food"),
    ANYTIME("Anytime");

    private final String displayName;

    FoodInstruction(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
