package com.campuslab.model;

/**
 * Capability interface for equipment that can be checked out and returned.
 */
public interface Lendable {
    boolean isAvailableForQuantity(int quantity);

    void allocate(int quantity);

    void release(int quantity, EquipmentCondition returnedCondition, int damagedOrMissingCount);
}
