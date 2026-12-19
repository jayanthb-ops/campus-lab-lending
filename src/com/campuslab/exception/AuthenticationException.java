package com.campuslab.exception;

/**
 * Thrown when login credentials are invalid.
 */
public class AuthenticationException extends LabSystemException {
    public AuthenticationException(String message) {
        super(message);
    }
}
