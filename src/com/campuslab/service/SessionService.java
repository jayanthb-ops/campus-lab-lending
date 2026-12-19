package com.campuslab.service;

import com.campuslab.exception.EntityNotFoundException;
import com.campuslab.exception.UnauthorizedAccessException;
import com.campuslab.exception.ValidationException;
import com.campuslab.model.*;
import com.campuslab.repository.DataStore;
import com.campuslab.util.IdGenerator;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * Module 4 — Laboratory Session Management Service (including Live Session Room & participant management).
 */
public class SessionService {
    private final DataStore dataStore;
    private final AuthService authService;

    public SessionService(DataStore dataStore, AuthService authService) {
        this.dataStore = dataStore;
        this.authService = authService;
    }

    public LabSession createSession(String laboratoryId, String subjectCode, String subjectName,
                                    String experimentTitle, String experimentDetails,
                                    LocalDate sessionDate, LocalTime startTime, LocalTime endTime) {
        Teacher teacher = authService.requireTeacher();
        Laboratory lab = dataStore.laboratories().findById(laboratoryId)
                .orElseThrow(() -> new EntityNotFoundException("Laboratory", laboratoryId));
        if (teacher.getDepartment() != null && !teacher.getDepartment().isBlank()
                && !teacher.getDepartment().trim().equalsIgnoreCase(lab.getDepartment())) {
            throw new UnauthorizedAccessException(
                    "Access denied: " + teacher.getDepartment() + " teachers cannot create sessions in "
                            + lab.getDepartment() + " laboratories.");
        }
        if (subjectCode == null || subjectCode.isBlank() || subjectName == null || subjectName.isBlank()) {
            throw new ValidationException("Subject code and subject name are required.");
        }
        if (subjectCode.trim().length() > 24) {
            throw new ValidationException("Subject code cannot exceed 24 characters.");
        }
        if (experimentTitle == null || experimentTitle.isBlank()) {
            throw new ValidationException("Experiment / session title is required.");
        }
        if (sessionDate == null) {
            throw new ValidationException("Session date is required.");
        }
        if (sessionDate.isBefore(LocalDate.now())) {
            throw new ValidationException("Session date cannot be in the past.");
        }
        if (startTime == null || endTime == null) {
            throw new ValidationException("Start time and end time are required.");
        }
        if (!endTime.isAfter(startTime)) {
            throw new ValidationException("End time must be after start time.");
        }

        String id = IdGenerator.nextId("SES", dataStore.sessions());
        LabSession session = new LabSession(
                id, teacher.getId(), laboratoryId,
                subjectCode.trim(), subjectName.trim(),
                experimentTitle.trim(), experimentDetails != null ? experimentDetails.trim() : "",
                sessionDate, startTime, endTime);

        // Automatically attach lab assistants assigned to this lab if available
        for (LabFaculty lf : authService.getLabFacultyForLab(laboratoryId)) {
            session.addAssignedAssistant(lf.getId());
        }

        dataStore.sessions().save(session);
        dataStore.notifyChanged("SESSION_CREATED");
        return session;
    }

    public LabSession startLiveSession(String sessionId) {
        User actor = authService.requireLoggedIn();
        LabSession session = getSessionById(sessionId);
        if (actor instanceof Teacher teacher && !session.getParticipantTeacherIds().contains(teacher.getId())) {
            throw new UnauthorizedAccessException("Only participating teachers can start this live session.");
        }
        if (actor instanceof LabFaculty) {
            authService.requireLabFacultyForLab(session.getLaboratoryId());
        }
        if (session.getStatus() == SessionStatus.COMPLETED || session.getStatus() == SessionStatus.CANCELLED) {
            throw new ValidationException("Completed or cancelled sessions cannot be started live.");
        }
        session.startLiveSession();
        dataStore.sessions().save(session);
        dataStore.notifyChanged("SESSION_LIVE_STARTED");
        return session;
    }

    public LabSession addTeacherToSession(String sessionId, String teacherId) {
        User actor = authService.requireLoggedIn();
        LabSession session = getSessionById(sessionId);
        ensureSessionModerator(actor, session);

        User target = dataStore.users().findById(teacherId)
                .orElseThrow(() -> new EntityNotFoundException("Teacher", teacherId));
        if (!(target instanceof Teacher)) {
            throw new ValidationException("Selected user is not a Teacher.");
        }
        session.addParticipantTeacher(teacherId);
        dataStore.sessions().save(session);
        dataStore.notifyChanged("SESSION_PARTICIPANTS_UPDATED");
        return session;
    }

    public LabSession removeTeacherFromSession(String sessionId, String teacherId) {
        User actor = authService.requireLoggedIn();
        LabSession session = getSessionById(sessionId);
        ensureSessionModerator(actor, session);
        if (session.getTeacherId().equals(teacherId)) {
            throw new ValidationException("Cannot remove the primary session creator.");
        }
        session.removeParticipantTeacher(teacherId);
        dataStore.sessions().save(session);
        dataStore.notifyChanged("SESSION_PARTICIPANTS_UPDATED");
        return session;
    }

    public LabSession addAssistantToSession(String sessionId, String facultyId) {
        User actor = authService.requireLoggedIn();
        LabSession session = getSessionById(sessionId);
        ensureSessionModerator(actor, session);

        User target = dataStore.users().findById(facultyId)
                .orElseThrow(() -> new EntityNotFoundException("LabFaculty", facultyId));
        if (!(target instanceof LabFaculty faculty)) {
            throw new ValidationException("Selected user is not a Lab Assistant / Lab Faculty.");
        }
        // Automatically authorize this assistant for the session's laboratory if not yet assigned
        if (!faculty.canManageLab(session.getLaboratoryId())) {
            faculty.assignLab(session.getLaboratoryId());
            dataStore.users().save(faculty);
        }
        session.addAssignedAssistant(facultyId);
        dataStore.sessions().save(session);
        dataStore.notifyChanged("SESSION_PARTICIPANTS_UPDATED");
        return session;
    }

    public LabSession removeAssistantFromSession(String sessionId, String facultyId) {
        User actor = authService.requireLoggedIn();
        LabSession session = getSessionById(sessionId);
        ensureSessionModerator(actor, session);
        session.removeAssignedAssistant(facultyId);
        dataStore.sessions().save(session);
        dataStore.notifyChanged("SESSION_PARTICIPANTS_UPDATED");
        return session;
    }

    public LabSession updateSessionActivitiesAndStatus(String sessionId, SessionStatus newStatus, String activitiesPerformed) {
        User actor = authService.requireLoggedIn();
        LabSession session = getSessionById(sessionId);
        if (!(actor instanceof Teacher teacher) || !session.getParticipantTeacherIds().contains(teacher.getId())) {
            throw new UnauthorizedAccessException("Only participating teachers can update this session.");
        }
        if (activitiesPerformed != null) {
            session.setActivitiesPerformed(activitiesPerformed.trim());
        }
        if (newStatus != null && newStatus != session.getStatus()) {
            if (session.getStatus() == SessionStatus.COMPLETED || session.getStatus() == SessionStatus.CANCELLED) {
                throw new ValidationException("Cannot change status of a "
                        + session.getStatus().getDisplayName().toLowerCase() + " session.");
            }
            session.setStatus(newStatus);
        }
        dataStore.sessions().save(session);
        dataStore.notifyChanged("SESSION_UPDATED");
        return session;
    }

    public LabSession markSessionCompleted(String sessionId, String activitiesPerformed) {
        return updateSessionActivitiesAndStatus(sessionId, SessionStatus.COMPLETED, activitiesPerformed);
    }

    public void linkRequestToSession(String sessionId, String requestId) {
        LabSession session = getSessionById(sessionId);
        session.linkRequest(requestId);
        dataStore.sessions().save(session);
        dataStore.notifyChanged("SESSION_REQUEST_LINKED");
    }

    public List<LabSession> getSessionsForCurrentUser() {
        User user = authService.requireLoggedIn();
        if (user instanceof Teacher teacher) {
            return dataStore.sessions().findWhere(s ->
                    s.getTeacherId().equals(teacher.getId())
                            || s.getParticipantTeacherIds().contains(teacher.getId()));
        }
        if (user instanceof LabFaculty faculty) {
            return dataStore.sessions().findWhere(s ->
                    faculty.canManageLab(s.getLaboratoryId())
                            || s.getAssignedAssistantIds().contains(faculty.getId()));
        }
        return dataStore.sessions().findAll();
    }

    public List<LabSession> getActiveLiveSessionsForCurrentUser() {
        return getSessionsForCurrentUser().stream()
                .filter(s -> s.getStatus() == SessionStatus.ACTIVE)
                .toList();
    }

    public List<LabSession> getAllSessions() {
        return dataStore.sessions().findAll();
    }

    public LabSession getSessionById(String sessionId) {
        return dataStore.sessions().findById(sessionId)
                .orElseThrow(() -> new EntityNotFoundException("LabSession", sessionId));
    }

    private void ensureSessionModerator(User actor, LabSession session) {
        if (actor instanceof Teacher teacher && session.getParticipantTeacherIds().contains(teacher.getId())) {
            return;
        }
        if (actor instanceof LabFaculty faculty && faculty.canManageLab(session.getLaboratoryId())) {
            return;
        }
        throw new UnauthorizedAccessException("You do not have permission to manage participants in session " + session.getId() + ".");
    }
}
