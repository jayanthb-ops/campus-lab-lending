package com.campuslab.model;

/**
 * Physics & Chemistry equipment categories with short ID prefixes for unique equipment ID generation.
 */
public enum EquipmentCategory {
    PHYSICS_APPARATUS("Physics Apparatus Kit", "PHY"),
    MEASURING_INSTRUMENT("Measuring Instrument", "MSI"),
    CHEMICAL_GLASSWARE("Chemical Glassware", "GLS"),
    THERMAL_SAFETY_TOOL("Thermal & Safety Gear", "THM"),
    LAB_SENSOR_LOGGER("Sensor & Data Logger", "SNS");

    private final String displayName;
    private final String idPrefix;

    EquipmentCategory(String displayName, String idPrefix) {
        this.displayName = displayName;
        this.idPrefix = idPrefix;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getIdPrefix() {
        return idPrefix;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
