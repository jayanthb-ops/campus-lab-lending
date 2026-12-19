package com.campuslab.model;

/**
 * General laboratory power supplies, hardware tools, and computing peripherals.
 */
public class LabTool extends Equipment {
    private static final long serialVersionUID = 1L;

    private String powerOrSpecRating;
    private boolean safetyGearRequired;

    public LabTool(String id, String name, EquipmentCategory category, String laboratoryId, int totalQuantity,
                   EquipmentCondition condition, String manufacturer, String description,
                   String powerOrSpecRating, boolean safetyGearRequired) {
        super(id, name, category, laboratoryId, totalQuantity, condition, manufacturer, description);
        this.powerOrSpecRating = powerOrSpecRating != null ? powerOrSpecRating : "";
        this.safetyGearRequired = safetyGearRequired;
    }

    @Override
    public String getSpecificDetails() {
        return "Rating/Spec: " + powerOrSpecRating + " | Safety Gear: " + (safetyGearRequired ? "Required" : "Standard");
    }

    @Override
    public boolean requiresPreCheckoutCheck() {
        return safetyGearRequired;
    }

    public String getPowerOrSpecRating() {
        return powerOrSpecRating;
    }

    public void setPowerOrSpecRating(String powerOrSpecRating) {
        this.powerOrSpecRating = powerOrSpecRating;
    }

    public boolean isSafetyGearRequired() {
        return safetyGearRequired;
    }

    public void setSafetyGearRequired(boolean safetyGearRequired) {
        this.safetyGearRequired = safetyGearRequired;
    }
}
