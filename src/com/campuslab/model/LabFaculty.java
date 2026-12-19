package com.campuslab.model;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Represents Lab Faculty assigned to one or more specific laboratories.
 * Access to inventory, lending approvals, and report locking is restricted to assigned labs.
 */
public class LabFaculty extends User {
    private static final long serialVersionUID = 1L;

    private String designation;
    private final Set<String> assignedLabIds = new LinkedHashSet<>();

    public LabFaculty(String id, String username, String rawPassword, String fullName,
                      String email, String department, String phone, String designation, Set<String> assignedLabIds) {
        super(id, username, rawPassword, fullName, email, department, phone, Role.LAB_FACULTY);
        this.designation = designation;
        if (assignedLabIds != null) {
            this.assignedLabIds.addAll(assignedLabIds);
        }
    }

    @Override
    public String getDashboardTitle() {
        return "Lab Faculty Control Center — Inventory, Lending & Report Verification";
    }

    @Override
    public boolean canManageLab(String laboratoryId) {
        return laboratoryId != null && assignedLabIds.contains(laboratoryId);
    }

    @Override
    public String getRoleSummary() {
        return (designation != null ? designation : "Lab Faculty")
                + " | Assigned Labs: " + assignedLabIds.size();
    }

    public String getDesignation() {
        return designation;
    }

    public void setDesignation(String designation) {
        this.designation = designation;
    }

    public Set<String> getAssignedLabIds() {
        return Collections.unmodifiableSet(assignedLabIds);
    }

    public void assignLab(String labId) {
        if (labId != null && !labId.isBlank()) {
            assignedLabIds.add(labId);
        }
    }

    public void removeLab(String labId) {
        assignedLabIds.remove(labId);
    }

    public void setAssignedLabs(Set<String> labIds) {
        assignedLabIds.clear();
        if (labIds != null) {
            assignedLabIds.addAll(labIds);
        }
    }
}
