package com.campuslab.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Individual laboratory session report submitted by a Teacher and approved/locked by Lab Faculty.
 */
public class SessionReport implements Identifiable, Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private final String sessionId;
    private final String teacherId;
    private final String laboratoryId;
    private final LocalDateTime generatedAt;

    private String autoSessionSummary;
    private String autoEquipmentSummary;
    private String observations;
    private String remarks;
    private final List<DamageEntry> damageEntries = new ArrayList<>();

    private ReportStatus status;
    private LocalDateTime submittedAt;
    private String reviewedByFacultyId;
    private LocalDateTime reviewedAt;
    private String facultyFeedback;
    private boolean locked;

    public SessionReport(String id, String sessionId, String teacherId, String laboratoryId,
                         String autoSessionSummary, String autoEquipmentSummary) {
        this.id = Objects.requireNonNull(id);
        this.sessionId = Objects.requireNonNull(sessionId);
        this.teacherId = Objects.requireNonNull(teacherId);
        this.laboratoryId = Objects.requireNonNull(laboratoryId);
        this.generatedAt = LocalDateTime.now();
        this.autoSessionSummary = autoSessionSummary != null ? autoSessionSummary : "";
        this.autoEquipmentSummary = autoEquipmentSummary != null ? autoEquipmentSummary : "";
        this.observations = "";
        this.remarks = "";
        this.facultyFeedback = "";
        this.status = ReportStatus.DRAFT;
        this.locked = false;
    }

    @Override
    public String getId() {
        return id;
    }

    public String getSessionId() {
        return sessionId;
    }

    public String getTeacherId() {
        return teacherId;
    }

    public String getLaboratoryId() {
        return laboratoryId;
    }

    public LocalDateTime getGeneratedAt() {
        return generatedAt;
    }

    public String getAutoSessionSummary() {
        return autoSessionSummary;
    }

    public void setAutoSessionSummary(String autoSessionSummary) {
        this.autoSessionSummary = autoSessionSummary;
    }

    public String getAutoEquipmentSummary() {
        return autoEquipmentSummary;
    }

    public void setAutoEquipmentSummary(String autoEquipmentSummary) {
        this.autoEquipmentSummary = autoEquipmentSummary;
    }

    public String getObservations() {
        return observations;
    }

    public void setObservations(String observations) {
        this.observations = observations != null ? observations : "";
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks != null ? remarks : "";
    }

    public List<DamageEntry> getDamageEntries() {
        return Collections.unmodifiableList(damageEntries);
    }

    public void addDamageEntry(DamageEntry entry) {
        if (entry != null) {
            damageEntries.add(entry);
        }
    }

    public void clearDamageEntries() {
        damageEntries.clear();
    }

    public ReportStatus getStatus() {
        return status;
    }

    public void setStatus(ReportStatus status) {
        this.status = status;
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public void setSubmittedAt(LocalDateTime submittedAt) {
        this.submittedAt = submittedAt;
    }

    public String getReviewedByFacultyId() {
        return reviewedByFacultyId;
    }

    public void setReviewedByFacultyId(String reviewedByFacultyId) {
        this.reviewedByFacultyId = reviewedByFacultyId;
    }

    public LocalDateTime getReviewedAt() {
        return reviewedAt;
    }

    public void setReviewedAt(LocalDateTime reviewedAt) {
        this.reviewedAt = reviewedAt;
    }

    public String getFacultyFeedback() {
        return facultyFeedback;
    }

    public void setFacultyFeedback(String facultyFeedback) {
        this.facultyFeedback = facultyFeedback != null ? facultyFeedback : "";
    }

    public boolean isLocked() {
        return locked;
    }

    public void setLocked(boolean locked) {
        this.locked = locked;
    }
}
