package com.campuslab.exception;

/**
 * Thrown when requested equipment quantity exceeds available stock or equipment is unavailable.
 */
public class InsufficientEquipmentException extends LabSystemException {
    public InsufficientEquipmentException(String message) {
        super(message);
    }
}
