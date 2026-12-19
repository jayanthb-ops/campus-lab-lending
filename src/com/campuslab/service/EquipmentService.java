package com.campuslab.service;

import com.campuslab.exception.EntityNotFoundException;
import com.campuslab.exception.ValidationException;
import com.campuslab.model.*;
import com.campuslab.repository.DataStore;
import com.campuslab.util.IdGenerator;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Module 2 — Equipment Management Service.
 * Handles polymorphic equipment creation, updates, lab assignment, stream search/filter, and status/condition tracking.
 */
public class EquipmentService {
    private final DataStore dataStore;
    private final AuthService authService;

    public EquipmentService(DataStore dataStore, AuthService authService) {
        this.dataStore = dataStore;
        this.authService = authService;
    }

    public Equipment addEquipment(String name, EquipmentCategory category, String laboratoryId,
                                  int totalQuantity, EquipmentCondition condition, String manufacturer,
                                  String description, String specOne, String specTwo, boolean flag) {
        authService.requireLabFacultyForLab(laboratoryId);
        validateEquipmentFields(name, category, laboratoryId, condition, totalQuantity, true);

        String id = IdGenerator.nextId("EQ-" + category.getIdPrefix(), dataStore.equipment());
        Equipment created = switch (category) {
            case PHYSICS_APPARATUS -> new ApparatusKit(
                    id, name.trim(), laboratoryId, totalQuantity, condition,
                    manufacturer, description, specOne, specTwo);
            case MEASURING_INSTRUMENT -> new MeasuringInstrument(
                    id, name.trim(), laboratoryId, totalQuantity, condition,
                    manufacturer, description, specOne, flag);
            case CHEMICAL_GLASSWARE, THERMAL_SAFETY_TOOL, LAB_SENSOR_LOGGER -> new LabTool(
                    id, name.trim(), category, laboratoryId, totalQuantity, condition,
                    manufacturer, description, specOne, flag);
        };
        dataStore.equipment().save(created);
        dataStore.notifyChanged("EQUIPMENT_ADDED");
        return created;
    }

    public Equipment updateEquipment(String equipmentId, String name, String targetLaboratoryId,
                                     int totalQuantity, EquipmentCondition condition, String manufacturer,
                                     String description, String specOne, String specTwo, boolean flag) {
        Equipment existing = getEquipmentById(equipmentId);
        // Must have access to current lab, and if reassigning, also to target lab
        authService.requireLabFacultyForLab(existing.getLaboratoryId());
        if (!existing.getLaboratoryId().equals(targetLaboratoryId)) {
            authService.requireLabFacultyForLab(targetLaboratoryId);
        }
        validateEquipmentFields(name, existing.getCategory(), targetLaboratoryId, condition, totalQuantity, false);

        existing.setTotalQuantity(totalQuantity);
        existing.setName(name.trim());
        existing.setLaboratoryId(targetLaboratoryId);
        existing.setCondition(condition);
        existing.setManufacturer(manufacturer != null ? manufacturer.trim() : "");
        existing.setDescription(description != null ? description.trim() : "");

        if (existing instanceof ApparatusKit kit) {
            kit.setApparatusSetup(specOne != null ? specOne.trim() : "");
            kit.setBundledComponents(specTwo != null ? specTwo.trim() : "");
        } else if (existing instanceof MeasuringInstrument inst) {
            inst.setMeasurementRange(specOne != null ? specOne.trim() : "");
            inst.setCalibrated(flag);
        } else if (existing instanceof LabTool tool) {
            tool.setPowerOrSpecRating(specOne != null ? specOne.trim() : "");
            tool.setSafetyGearRequired(flag);
        }
        existing.recomputeStatus();
        dataStore.equipment().save(existing);
        dataStore.notifyChanged("EQUIPMENT_UPDATED");
        return existing;
    }

    public void assignEquipmentToLab(String equipmentId, String newLabId) {
        Equipment existing = getEquipmentById(equipmentId);
        authService.requireLabFacultyForLab(existing.getLaboratoryId());
        authService.requireLabFacultyForLab(newLabId);
        if (!dataStore.laboratories().existsById(newLabId)) {
            throw new EntityNotFoundException("Laboratory", newLabId);
        }
        if (existing.getLaboratoryId().equals(newLabId)) {
            throw new ValidationException("Equipment is already assigned to this laboratory.");
        }
        boolean hasActiveLendings = !dataStore.requests().findWhere(r ->
                r.getEquipmentId().equals(equipmentId)
                        && (r.getStatus() == RequestStatus.PENDING
                        || r.getStatus() == RequestStatus.APPROVED
                        || r.getStatus() == RequestStatus.CHECKED_OUT
                        || r.getStatus() == RequestStatus.RETURNED)).isEmpty();
        if (hasActiveLendings) {
            throw new ValidationException("Cannot reassign equipment with active or unverified lending requests.");
        }
        existing.setLaboratoryId(newLabId);
        dataStore.equipment().save(existing);
        dataStore.notifyChanged("EQUIPMENT_REASSIGNED");
    }

    public void removeEquipment(String equipmentId) {
        Equipment existing = getEquipmentById(equipmentId);
        authService.requireLabFacultyForLab(existing.getLaboratoryId());
        boolean hasActiveLendings = !dataStore.requests().findWhere(r ->
                r.getEquipmentId().equals(equipmentId)
                        && (r.getStatus() == RequestStatus.APPROVED
                        || r.getStatus() == RequestStatus.CHECKED_OUT
                        || r.getStatus() == RequestStatus.RETURNED)).isEmpty();
        if (hasActiveLendings) {
            throw new ValidationException("Cannot remove equipment with active or unverified lending requests.");
        }
        dataStore.equipment().deleteById(equipmentId);
        dataStore.notifyChanged("EQUIPMENT_REMOVED");
    }

    public Equipment toggleMaintenanceStatus(String equipmentId) {
        Equipment existing = getEquipmentById(equipmentId);
        authService.requireLabFacultyForLab(existing.getLaboratoryId());
        boolean enterMaintenance = existing.getStatus() != EquipmentStatus.UNDER_MAINTENANCE;
        existing.setMaintenanceMode(enterMaintenance);
        dataStore.equipment().save(existing);
        dataStore.notifyChanged("EQUIPMENT_STATUS_TOGGLED");
        return existing;
    }

    public Equipment updateCondition(String equipmentId, EquipmentCondition newCondition) {
        if (newCondition == null) {
            throw new ValidationException("Equipment condition is required.");
        }
        Equipment existing = getEquipmentById(equipmentId);
        authService.requireLabFacultyForLab(existing.getLaboratoryId());
        if (newCondition == EquipmentCondition.EXCELLENT && existing.getDamagedQuantity() > 0) {
            throw new ValidationException(
                    "Cannot set condition to Excellent while " + existing.getDamagedQuantity() + " damaged unit(s) remain.");
        }
        existing.setCondition(newCondition);
        dataStore.equipment().save(existing);
        dataStore.notifyChanged("EQUIPMENT_CONDITION_UPDATED");
        return existing;
    }

    public List<Equipment> searchAndFilter(String keyword, EquipmentCategory category, String laboratoryId,
                                           EquipmentStatus status, EquipmentCondition condition) {
        String q = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        return dataStore.equipment().findAll().stream()
                .filter(eq -> q.isEmpty()
                        || eq.getId().toLowerCase(Locale.ROOT).contains(q)
                        || eq.getName().toLowerCase(Locale.ROOT).contains(q)
                        || eq.getManufacturer().toLowerCase(Locale.ROOT).contains(q)
                        || eq.getSpecificDetails().toLowerCase(Locale.ROOT).contains(q))
                .filter(eq -> category == null || eq.getCategory() == category)
                .filter(eq -> laboratoryId == null || laboratoryId.isBlank() || eq.getLaboratoryId().equals(laboratoryId))
                .filter(eq -> status == null || eq.getStatus() == status)
                .filter(eq -> condition == null || eq.getCondition() == condition)
                .toList();
    }

    public record LabComponentItem(Equipment equipment, List<String> subComponents) {
    }

    public List<Equipment> getComponentsInLab(String laboratoryId) {
        return searchAndFilter(null, null, laboratoryId, null, null);
    }

    public List<LabComponentItem> getLabComponentDirectory(String laboratoryId, String keyword) {
        String q = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        List<Equipment> inLab = (laboratoryId == null || laboratoryId.isBlank())
                ? getAllEquipment()
                : getComponentsInLab(laboratoryId);
        List<LabComponentItem> items = new ArrayList<>();
        for (Equipment eq : inLab) {
            List<String> parts = extractSubComponents(eq);
            if (!q.isEmpty()) {
                boolean matchesBase = eq.getId().toLowerCase(Locale.ROOT).contains(q)
                        || eq.getName().toLowerCase(Locale.ROOT).contains(q)
                        || eq.getManufacturer().toLowerCase(Locale.ROOT).contains(q)
                        || eq.getDescription().toLowerCase(Locale.ROOT).contains(q)
                        || eq.getSpecificDetails().toLowerCase(Locale.ROOT).contains(q);
                boolean matchesPart = parts.stream().anyMatch(p -> p.toLowerCase(Locale.ROOT).contains(q));
                if (!matchesBase && !matchesPart) {
                    continue;
                }
            }
            items.add(new LabComponentItem(eq, parts));
        }
        return items;
    }

    public List<String> extractSubComponents(Equipment eq) {
        Set<String> parts = new LinkedHashSet<>();
        if (eq instanceof ApparatusKit kit) {
            if (!kit.getApparatusSetup().isBlank()) {
                parts.add("Setup: " + kit.getApparatusSetup().trim());
            }
            if (!kit.getBundledComponents().isBlank()) {
                for (String token : kit.getBundledComponents().split("\\s*(?:,|\\s&\\s)\\s*")) {
                    String t = token.trim();
                    if (!t.isEmpty()) {
                        parts.add(t);
                    }
                }
            }
        } else if (eq instanceof MeasuringInstrument inst) {
            if (!inst.getMeasurementRange().isBlank()) {
                parts.add("Range: " + inst.getMeasurementRange().trim());
            }
            parts.add(inst.isCalibrated() ? "Calibrated" : "Calibration Pending");
        } else if (eq instanceof LabTool tool) {
            if (!tool.getPowerOrSpecRating().isBlank()) {
                parts.add("Spec: " + tool.getPowerOrSpecRating().trim());
            }
            if (tool.isSafetyGearRequired()) {
                parts.add("Safety Gear Required");
            }
        }
        return List.copyOf(parts);
    }

    public List<Equipment> getAllEquipment() {
        return dataStore.equipment().findAll();
    }

    public Equipment getEquipmentById(String equipmentId) {
        return dataStore.equipment().findById(equipmentId)
                .orElseThrow(() -> new EntityNotFoundException("Equipment", equipmentId));
    }

    private void validateEquipmentFields(String name, EquipmentCategory category, String laboratoryId,
                                         EquipmentCondition condition, int totalQty, boolean isCreate) {
        if (name == null || name.isBlank()) {
            throw new ValidationException("Equipment name is required.");
        }
        if (category == null) {
            throw new ValidationException("Equipment category is required.");
        }
        if (condition == null) {
            throw new ValidationException("Equipment condition is required.");
        }
        if (!dataStore.laboratories().existsById(laboratoryId)) {
            throw new EntityNotFoundException("Laboratory", laboratoryId);
        }
        if (isCreate && totalQty <= 0) {
            throw new ValidationException("Initial quantity must be at least 1.");
        }
        if (totalQty < 0) {
            throw new ValidationException("Quantity cannot be negative.");
        }
    }
}
