package com.campuslab.model;

/**
 * Precision measuring or testing instrument (oscilloscope, multimeter, signal generator, etc.).
 */
public class MeasuringInstrument extends Equipment {
    private static final long serialVersionUID = 1L;

    private String measurementRange;
    private boolean calibrated;

    public MeasuringInstrument(String id, String name, String laboratoryId, int totalQuantity,
                               EquipmentCondition condition, String manufacturer, String description,
                               String measurementRange, boolean calibrated) {
        super(id, name, EquipmentCategory.MEASURING_INSTRUMENT, laboratoryId, totalQuantity, condition, manufacturer, description);
        this.measurementRange = measurementRange != null ? measurementRange : "";
        this.calibrated = calibrated;
    }

    @Override
    public String getSpecificDetails() {
        return "Range: " + measurementRange + " | Calibrated: " + (calibrated ? "Yes" : "Needs Calibration");
    }

    @Override
    public boolean requiresPreCheckoutCheck() {
        return !calibrated;
    }

    public String getMeasurementRange() {
        return measurementRange;
    }

    public void setMeasurementRange(String measurementRange) {
        this.measurementRange = measurementRange;
    }

    public boolean isCalibrated() {
        return calibrated;
    }

    public void setCalibrated(boolean calibrated) {
        this.calibrated = calibrated;
    }
}
