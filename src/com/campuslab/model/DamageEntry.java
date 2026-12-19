package com.campuslab.model;

import java.io.Serializable;

/**
 * Structured record of equipment damage or missing items documented inside a SessionReport.
 */
public class DamageEntry implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String equipmentId;
    private final String equipmentName;
    private final int quantityAffected;
    private final String issueType; // DAMAGED or MISSING
    private final String description;

    public DamageEntry(String equipmentId, String equipmentName, int quantityAffected,
                       String issueType, String description) {
        this.equipmentId = equipmentId;
        this.equipmentName = equipmentName;
        this.quantityAffected = quantityAffected;
        this.issueType = issueType;
        this.description = description != null ? description : "";
    }

    public String getEquipmentId() {
        return equipmentId;
    }

    public String getEquipmentName() {
        return equipmentName;
    }

    public int getQuantityAffected() {
        return quantityAffected;
    }

    public String getIssueType() {
        return issueType;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        return "[" + issueType + "] " + equipmentName + " (" + equipmentId + ") x" + quantityAffected
                + (description.isBlank() ? "" : " — " + description);
    }
}
