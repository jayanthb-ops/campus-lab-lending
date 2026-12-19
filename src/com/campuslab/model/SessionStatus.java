package com.campuslab.model;

/**
 * Execution lifecycle status for a scheduled laboratory session.
 */
public enum SessionStatus {
    PLANNED("Planned"),
    ACTIVE("In Progress"),
    COMPLETED("Completed"),
    CANCELLED("Cancelled");

    private final String displayName;

    SessionStatus(String displayName) {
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
