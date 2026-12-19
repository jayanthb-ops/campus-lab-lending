package com.campuslab.model;

/**
 * Audit event categories recorded in LendingTransaction history.
 */
public enum TransactionType {
    REQUESTED("Requested"),
    APPROVED("Approved"),
    REJECTED("Rejected"),
    CHECKED_OUT("Checked Out"),
    RETURNED("Returned"),
    VERIFIED("Verified"),
    DAMAGE_FLAGGED("Damage/Missing Flagged");

    private final String displayName;

    TransactionType(String displayName) {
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
