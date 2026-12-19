package com.campuslab.model;

import com.campuslab.exception.InsufficientEquipmentException;
import com.campuslab.exception.ValidationException;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Abstract base class for laboratory equipment.
 * Encapsulates quantity tracking, status transitions, condition tracking, and lending rules.
 */
public abstract class Equipment implements Identifiable, Lendable, Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private String name;
    private EquipmentCategory category;
    private String laboratoryId;
    private int totalQuantity;
    private int availableQuantity;
    private int damagedQuantity;
    private EquipmentCondition condition;
    private EquipmentStatus status;
    private String manufacturer;
    private String description;
    private LocalDateTime lastUpdated;

    protected Equipment(String id, String name, EquipmentCategory category, String laboratoryId,
                        int totalQuantity, EquipmentCondition condition, String manufacturer, String description) {
        if (totalQuantity < 0) {
            throw new ValidationException("Total quantity cannot be negative.");
        }
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.name = Objects.requireNonNull(name, "name must not be null");
        this.category = Objects.requireNonNull(category, "category must not be null");
        this.laboratoryId = laboratoryId;
        this.totalQuantity = totalQuantity;
        this.availableQuantity = totalQuantity;
        this.damagedQuantity = 0;
        this.condition = condition != null ? condition : EquipmentCondition.GOOD;
        this.manufacturer = manufacturer != null ? manufacturer : "";
        this.description = description != null ? description : "";
        this.lastUpdated = LocalDateTime.now();
        recomputeStatus();
    }

    public abstract String getSpecificDetails();

    public abstract boolean requiresPreCheckoutCheck();

    public void recomputeStatus() {
        if (status == EquipmentStatus.RETIRED || status == EquipmentStatus.UNDER_MAINTENANCE) {
            return;
        }
        if (!condition.isUsable() && availableQuantity == 0 && totalQuantity > 0) {
            status = EquipmentStatus.UNDER_MAINTENANCE;
            return;
        }
        if (availableQuantity <= 0) {
            status = EquipmentStatus.FULLY_IN_USE;
        } else if (availableQuantity < totalQuantity) {
            status = EquipmentStatus.PARTIALLY_ALLOCATED;
        } else {
            status = EquipmentStatus.AVAILABLE;
        }
    }

    public void setMaintenanceMode(boolean maintenance) {
        if (maintenance) {
            this.status = EquipmentStatus.UNDER_MAINTENANCE;
        } else {
            this.status = EquipmentStatus.AVAILABLE;
            recomputeStatus();
        }
        this.lastUpdated = LocalDateTime.now();
    }

    @Override
    public boolean isAvailableForQuantity(int quantity) {
        return quantity > 0
                && status != EquipmentStatus.UNDER_MAINTENANCE
                && status != EquipmentStatus.RETIRED
                && condition.isUsable()
                && availableQuantity >= quantity;
    }

    @Override
    public void allocate(int quantity) {
        if (quantity <= 0) {
            throw new ValidationException("Checkout quantity must be positive.");
        }
        if (status == EquipmentStatus.UNDER_MAINTENANCE || status == EquipmentStatus.RETIRED) {
            throw new InsufficientEquipmentException("Equipment " + id + " (" + name + ") is currently " + status + ".");
        }
        if (!condition.isUsable()) {
            throw new InsufficientEquipmentException("Equipment " + id + " (" + name + ") condition is " + condition + ".");
        }
        if (availableQuantity < quantity) {
            throw new InsufficientEquipmentException("Only " + availableQuantity + " unit(s) of " + name + " available (requested " + quantity + ").");
        }
        availableQuantity -= quantity;
        recomputeStatus();
        lastUpdated = LocalDateTime.now();
    }

    @Override
    public void release(int quantity, EquipmentCondition returnedCondition, int damagedOrMissingCount) {
        if (quantity <= 0) {
            throw new ValidationException("Returned quantity must be positive.");
        }
        if (damagedOrMissingCount < 0 || damagedOrMissingCount > quantity) {
            throw new ValidationException("Damaged/missing count must be between 0 and " + quantity + ".");
        }
        int usableReturned = quantity - damagedOrMissingCount;
        availableQuantity = Math.min(totalQuantity, availableQuantity + usableReturned);
        damagedQuantity += damagedOrMissingCount;

        if (returnedCondition != null) {
            this.condition = returnedCondition;
        } else if (damagedOrMissingCount > 0 && usableReturned == 0) {
            this.condition = EquipmentCondition.DAMAGED;
        }
        recomputeStatus();
        lastUpdated = LocalDateTime.now();
    }

    @Override
    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new ValidationException("Equipment name cannot be blank.");
        }
        this.name = name.trim();
        this.lastUpdated = LocalDateTime.now();
    }

    public EquipmentCategory getCategory() {
        return category;
    }

    public void setCategory(EquipmentCategory category) {
        this.category = category;
        this.lastUpdated = LocalDateTime.now();
    }

    public String getLaboratoryId() {
        return laboratoryId;
    }

    public void setLaboratoryId(String laboratoryId) {
        this.laboratoryId = laboratoryId;
        this.lastUpdated = LocalDateTime.now();
    }

    public int getTotalQuantity() {
        return totalQuantity;
    }

    public void setTotalQuantity(int newTotalQuantity) {
        if (newTotalQuantity < 0) {
            throw new ValidationException("Total quantity cannot be negative.");
        }
        int unavailable = Math.max(0, totalQuantity - availableQuantity);
        if (newTotalQuantity < unavailable) {
            throw new ValidationException(
                    "Total quantity cannot be less than checked-out and damaged units (" + unavailable + ").");
        }
        int delta = newTotalQuantity - totalQuantity;
        this.totalQuantity = newTotalQuantity;
        this.availableQuantity = Math.max(0, Math.min(newTotalQuantity, availableQuantity + delta));
        recomputeStatus();
        this.lastUpdated = LocalDateTime.now();
    }

    public int getAvailableQuantity() {
        return availableQuantity;
    }

    public void setAvailableQuantity(int availableQuantity) {
        this.availableQuantity = Math.max(0, Math.min(totalQuantity, availableQuantity));
        recomputeStatus();
        this.lastUpdated = LocalDateTime.now();
    }

    public int getDamagedQuantity() {
        return damagedQuantity;
    }

    public void setDamagedQuantity(int damagedQuantity) {
        this.damagedQuantity = Math.max(0, damagedQuantity);
        this.lastUpdated = LocalDateTime.now();
    }

    public EquipmentCondition getCondition() {
        return condition;
    }

    public void setCondition(EquipmentCondition condition) {
        this.condition = condition;
        recomputeStatus();
        this.lastUpdated = LocalDateTime.now();
    }

    public EquipmentStatus getStatus() {
        return status;
    }

    public void setStatus(EquipmentStatus status) {
        this.status = status;
        this.lastUpdated = LocalDateTime.now();
    }

    public String getManufacturer() {
        return manufacturer;
    }

    public void setManufacturer(String manufacturer) {
        this.manufacturer = manufacturer;
        this.lastUpdated = LocalDateTime.now();
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
        this.lastUpdated = LocalDateTime.now();
    }

    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }

    @Override
    public String toString() {
        return id + " — " + name + " (" + availableQuantity + "/" + totalQuantity + " avail)";
    }
}
