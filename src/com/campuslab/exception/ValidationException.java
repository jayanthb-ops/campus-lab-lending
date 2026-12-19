package com.campuslab.exception;

/**
 * Thrown when user input or entity state violates domain validation rules.
 */
public class ValidationException extends LabSystemException {
    public ValidationException(String message) {
        super(message);
    }
}
