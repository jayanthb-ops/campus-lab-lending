package com.campuslab.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Represents a laboratory teaching session conducted by a Teacher in a specific Laboratory,
 * including live session state, co-teachers, and assigned lab assistants in the session room.
 */
public class LabSession implements Identifiable, Serializable {
    private static final long serialVersionUID = 2L;

    private final String id;
    private final String teacherId;
    private String laboratoryId;
    private String subjectCode;
    private String subjectName;
    private String experimentTitle;
    private String experimentDetails;
    private LocalDate sessionDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private SessionStatus status;
    private String activitiesPerformed;
    private LocalDateTime liveStartedAt;
    private final List<String> linkedRequestIds = new ArrayList<>();
    private final List<String> participantTeacherIds = new ArrayList<>();
    private final List<String> assignedAssistantIds = new ArrayList<>();

    public LabSession(String id, String teacherId, String laboratoryId, String subjectCode,
                      String subjectName, String experimentTitle, String experimentDetails,
                      LocalDate sessionDate, LocalTime startTime, LocalTime endTime) {
        this.id = Objects.requireNonNull(id);
        this.teacherId = Objects.requireNonNull(teacherId);
        this.laboratoryId = Objects.requireNonNull(laboratoryId);
        this.subjectCode = subjectCode != null ? subjectCode : "";
        this.subjectName = subjectName != null ? subjectName : "";
        this.experimentTitle = experimentTitle != null ? experimentTitle : "";
        this.experimentDetails = experimentDetails != null ? experimentDetails : "";
        this.sessionDate = Objects.requireNonNull(sessionDate);
        this.startTime = startTime != null ? startTime : LocalTime.of(9, 0);
        this.endTime = endTime != null ? endTime : LocalTime.of(11, 0);
        this.status = SessionStatus.PLANNED;
        this.activitiesPerformed = "";
        this.participantTeacherIds.add(teacherId);
    }

    public void linkRequest(String requestId) {
        if (requestId != null && !linkedRequestIds.contains(requestId)) {
            linkedRequestIds.add(requestId);
        }
    }

    public void addParticipantTeacher(String id) {
        if (id != null && !participantTeacherIds.contains(id)) {
            participantTeacherIds.add(id);
        }
    }

    public void removeParticipantTeacher(String id) {
        if (id != null && !id.equals(teacherId)) {
            participantTeacherIds.remove(id);
        }
    }

    public void addAssignedAssistant(String facultyId) {
        if (facultyId != null && !assignedAssistantIds.contains(facultyId)) {
            assignedAssistantIds.add(facultyId);
        }
    }

    public void removeAssignedAssistant(String facultyId) {
        assignedAssistantIds.remove(facultyId);
    }

    public void startLiveSession() {
        this.status = SessionStatus.ACTIVE;
        if (this.liveStartedAt == null) {
            this.liveStartedAt = LocalDateTime.now();
        }
    }

    @Override
    public String getId() {
        return id;
    }

    public String getTeacherId() {
        return teacherId;
    }

    public String getLaboratoryId() {
        return laboratoryId;
    }

    public void setLaboratoryId(String laboratoryId) {
        this.laboratoryId = laboratoryId;
    }

    public String getSubjectCode() {
        return subjectCode;
    }

    public void setSubjectCode(String subjectCode) {
        this.subjectCode = subjectCode;
    }

    public String getSubjectName() {
        return subjectName;
    }

    public void setSubjectName(String subjectName) {
        this.subjectName = subjectName;
    }

    public String getExperimentTitle() {
        return experimentTitle;
    }

    public void setExperimentTitle(String experimentTitle) {
        this.experimentTitle = experimentTitle;
    }

    public String getExperimentDetails() {
        return experimentDetails;
    }

    public void setExperimentDetails(String experimentDetails) {
        this.experimentDetails = experimentDetails;
    }

    public LocalDate getSessionDate() {
        return sessionDate;
    }

    public void setSessionDate(LocalDate sessionDate) {
        this.sessionDate = sessionDate;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalTime endTime) {
        this.endTime = endTime;
    }

    public SessionStatus getStatus() {
        return status;
    }

    public void setStatus(SessionStatus status) {
        this.status = status;
        if (status == SessionStatus.ACTIVE && this.liveStartedAt == null) {
            this.liveStartedAt = LocalDateTime.now();
        }
    }

    public LocalDateTime getLiveStartedAt() {
        return liveStartedAt;
    }

    public void setLiveStartedAt(LocalDateTime liveStartedAt) {
        this.liveStartedAt = liveStartedAt;
    }

    public String getActivitiesPerformed() {
        return activitiesPerformed;
    }

    public void setActivitiesPerformed(String activitiesPerformed) {
        this.activitiesPerformed = activitiesPerformed != null ? activitiesPerformed : "";
    }

    public List<String> getLinkedRequestIds() {
        return Collections.unmodifiableList(linkedRequestIds);
    }

    public List<String> getParticipantTeacherIds() {
        return Collections.unmodifiableList(participantTeacherIds);
    }

    public List<String> getAssignedAssistantIds() {
        return Collections.unmodifiableList(assignedAssistantIds);
    }

    @Override
    public String toString() {
        return id + " — " + subjectCode + ": " + experimentTitle + " (" + sessionDate + ")";
    }
}
