package com.campuslab.model;

/**
 * Approval workflow states for an individual session report.
 */
public enum ReportStatus {
    DRAFT("Draft"),
    SUBMITTED("Submitted to Lab Faculty"),
    CORRECTIONS_REQUESTED("Corrections Requested"),
    APPROVED_LOCKED("Approved & Locked");

    private final String displayName;

    ReportStatus(String displayName) {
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
