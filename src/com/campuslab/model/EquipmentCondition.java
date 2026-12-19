package com.campuslab.model;

/**
 * Physical and operational condition of laboratory equipment.
 */
public enum EquipmentCondition {
    EXCELLENT("Excellent"),
    GOOD("Good"),
    FAIR("Fair"),
    DAMAGED("Damaged"),
    MISSING("Missing"),
    UNDER_REPAIR("Under Repair");

    private final String displayName;

    EquipmentCondition(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean isUsable() {
        return this == EXCELLENT || this == GOOD || this == FAIR;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
