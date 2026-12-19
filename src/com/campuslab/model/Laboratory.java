package com.campuslab.model;

import java.io.Serializable;
import java.util.Objects;

/**
 * Represents a college laboratory room where equipment is housed and sessions are held.
 */
public class Laboratory implements Identifiable, Serializable {
    private static final long serialVersionUID = 2L;

    private final String id;
    private String code;
    private String name;
    private String department;
    private String building;
    private int capacity;

    public Laboratory(String id, String code, String name, String building, int capacity) {
        this(id, code, name, inferDepartment(code, name), building, capacity);
    }

    public Laboratory(String id, String code, String name, String department, String building, int capacity) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.code = code;
        this.name = name;
        this.department = department != null && !department.isBlank()
                ? department.trim()
                : inferDepartment(code, name);
        this.building = building;
        this.capacity = capacity;
    }

    private static String inferDepartment(String code, String name) {
        String c = code == null ? "" : code.toUpperCase();
        String n = name == null ? "" : name.toLowerCase();
        return (c.startsWith("CHM") || n.contains("chem")) ? "Chemistry" : "Physics";
    }

    public String getDepartment() {
        return department != null ? department : inferDepartment(code, name);
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    @Override
    public String getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getBuilding() {
        return building;
    }

    public void setBuilding(String building) {
        this.building = building;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    @Override
    public String toString() {
        return code + " — " + name;
    }
}
