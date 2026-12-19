package com.campuslab.exception;

/**
 * Thrown when a referenced domain entity cannot be found.
 */
public class EntityNotFoundException extends LabSystemException {
    public EntityNotFoundException(String entityType, String id) {
        super(entityType + " not found with ID: " + id);
    }
}
