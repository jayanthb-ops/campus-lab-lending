package com.campuslab.service;

import com.campuslab.exception.EntityNotFoundException;
import com.campuslab.exception.ReportLockedException;
import com.campuslab.exception.UnauthorizedAccessException;
import com.campuslab.exception.ValidationException;
import com.campuslab.model.*;
import com.campuslab.repository.DataStore;
import com.campuslab.util.IdGenerator;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

/**
 * Module 5 — Session Reporting Service.
 * Generates auto-populated reports, manages teacher observations/damage reports,
 * handles Lab Faculty approval/corrections, and locks approved reports against edits.
 */
public class ReportService {
    private static final DateTimeFormatter DT_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final DataStore dataStore;
    private final AuthService authService;

    public ReportService(DataStore dataStore, AuthService authService) {
        this.dataStore = dataStore;
        this.authService = authService;
    }

    public SessionReport generateOrGetReportForSession(String sessionId) {
        Teacher teacher = authService.requireTeacher();
        LabSession session = dataStore.sessions().findById(sessionId)
                .orElseThrow(() -> new EntityNotFoundException("LabSession", sessionId));
        if (!session.getParticipantTeacherIds().contains(teacher.getId())) {
            throw new UnauthorizedAccessException("You can only generate reports for your own sessions.");
        }

        Optional<SessionReport> existing = dataStore.reports().findWhere(r -> r.getSessionId().equals(sessionId))
                .stream().findFirst();
        if (existing.isPresent()) {
            SessionReport report = existing.get();
            if (!report.isLocked()) {
                report.setAutoSessionSummary(buildSessionSummary(session));
                report.setAutoEquipmentSummary(buildEquipmentSummary(session));
                dataStore.reports().save(report);
            }
            return report;
        }

        String reportId = IdGenerator.nextId("REP", dataStore.reports());
        SessionReport report = new SessionReport(
                reportId,
                session.getId(),
                teacher.getId(),
                session.getLaboratoryId(),
                buildSessionSummary(session),
                buildEquipmentSummary(session));
        dataStore.reports().save(report);
        dataStore.notifyChanged("REPORT_GENERATED");
        return report;
    }

    public SessionReport updateReportContent(String reportId, String observations, String remarks,
                                             List<DamageEntry> damageEntries) {
        Teacher teacher = authService.requireTeacher();
        SessionReport report = getReportById(reportId);
        if (!report.getTeacherId().equals(teacher.getId())) {
            throw new UnauthorizedAccessException("Only the owning teacher can edit this report.");
        }
        if (report.isLocked() || report.getStatus() == ReportStatus.APPROVED_LOCKED) {
            throw new ReportLockedException(reportId);
        }

        // Refresh auto summaries from current session & equipment state
        dataStore.sessions().findById(report.getSessionId()).ifPresent(session -> {
            report.setAutoSessionSummary(buildSessionSummary(session));
            report.setAutoEquipmentSummary(buildEquipmentSummary(session));
        });

        report.setObservations(observations);
        report.setRemarks(remarks);
        if (damageEntries != null) {
            report.clearDamageEntries();
            for (DamageEntry entry : damageEntries) {
                report.addDamageEntry(entry);
            }
        }
        dataStore.reports().save(report);
        dataStore.notifyChanged("REPORT_UPDATED");
        return report;
    }

    public SessionReport addDamageEntry(String reportId, String equipmentId, int quantityAffected,
                                        String issueType, String description) {
        Teacher teacher = authService.requireTeacher();
        SessionReport report = getReportById(reportId);
        if (!report.getTeacherId().equals(teacher.getId())) {
            throw new UnauthorizedAccessException("Only the owning teacher can modify this report.");
        }
        if (report.isLocked() || report.getStatus() == ReportStatus.APPROVED_LOCKED) {
            throw new ReportLockedException(reportId);
        }
        if (quantityAffected <= 0) {
            throw new ValidationException("Affected quantity must be at least 1.");
        }
        if (description == null || description.isBlank()) {
            throw new ValidationException("Please describe the damaged or missing equipment.");
        }
        Equipment equipment = dataStore.equipment().findById(equipmentId)
                .orElseThrow(() -> new EntityNotFoundException("Equipment", equipmentId));
        if (quantityAffected > equipment.getTotalQuantity()) {
            throw new ValidationException("Affected quantity (" + quantityAffected
                    + ") cannot exceed total inventory (" + equipment.getTotalQuantity() + ").");
        }
        String normalizedType = ("MISSING".equalsIgnoreCase(issueType)) ? "MISSING" : "DAMAGED";
        report.addDamageEntry(new DamageEntry(
                equipment.getId(), equipment.getName(), quantityAffected, normalizedType, description.trim()));
        dataStore.reports().save(report);
        dataStore.notifyChanged("REPORT_DAMAGE_ADDED");
        return report;
    }

    public SessionReport submitReport(String reportId) {
        Teacher teacher = authService.requireTeacher();
        SessionReport report = getReportById(reportId);
        if (!report.getTeacherId().equals(teacher.getId())) {
            throw new UnauthorizedAccessException("Only the owning teacher can submit this report.");
        }
        if (report.isLocked() || report.getStatus() == ReportStatus.APPROVED_LOCKED) {
            throw new ReportLockedException(reportId);
        }
        if (report.getObservations().isBlank()) {
            throw new ValidationException("Please enter observations before submitting the report.");
        }
        report.setStatus(ReportStatus.SUBMITTED);
        report.setSubmittedAt(LocalDateTime.now());
        dataStore.reports().save(report);
        dataStore.notifyChanged("REPORT_SUBMITTED");
        return report;
    }

    public SessionReport approveAndLockReport(String reportId, String feedback) {
        User actor = authService.requireLoggedIn();
        SessionReport report = getReportById(reportId);
        if (actor instanceof Teacher teacher) {
            if (!report.getTeacherId().equals(teacher.getId())) {
                throw new UnauthorizedAccessException("You can only lock your own session reports.");
            }
        } else {
            authService.requireLabFacultyForLab(report.getLaboratoryId());
        }
        if (report.isLocked()) {
            throw new ReportLockedException(reportId);
        }
        report.setStatus(ReportStatus.APPROVED_LOCKED);
        report.setLocked(true);
        report.setReviewedByFacultyId(actor.getId());
        report.setReviewedAt(LocalDateTime.now());
        report.setFacultyFeedback(feedback != null && !feedback.isBlank() ? feedback : "Approved & Locked");
        dataStore.reports().save(report);
        dataStore.notifyChanged("REPORT_APPROVED_LOCKED");
        return report;
    }

    public SessionReport requestCorrections(String reportId, String feedback) {
        SessionReport report = getReportById(reportId);
        LabFaculty faculty = authService.requireLabFacultyForLab(report.getLaboratoryId());
        if (report.isLocked()) {
            throw new ReportLockedException(reportId);
        }
        if (feedback == null || feedback.isBlank()) {
            throw new ValidationException("Please provide feedback explaining the requested corrections.");
        }
        report.setStatus(ReportStatus.CORRECTIONS_REQUESTED);
        report.setReviewedByFacultyId(faculty.getId());
        report.setReviewedAt(LocalDateTime.now());
        report.setFacultyFeedback(feedback.trim());
        dataStore.reports().save(report);
        dataStore.notifyChanged("REPORT_CORRECTIONS_REQUESTED");
        return report;
    }

    public List<SessionReport> getReportsForCurrentUser() {
        User user = authService.requireLoggedIn();
        if (user instanceof Teacher teacher) {
            return dataStore.reports().findWhere(r -> r.getTeacherId().equals(teacher.getId()));
        }
        if (user instanceof LabFaculty faculty) {
            return dataStore.reports().findWhere(r -> faculty.canManageLab(r.getLaboratoryId()));
        }
        return dataStore.reports().findAll();
    }

    public SessionReport getReportById(String reportId) {
        return dataStore.reports().findById(reportId)
                .orElseThrow(() -> new EntityNotFoundException("SessionReport", reportId));
    }

    private String buildSessionSummary(LabSession session) {
        String teacherName = dataStore.users().findById(session.getTeacherId())
                .map(User::getFullName).orElse(session.getTeacherId());
        String labName = dataStore.laboratories().findById(session.getLaboratoryId())
                .map(Laboratory::toString).orElse(session.getLaboratoryId());
        return String.format(
                "Session %s | Date: %s (%s - %s)%nLaboratory: %s%nTeacher: %s%nSubject: %s — %s%nExperiment: %s%nDetails: %s%nActivities Performed: %s%nStatus: %s",
                session.getId(),
                session.getSessionDate(),
                session.getStartTime(),
                session.getEndTime(),
                labName,
                teacherName,
                session.getSubjectCode(),
                session.getSubjectName(),
                session.getExperimentTitle(),
                session.getExperimentDetails().isBlank() ? "N/A" : session.getExperimentDetails(),
                session.getActivitiesPerformed().isBlank() ? "Not recorded yet" : session.getActivitiesPerformed(),
                session.getStatus());
    }

    private String buildEquipmentSummary(LabSession session) {
        List<EquipmentRequest> reqs = dataStore.requests().findWhere(r -> r.getSessionId().equals(session.getId()));
        if (reqs.isEmpty()) {
            return "No equipment lending requests linked to this session.";
        }
        StringBuilder sb = new StringBuilder();
        for (EquipmentRequest req : reqs) {
            String eqName = dataStore.equipment().findById(req.getEquipmentId())
                    .map(Equipment::getName).orElse(req.getEquipmentId());
            sb.append(String.format("- %s (%s) | Qty: %d | Status: %s",
                    eqName, req.getEquipmentId(), req.getRequestedQuantity(), req.getStatus()));
            if (req.getCheckedOutAt() != null) {
                sb.append(" | Out: ").append(req.getCheckedOutAt().format(DT_FMT));
            }
            if (req.getReturnedAt() != null) {
                sb.append(" | Returned: ").append(req.getReturnedAt().format(DT_FMT));
            }
            if (req.getReturnedCondition() != null) {
                sb.append(" | Cond: ").append(req.getReturnedCondition());
            }
            if (req.getDamagedOrMissingCount() > 0) {
                sb.append(" | Damaged/Missing: ").append(req.getDamagedOrMissingCount());
            }
            sb.append(System.lineSeparator());
        }
        return sb.toString().trim();
    }
}
