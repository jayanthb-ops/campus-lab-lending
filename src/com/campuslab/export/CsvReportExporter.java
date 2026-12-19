package com.campuslab.export;

import com.campuslab.model.SessionReport;
import com.campuslab.service.AnalyticsService.AnalyticsSummary;
import com.campuslab.service.AnalyticsService.DamagedEquipmentStat;
import com.campuslab.service.AnalyticsService.EquipmentUsageStat;
import com.campuslab.service.AnalyticsService.PendingReportItem;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

/**
 * Exports consolidated analytics tables to CSV format for spreadsheet analysis.
 */
public class CsvReportExporter implements ReportExporter {
    @Override
    public void exportSessionReport(SessionReport report, Path destination) throws IOException {
        if (destination.getParent() != null) {
            Files.createDirectories(destination.getParent());
        }
        StringBuilder sb = new StringBuilder();
        sb.append("Report ID,Session ID,Teacher ID,Laboratory ID,Status,Locked,Observations,Remarks,Faculty Feedback\n");
        sb.append(csv(report.getId())).append(',')
                .append(csv(report.getSessionId())).append(',')
                .append(csv(report.getTeacherId())).append(',')
                .append(csv(report.getLaboratoryId())).append(',')
                .append(csv(report.getStatus().getDisplayName())).append(',')
                .append(report.isLocked()).append(',')
                .append(csv(report.getObservations())).append(',')
                .append(csv(report.getRemarks())).append(',')
                .append(csv(report.getFacultyFeedback())).append('\n');
        Files.writeString(destination, sb.toString(), StandardCharsets.UTF_8);
    }

    @Override
    public void exportConsolidatedAnalytics(AnalyticsSummary summary, Path destination) throws IOException {
        if (destination.getParent() != null) {
            Files.createDirectories(destination.getParent());
        }
        StringBuilder sb = new StringBuilder();
        sb.append("SECTION,KEY,VALUE_1,VALUE_2,VALUE_3\n");
        sb.append("OVERVIEW,Total Sessions,").append(summary.totalSessions()).append(",,\n");
        sb.append("OVERVIEW,Completed Sessions,").append(summary.completedSessions()).append(",,\n");
        sb.append("OVERVIEW,Pending Reports,").append(summary.pendingReportsCount()).append(",,\n");
        sb.append("OVERVIEW,Locked Reports,").append(summary.lockedReportsCount()).append(",,\n");
        sb.append("OVERVIEW,Damaged Inventory Units,").append(summary.totalDamagedInventoryUnits()).append(",,\n");

        for (Map.Entry<String, Long> e : summary.sessionsByTeacher().entrySet()) {
            sb.append("TEACHER_SESSIONS,").append(csv(e.getKey())).append(',').append(e.getValue()).append(",,\n");
        }
        for (Map.Entry<String, Long> e : summary.sessionsByLaboratory().entrySet()) {
            sb.append("LAB_SESSIONS,").append(csv(e.getKey())).append(',').append(e.getValue()).append(",,\n");
        }
        for (Map.Entry<String, Long> e : summary.monthlySessionCounts().entrySet()) {
            sb.append("MONTHLY_SESSIONS,").append(csv(e.getKey())).append(',').append(e.getValue()).append(",,\n");
        }
        for (Map.Entry<String, Long> e : summary.semesterSessionCounts().entrySet()) {
            sb.append("SEMESTER_SESSIONS,").append(csv(e.getKey())).append(',').append(e.getValue()).append(",,\n");
        }
        for (EquipmentUsageStat eq : summary.equipmentUsageStats().values()) {
            sb.append("EQUIPMENT_USAGE,").append(csv(eq.equipmentId())).append(',')
                    .append(csv(eq.equipmentName())).append(',')
                    .append(eq.requestCount()).append(',')
                    .append(eq.totalUnitsLent()).append('\n');
        }
        for (DamagedEquipmentStat d : summary.damagedEquipmentStats()) {
            sb.append("DAMAGED_EQUIPMENT,").append(csv(d.equipmentId())).append(',')
                    .append(csv(d.equipmentName())).append(',')
                    .append(csv(d.currentCondition().getDisplayName())).append(',')
                    .append(d.damagedUnitsInStock()).append('\n');
        }
        for (PendingReportItem p : summary.pendingSessionReports()) {
            sb.append("PENDING_REPORT,").append(csv(p.sessionId())).append(',')
                    .append(csv(p.teacherName())).append(',')
                    .append(csv(p.sessionDate().toString())).append(',')
                    .append(csv(p.reportStatus())).append('\n');
        }
        Files.writeString(destination, sb.toString(), StandardCharsets.UTF_8);
    }

    private static String csv(String value) {
        if (value == null) {
            return "\"\"";
        }
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
