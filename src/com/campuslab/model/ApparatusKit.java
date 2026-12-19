package com.campuslab.model;

/**
 * Modular Physics & Chemistry apparatus kit containing bundled experimental sub-components.
 */
public class ApparatusKit extends Equipment {
    private static final long serialVersionUID = 1L;

    private String apparatusSetup;
    private String bundledComponents;

    public ApparatusKit(String id, String name, String laboratoryId, int totalQuantity,
                        EquipmentCondition condition, String manufacturer, String description,
                        String apparatusSetup, String bundledComponents) {
        super(id, name, EquipmentCategory.PHYSICS_APPARATUS, laboratoryId, totalQuantity, condition, manufacturer, description);
        this.apparatusSetup = apparatusSetup != null ? apparatusSetup : "";
        this.bundledComponents = bundledComponents != null ? bundledComponents : "";
    }

    @Override
    public String getSpecificDetails() {
        return "Setup: " + apparatusSetup + " | Bundle: " + bundledComponents;
    }

    @Override
    public boolean requiresPreCheckoutCheck() {
        return true; // Verify apparatus parts checklist before checkout
    }

    public String getApparatusSetup() {
        return apparatusSetup;
    }

    public void setApparatusSetup(String apparatusSetup) {
        this.apparatusSetup = apparatusSetup != null ? apparatusSetup : "";
    }

    public String getBundledComponents() {
        return bundledComponents;
    }

    public void setBundledComponents(String bundledComponents) {
        this.bundledComponents = bundledComponents != null ? bundledComponents : "";
    }
}
