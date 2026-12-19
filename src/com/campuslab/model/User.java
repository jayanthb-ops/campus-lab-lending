package com.campuslab.model;

import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Objects;

/**
 * Abstract base class representing an authenticated system user.
 * Subclasses specialize role-specific state and authorization behavior.
 */
public abstract class User implements Identifiable, Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private String username;
    private String passwordHash;
    private String fullName;
    private String email;
    private String department;
    private String phone;
    private final Role role;

    protected User(String id, String username, String rawPassword, String fullName,
                   String email, String department, String phone, Role role) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.username = Objects.requireNonNull(username, "username must not be null").trim().toLowerCase();
        this.passwordHash = hashPassword(Objects.requireNonNull(rawPassword, "password must not be null"));
        this.fullName = fullName;
        this.email = email;
        this.department = department;
        this.phone = phone;
        this.role = Objects.requireNonNull(role, "role must not be null");
    }

    public static String hashPassword(String rawPassword) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(rawPassword.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm unavailable", e);
        }
    }

    public boolean verifyPassword(String rawPassword) {
        if (rawPassword == null) {
            return false;
        }
        return Objects.equals(passwordHash, hashPassword(rawPassword));
    }

    public void changePassword(String newRawPassword) {
        if (newRawPassword == null || newRawPassword.trim().length() < 4) {
            throw new IllegalArgumentException("Password must be at least 4 characters.");
        }
        this.passwordHash = hashPassword(newRawPassword);
    }

    public abstract String getDashboardTitle();

    public abstract boolean canManageLab(String laboratoryId);

    public abstract String getRoleSummary();

    @Override
    public String getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = Objects.requireNonNull(username).trim().toLowerCase();
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public Role getRole() {
        return role;
    }

    @Override
    public String toString() {
        return fullName + " (" + role.getDisplayName() + ")";
    }
}
