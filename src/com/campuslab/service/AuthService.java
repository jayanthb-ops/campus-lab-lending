package com.campuslab.service;

import com.campuslab.exception.AuthenticationException;
import com.campuslab.exception.EntityNotFoundException;
import com.campuslab.exception.UnauthorizedAccessException;
import com.campuslab.exception.ValidationException;
import com.campuslab.model.*;
import com.campuslab.repository.DataStore;
import com.campuslab.util.IdGenerator;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Module 1 — User Management, Profile Management, and Role/Lab Access Control.
 */
public class AuthService {
    private final DataStore dataStore;
    private User currentUser;

    public AuthService(DataStore dataStore) {
        this.dataStore = dataStore;
    }

    public User login(String username, String rawPassword, Role expectedRole) {
        if (username == null || username.isBlank() || rawPassword == null || rawPassword.isBlank()) {
            throw new AuthenticationException("Username and password are required.");
        }
        String normalized = username.trim().toLowerCase();
        User found = dataStore.users().findWhere(u -> u.getUsername().equalsIgnoreCase(normalized))
                .stream()
                .findFirst()
                .orElseThrow(() -> new AuthenticationException("No account found for username: " + username));

        if (!found.verifyPassword(rawPassword)) {
            throw new AuthenticationException("Invalid password for user: " + username);
        }
        if (expectedRole != null && found.getRole() != expectedRole) {
            throw new AuthenticationException(
                    "Account '" + username + "' is registered as " + found.getRole()
                            + ", not " + expectedRole + ".");
        }
        this.currentUser = found;
        return found;
    }

    public User login(String username, String rawPassword) {
        return login(username, rawPassword, null);
    }

    public void logout() {
        this.currentUser = null;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public User requireLoggedIn() {
        if (currentUser == null) {
            throw new UnauthorizedAccessException("Please log in to perform this action.");
        }
        return currentUser;
    }

    public Teacher requireTeacher() {
        User user = requireLoggedIn();
        if (!(user instanceof Teacher teacher)) {
            throw new UnauthorizedAccessException("This action is restricted to Teachers.");
        }
        return teacher;
    }

    public LabFaculty requireLabFacultyForLab(String laboratoryId) {
        User user = requireLoggedIn();
        if (!(user instanceof LabFaculty faculty)) {
            throw new UnauthorizedAccessException("This action is restricted to Lab Faculty.");
        }
        if (laboratoryId == null || !faculty.canManageLab(laboratoryId)) {
            String labName = dataStore.laboratories().findById(laboratoryId)
                    .map(Laboratory::toString)
                    .orElse(laboratoryId);
            throw new UnauthorizedAccessException(
                    "Access denied: " + faculty.getFullName() + " is not assigned to laboratory " + labName + ".");
        }
        return faculty;
    }

    public LabFaculty requireLabFaculty() {
        User user = requireLoggedIn();
        if (!(user instanceof LabFaculty faculty)) {
            throw new UnauthorizedAccessException("This action is restricted to Lab Faculty.");
        }
        return faculty;
    }

    public User updateProfile(String userId, String fullName, String email, String department,
                              String phone, String extraField, String newPassword) {
        User actor = requireLoggedIn();
        if (!actor.getId().equals(userId)) {
            throw new UnauthorizedAccessException("You can only edit your own profile.");
        }
        User target = dataStore.users().findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User", userId));
        if (fullName == null || fullName.isBlank()) {
            throw new ValidationException("Full name cannot be blank.");
        }
        if (department == null || department.isBlank()) {
            throw new ValidationException("Department cannot be blank.");
        }
        validateContactFields(email, phone);
        target.setFullName(fullName.trim());
        target.setEmail(email != null ? email.trim() : "");
        target.setDepartment(department.trim());
        target.setPhone(phone != null ? phone.trim() : "");

        if (target instanceof Teacher teacher && extraField != null) {
            List<String> subjects = java.util.Arrays.stream(extraField.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .toList();
            teacher.setSubjects(subjects);
        } else if (target instanceof LabFaculty faculty && extraField != null && !extraField.isBlank()) {
            faculty.setDesignation(extraField.trim());
        }

        if (newPassword != null && !newPassword.isBlank()) {
            try {
                target.changePassword(newPassword);
            } catch (IllegalArgumentException e) {
                throw new ValidationException(e.getMessage());
            }
        }
        dataStore.users().save(target);
        dataStore.notifyChanged("USER_PROFILE_UPDATED");
        return target;
    }

    /**
     * Registers a new Teacher so they can be added into live laboratory sessions.
     */
    public Teacher registerTeacher(String username, String rawPassword, String fullName,
                                   String email, String department, String phone,
                                   String employeeCode, List<String> subjects) {
        requireLoggedIn();
        validateNewUsernameAndName(username, rawPassword, fullName);
        validateContactFields(email, phone);
        String id = IdGenerator.nextId("USR-T", dataStore.users());
        Teacher teacher = new Teacher(
                id, username.trim().toLowerCase(), rawPassword, fullName.trim(),
                email != null ? email.trim() : "",
                department != null ? department.trim() : "",
                phone != null ? phone.trim() : "",
                employeeCode != null ? employeeCode.trim() : id,
                subjects);
        dataStore.users().save(teacher);
        dataStore.notifyChanged("USER_REGISTERED");
        return teacher;
    }

    /**
     * Registers a new Lab Assistant / Lab Faculty and assigns them to the specified laboratories.
     */
    public LabFaculty registerLabAssistant(String username, String rawPassword, String fullName,
                                           String email, String department, String phone,
                                           String designation, Set<String> assignedLabIds) {
        requireLoggedIn();
        validateNewUsernameAndName(username, rawPassword, fullName);
        validateContactFields(email, phone);
        Set<String> validLabs = new LinkedHashSet<>();
        if (assignedLabIds != null) {
            for (String labId : assignedLabIds) {
                if (!dataStore.laboratories().existsById(labId)) {
                    throw new EntityNotFoundException("Laboratory", labId);
                }
                validLabs.add(labId);
            }
        }
        if (validLabs.isEmpty()) {
            throw new ValidationException("Assign at least one laboratory to the Lab Assistant.");
        }
        String id = IdGenerator.nextId("USR-F", dataStore.users());
        LabFaculty faculty = new LabFaculty(
                id, username.trim().toLowerCase(), rawPassword, fullName.trim(),
                email != null ? email.trim() : "",
                department != null ? department.trim() : "",
                phone != null ? phone.trim() : "",
                designation != null && !designation.isBlank() ? designation.trim() : "Lab Assistant",
                validLabs);
        dataStore.users().save(faculty);
        dataStore.notifyChanged("USER_REGISTERED");
        return faculty;
    }

    public LabFaculty assignLabsToFaculty(String facultyId, Set<String> laboratoryIds) {
        requireLabFaculty();
        User user = dataStore.users().findById(facultyId)
                .orElseThrow(() -> new EntityNotFoundException("LabFaculty", facultyId));
        if (!(user instanceof LabFaculty faculty)) {
            throw new ValidationException("Selected user is not a Lab Faculty member.");
        }
        Set<String> validLabs = new LinkedHashSet<>();
        if (laboratoryIds != null) {
            for (String labId : laboratoryIds) {
                if (!dataStore.laboratories().existsById(labId)) {
                    throw new EntityNotFoundException("Laboratory", labId);
                }
                validLabs.add(labId);
            }
        }
        faculty.setAssignedLabs(validLabs);
        dataStore.users().save(faculty);
        dataStore.notifyChanged("FACULTY_LABS_UPDATED");
        return faculty;
    }

    private void validateNewUsernameAndName(String username, String rawPassword, String fullName) {
        if (username == null || username.isBlank()) {
            throw new ValidationException("Username is required.");
        }
        String normalized = username.trim().toLowerCase();
        if (!normalized.matches("[a-z0-9._-]{3,24}")) {
            throw new ValidationException("Username must be 3-24 characters (letters, digits, '.', '_', '-' only).");
        }
        if (rawPassword == null || rawPassword.length() < 4) {
            throw new ValidationException("Password must be at least 4 characters.");
        }
        if (fullName == null || fullName.isBlank()) {
            throw new ValidationException("Full name is required.");
        }
        boolean exists = !dataStore.users().findWhere(u -> u.getUsername().equalsIgnoreCase(normalized)).isEmpty();
        if (exists) {
            throw new ValidationException("Username '" + normalized + "' is already taken.");
        }
    }

    private static void validateContactFields(String email, String phone) {
        if (email != null && !email.isBlank()) {
            String em = email.trim();
            if (!em.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
                throw new ValidationException("Please enter a valid email address.");
            }
        }
        if (phone != null && !phone.isBlank()) {
            String ph = phone.trim();
            String digitsOnly = ph.replaceAll("[^0-9]", "");
            if (!ph.matches("[0-9+\\-\\s()]+") || digitsOnly.length() < 7 || digitsOnly.length() > 15) {
                throw new ValidationException("Phone number must contain 7 to 15 digits.");
            }
        }
    }

    public List<User> getAllUsers() {
        return dataStore.users().findAll();
    }

    public List<Teacher> getAllTeachers() {
        return dataStore.users().findAll().stream()
                .filter(Teacher.class::isInstance)
                .map(Teacher.class::cast)
                .toList();
    }

    public List<LabFaculty> getAllLabFaculty() {
        return dataStore.users().findAll().stream()
                .filter(LabFaculty.class::isInstance)
                .map(LabFaculty.class::cast)
                .toList();
    }

    public List<LabFaculty> getLabFacultyForLab(String laboratoryId) {
        return getAllLabFaculty().stream()
                .filter(f -> f.canManageLab(laboratoryId))
                .toList();
    }

    public List<Laboratory> getAllLaboratories() {
        return dataStore.laboratories().findAll();
    }

    public List<Laboratory> getAccessibleLaboratoriesForCurrentUser() {
        User user = requireLoggedIn();
        if (user instanceof LabFaculty faculty) {
            return dataStore.laboratories().findWhere(lab -> faculty.canManageLab(lab.getId()));
        }
        if (user instanceof Teacher teacher && teacher.getDepartment() != null && !teacher.getDepartment().isBlank()) {
            String dept = teacher.getDepartment().trim();
            return dataStore.laboratories().findWhere(lab -> dept.equalsIgnoreCase(lab.getDepartment()));
        }
        return dataStore.laboratories().findAll();
    }

    public Laboratory getLaboratoryById(String labId) {
        return dataStore.laboratories().findById(labId)
                .orElseThrow(() -> new EntityNotFoundException("Laboratory", labId));
    }

    public User getUserById(String userId) {
        return dataStore.users().findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User", userId));
    }
}
