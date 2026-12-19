package com.campuslab.model;

/**
 * Lifecycle states for a teacher's equipment lending request.
 */
public enum RequestStatus {
    PENDING("Pending Approval"),
    APPROVED("Approved"),
    REJECTED("Rejected"),
    CHECKED_OUT("Checked Out"),
    RETURNED("Returned (Awaiting Verification)"),
    VERIFIED("Verified & Closed");

    private final String displayName;

    RequestStatus(String displayName) {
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
