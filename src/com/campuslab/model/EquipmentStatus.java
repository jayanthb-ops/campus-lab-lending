package com.campuslab.model;

/**
 * Availability state of an equipment inventory entry.
 */
public enum EquipmentStatus {
    AVAILABLE("Available"),
    PARTIALLY_ALLOCATED("Partially In Use"),
    FULLY_IN_USE("Fully In Use"),
    UNDER_MAINTENANCE("Under Maintenance"),
    RETIRED("Retired");

    private final String displayName;

    EquipmentStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
