package com.campuslab.exception;

/**
 * Base exception for all domain and business-rule errors in the Campus Lab system.
 */
public class LabSystemException extends RuntimeException {
    public LabSystemException(String message) {
        super(message);
    }

    public LabSystemException(String message, Throwable cause) {
        super(message, cause);
    }
}
