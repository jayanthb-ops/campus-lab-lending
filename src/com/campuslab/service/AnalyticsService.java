package com.campuslab.service;

import com.campuslab.model.*;
import com.campuslab.repository.DataStore;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Module 6 — Analytics & Consolidated Reporting Service.
 * Uses Java Streams and java.time to compute session, equipment, damage, monthly, and semester metrics.
 */
public class AnalyticsService {
    private final DataStore dataStore;

    public AnalyticsService(DataStore dataStore) {
        this.dataStore = dataStore;
    }

    public record AnalyticsSummary(
            LocalDate fromDate,
            LocalDate toDate,
            String teacherFilterId,
            int totalSessions,
            int completedSessions,
            int activeOrPlannedSessions,
            int pendingReportsCount,
            int lockedReportsCount,
            int totalEquipmentUnits,
            int totalDamagedInventoryUnits,
            int totalDamageReportEntries,
            Map<String, Long> sessionsByTeacher,
            Map<String, Long> sessionsByLaboratory,
            Map<String, EquipmentUsageStat> equipmentUsageStats,
            List<DamagedEquipmentStat> damagedEquipmentStats,
            List<PendingReportItem> pendingSessionReports,
            Map<String, Long> monthlySessionCounts,
            Map<String, Long> semesterSessionCounts
    ) {
    }

    public record EquipmentUsageStat(String equipmentId, String equipmentName, String labCode,
                                     long requestCount, int totalUnitsLent, int damagedUnits) {
    }

    public record DamagedEquipmentStat(String equipmentId, String equipmentName, String labCode,
                                       EquipmentCondition currentCondition, int damagedUnitsInStock,
                                       int reportedDamageIncidents) {
    }

    public record PendingReportItem(String sessionId, String subjectAndExperiment, String teacherName,
                                    String labCode, LocalDate sessionDate, String reportStatus) {
    }

    public AnalyticsSummary generateAnalytics(LocalDate fromDate, LocalDate toDate, String teacherFilterId) {
        List<LabSession> filteredSessions = dataStore.sessions().findAll().stream()
                .filter(s -> fromDate == null || !s.getSessionDate().isBefore(fromDate))
                .filter(s -> toDate == null || !s.getSessionDate().isAfter(toDate))
                .filter(s -> teacherFilterId == null || teacherFilterId.isBlank() || s.getTeacherId().equals(teacherFilterId))
                .sorted(Comparator.comparing(LabSession::getSessionDate))
                .toList();

        int totalSessions = filteredSessions.size();
        int completedSessions = (int) filteredSessions.stream()
                .filter(s -> s.getStatus() == SessionStatus.COMPLETED)
                .count();
        int activeOrPlanned = (int) filteredSessions.stream()
                .filter(s -> s.getStatus() == SessionStatus.PLANNED || s.getStatus() == SessionStatus.ACTIVE)
                .count();

        Map<String, String> userNames = dataStore.users().findAll().stream()
                .collect(Collectors.toMap(User::getId, User::getFullName, (a, b) -> a));
        Map<String, String> labLabels = dataStore.laboratories().findAll().stream()
                .collect(Collectors.toMap(Laboratory::getId, l -> l.getCode() + " (" + l.getName() + ")", (a, b) -> a));

        Map<String, Long> sessionsByTeacher = filteredSessions.stream()
                .collect(Collectors.groupingBy(
                        s -> userNames.getOrDefault(s.getTeacherId(), s.getTeacherId()),
                        LinkedHashMap::new,
                        Collectors.counting()));

        Map<String, Long> sessionsByLab = filteredSessions.stream()
                .collect(Collectors.groupingBy(
                        s -> labLabels.getOrDefault(s.getLaboratoryId(), s.getLaboratoryId()),
                        LinkedHashMap::new,
                        Collectors.counting()));

        // Monthly & Semester-wise aggregation
        Map<String, Long> monthlyCounts = new LinkedHashMap<>();
        filteredSessions.stream()
                .collect(Collectors.groupingBy(s -> YearMonth.from(s.getSessionDate()), Collectors.counting()))
                .entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .forEach(e -> monthlyCounts.put(e.getKey().toString(), e.getValue()));

        Map<String, Long> semesterCounts = new LinkedHashMap<>();
        for (LabSession s : filteredSessions) {
            String sem = toAcademicSemester(s.getSessionDate());
            semesterCounts.merge(sem, 1L, Long::sum);
        }

        // Equipment usage scoped to filtered sessions
        List<String> sessionIds = filteredSessions.stream().map(LabSession::getId).toList();
        List<EquipmentRequest> matchingRequests = dataStore.requests().findAll().stream()
                .filter(r -> sessionIds.contains(r.getSessionId()))
                .filter(r -> r.getStatus() != RequestStatus.REJECTED)
                .toList();

        Map<String, EquipmentUsageStat> usageMap = new LinkedHashMap<>();
        for (Equipment eq : dataStore.equipment().findAll()) {
            List<EquipmentRequest> eqReqs = matchingRequests.stream()
                    .filter(r -> r.getEquipmentId().equals(eq.getId()))
                    .toList();
            long reqCount = eqReqs.size();
            int unitsLent = eqReqs.stream().mapToInt(EquipmentRequest::getRequestedQuantity).sum();
            int damagedFromReqs = eqReqs.stream().mapToInt(EquipmentRequest::getDamagedOrMissingCount).sum();
            if (reqCount > 0 || (fromDate == null && toDate == null && (teacherFilterId == null || teacherFilterId.isBlank()))) {
                String labCode = dataStore.laboratories().findById(eq.getLaboratoryId())
                        .map(Laboratory::getCode).orElse(eq.getLaboratoryId());
                usageMap.put(eq.getId(), new EquipmentUsageStat(
                        eq.getId(), eq.getName(), labCode, reqCount, unitsLent,
                        Math.max(eq.getDamagedQuantity(), damagedFromReqs)));
            }
        }

        // Damaged equipment & report damage entries
        Map<String, Integer> reportDamageCounts = new LinkedHashMap<>();
        int totalDamageEntries = 0;
        for (SessionReport rep : dataStore.reports().findAll()) {
            if (!sessionIds.contains(rep.getSessionId())) {
                continue;
            }
            for (DamageEntry entry : rep.getDamageEntries()) {
                totalDamageEntries++;
                reportDamageCounts.merge(entry.getEquipmentId(), entry.getQuantityAffected(), Integer::sum);
            }
        }

        List<DamagedEquipmentStat> damagedList = new ArrayList<>();
        int totalDamagedUnits = 0;
        int totalInventoryUnits = 0;
        for (Equipment eq : dataStore.equipment().findAll()) {
            totalInventoryUnits += eq.getTotalQuantity();
            totalDamagedUnits += eq.getDamagedQuantity();
            int incidents = reportDamageCounts.getOrDefault(eq.getId(), 0);
            if (eq.getDamagedQuantity() > 0 || !eq.getCondition().isUsable() || incidents > 0) {
                String labCode = dataStore.laboratories().findById(eq.getLaboratoryId())
                        .map(Laboratory::getCode).orElse(eq.getLaboratoryId());
                damagedList.add(new DamagedEquipmentStat(
                        eq.getId(), eq.getName(), labCode, eq.getCondition(), eq.getDamagedQuantity(), incidents));
            }
        }

        // Pending session reports
        Map<String, SessionReport> reportBySession = dataStore.reports().findAll().stream()
                .collect(Collectors.toMap(SessionReport::getSessionId, r -> r, (a, b) -> a));

        List<PendingReportItem> pendingReports = new ArrayList<>();
        int lockedCount = 0;
        for (LabSession s : filteredSessions) {
            if (s.getStatus() == SessionStatus.CANCELLED) {
                continue;
            }
            SessionReport rep = reportBySession.get(s.getId());
            if (rep != null && rep.isLocked()) {
                lockedCount++;
            } else {
                String statusLabel = (rep == null) ? "Not Generated" : rep.getStatus().getDisplayName();
                String labCode = dataStore.laboratories().findById(s.getLaboratoryId())
                        .map(Laboratory::getCode).orElse(s.getLaboratoryId());
                pendingReports.add(new PendingReportItem(
                        s.getId(),
                        s.getSubjectCode() + " — " + s.getExperimentTitle(),
                        userNames.getOrDefault(s.getTeacherId(), s.getTeacherId()),
                        labCode,
                        s.getSessionDate(),
                        statusLabel));
            }
        }

        return new AnalyticsSummary(
                fromDate,
                toDate,
                teacherFilterId,
                totalSessions,
                completedSessions,
                activeOrPlanned,
                pendingReports.size(),
                lockedCount,
                totalInventoryUnits,
                totalDamagedUnits,
                totalDamageEntries,
                sessionsByTeacher,
                sessionsByLab,
                usageMap,
                damagedList,
                pendingReports,
                monthlyCounts,
                semesterCounts);
    }

    public static String toAcademicSemester(LocalDate date) {
        int month = date.getMonthValue();
        int year = date.getYear();
        if (month <= 6) {
            return year + " Even Sem (Jan-Jun)";
        }
        return year + " Odd Sem (Jul-Dec)";
    }
}
