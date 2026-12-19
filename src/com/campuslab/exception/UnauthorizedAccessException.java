package com.campuslab.exception;

/**
 * Thrown when a user attempts an action outside their role or assigned laboratory.
 */
public class UnauthorizedAccessException extends LabSystemException {
    public UnauthorizedAccessException(String message) {
        super(message);
    }
}
