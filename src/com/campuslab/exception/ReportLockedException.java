package com.campuslab.exception;

/**
 * Thrown when attempting to modify a session report that has already been approved and locked.
 */
public class ReportLockedException extends LabSystemException {
    public ReportLockedException(String reportId) {
        super("Session report " + reportId + " is approved and locked; no further modifications are allowed.");
    }
}
