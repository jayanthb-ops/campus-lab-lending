package com.campuslab.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents a Teacher who conducts lab sessions, requests equipment, and files session reports.
 */
public class Teacher extends User {
    private static final long serialVersionUID = 1L;

    private String employeeCode;
    private final List<String> subjects = new ArrayList<>();

    public Teacher(String id, String username, String rawPassword, String fullName,
                   String email, String department, String phone, String employeeCode, List<String> subjects) {
        super(id, username, rawPassword, fullName, email, department, phone, Role.TEACHER);
        this.employeeCode = employeeCode;
        if (subjects != null) {
            this.subjects.addAll(subjects);
        }
    }

    @Override
    public String getDashboardTitle() {
        return "Teacher Workspace — Sessions, Equipment Requests & Reporting";
    }

    @Override
    public boolean canManageLab(String laboratoryId) {
        return false;
    }

    @Override
    public String getRoleSummary() {
        return "Code: " + (employeeCode != null ? employeeCode : "-")
                + " | Subjects: " + (subjects.isEmpty() ? "General" : String.join(", ", subjects));
    }

    public String getEmployeeCode() {
        return employeeCode;
    }

    public void setEmployeeCode(String employeeCode) {
        this.employeeCode = employeeCode;
    }

    public List<String> getSubjects() {
        return Collections.unmodifiableList(subjects);
    }

    public void setSubjects(List<String> newSubjects) {
        subjects.clear();
        if (newSubjects != null) {
            for (String s : newSubjects) {
                if (s != null && !s.isBlank()) {
                    subjects.add(s.trim());
                }
            }
        }
    }
}
