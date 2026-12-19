package com.campuslab.export;

import com.campuslab.model.DamageEntry;
import com.campuslab.model.Equipment;
import com.campuslab.model.Laboratory;
import com.campuslab.model.SessionReport;
import com.campuslab.model.User;
import com.campuslab.repository.DataStore;
import com.campuslab.service.AnalyticsService.AnalyticsSummary;
import com.campuslab.service.AnalyticsService.DamagedEquipmentStat;
import com.campuslab.service.AnalyticsService.EquipmentUsageStat;
import com.campuslab.service.AnalyticsService.PendingReportItem;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Exports Individual Session Reports (Module 5) and Consolidated Analytics Reports (Module 6) to PDF.
 */
public class PdfReportExporter implements ReportExporter {
    private static final DateTimeFormatter DT_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private final DataStore dataStore;

    public PdfReportExporter(DataStore dataStore) {
        this.dataStore = dataStore;
    }

    @Override
    public void exportSessionReport(SessionReport report, Path destination) throws IOException {
        SimplePdfWriter pdf = new SimplePdfWriter("Session Report - " + report.getId());
        String teacherName = dataStore.users().findById(report.getTeacherId())
                .map(User::getFullName).orElse(report.getTeacherId());
        String labName = dataStore.laboratories().findById(report.getLaboratoryId())
                .map(Laboratory::toString).orElse(report.getLaboratoryId());

        pdf.addTitle("CAMPUS LAB & EQUIPMENT LENDING SYSTEM");
        pdf.addHeading("INDIVIDUAL SESSION REPORT: " + report.getId());
        pdf.addKeyValue("Report Status", report.getStatus().getDisplayName() + (report.isLocked() ? " [LOCKED]" : ""));
        pdf.addKeyValue("Generated At", report.getGeneratedAt().format(DT_FMT));
        pdf.addKeyValue("Teacher", teacherName);
        pdf.addKeyValue("Laboratory", labName);

        pdf.addHeading("1. Session Details (Auto-Populated)");
        pdf.addParagraph(report.getAutoSessionSummary());

        pdf.addHeading("2. Linked Equipment & Lending Summary (Auto-Populated)");
        pdf.addParagraph(report.getAutoEquipmentSummary());

        pdf.addHeading("3. Teacher Observations & Remarks");
        pdf.addKeyValue("Observations", report.getObservations().isBlank() ? "None" : report.getObservations());
        pdf.addKeyValue("Remarks", report.getRemarks().isBlank() ? "None" : report.getRemarks());

        pdf.addHeading("4. Equipment Damage / Missing Items");
        if (report.getDamageEntries().isEmpty()) {
            pdf.addParagraph("No damaged or missing items reported.");
        } else {
            for (DamageEntry entry : report.getDamageEntries()) {
                pdf.addParagraph("* " + entry);
            }
        }

        pdf.addHeading("5. Lab Faculty Verification & Lock Status");
        pdf.addKeyValue("Submitted At", report.getSubmittedAt() != null ? report.getSubmittedAt().format(DT_FMT) : "Not submitted");
        String reviewerName = report.getReviewedByFacultyId() != null
                ? dataStore.users().findById(report.getReviewedByFacultyId()).map(User::getFullName).orElse(report.getReviewedByFacultyId())
                : "Pending Review";
        pdf.addKeyValue("Reviewed By", reviewerName);
        pdf.addKeyValue("Reviewed At", report.getReviewedAt() != null ? report.getReviewedAt().format(DT_FMT) : "-");
        pdf.addKeyValue("Faculty Feedback", report.getFacultyFeedback().isBlank() ? "-" : report.getFacultyFeedback());
        pdf.addKeyValue("Locked", report.isLocked() ? "YES (Immutable)" : "NO");

        pdf.writeTo(destination);
    }

    @Override
    public void exportConsolidatedAnalytics(AnalyticsSummary summary, Path destination) throws IOException {
        SimplePdfWriter pdf = new SimplePdfWriter("Consolidated Lab Analytics Report");
        pdf.addTitle("CAMPUS LAB - CONSOLIDATED ANALYTICS REPORT");
        pdf.addKeyValue("Date Filter",
                (summary.fromDate() != null ? summary.fromDate().toString() : "Start")
                        + " to "
                        + (summary.toDate() != null ? summary.toDate().toString() : "Present"));
        String teacherFilterLabel = "All Teachers";
        if (summary.teacherFilterId() != null && !summary.teacherFilterId().isBlank()) {
            teacherFilterLabel = dataStore.users().findById(summary.teacherFilterId())
                    .map(User::getFullName).orElse(summary.teacherFilterId());
        }
        pdf.addKeyValue("Teacher Filter", teacherFilterLabel);

        pdf.addHeading("1. Executive Overview");
        pdf.addKeyValue("Total Sessions", String.valueOf(summary.totalSessions()));
        pdf.addKeyValue("Completed Sessions", String.valueOf(summary.completedSessions()));
        pdf.addKeyValue("Planned / Active Sessions", String.valueOf(summary.activeOrPlannedSessions()));
        pdf.addKeyValue("Pending Session Reports", String.valueOf(summary.pendingReportsCount()));
        pdf.addKeyValue("Approved & Locked Reports", String.valueOf(summary.lockedReportsCount()));
        pdf.addKeyValue("Total Equipment Units", String.valueOf(summary.totalEquipmentUnits()));
        pdf.addKeyValue("Damaged Units in Inventory", String.valueOf(summary.totalDamagedInventoryUnits()));
        pdf.addKeyValue("Damage Incidents in Reports", String.valueOf(summary.totalDamageReportEntries()));

        pdf.addHeading("2. Sessions by Teacher");
        if (summary.sessionsByTeacher().isEmpty()) {
            pdf.addParagraph("No matching sessions.");
        } else {
            for (Map.Entry<String, Long> e : summary.sessionsByTeacher().entrySet()) {
                pdf.addParagraph("- " + e.getKey() + ": " + e.getValue() + " session(s)");
            }
        }

        pdf.addHeading("3. Laboratory-Wise Session Statistics");
        if (summary.sessionsByLaboratory().isEmpty()) {
            pdf.addParagraph("No matching sessions.");
        } else {
            for (Map.Entry<String, Long> e : summary.sessionsByLaboratory().entrySet()) {
                pdf.addParagraph("- " + e.getKey() + ": " + e.getValue() + " session(s)");
            }
        }

        pdf.addHeading("4. Monthly & Semester-Wise Breakdown");
        pdf.addParagraph("Monthly Sessions:");
        if (summary.monthlySessionCounts().isEmpty()) {
            pdf.addParagraph("  None");
        } else {
            for (Map.Entry<String, Long> e : summary.monthlySessionCounts().entrySet()) {
                pdf.addParagraph("  * " + e.getKey() + ": " + e.getValue());
            }
        }
        pdf.addBlankLine();
        pdf.addParagraph("Semester-Wise Sessions:");
        if (summary.semesterSessionCounts().isEmpty()) {
            pdf.addParagraph("  None");
        } else {
            for (Map.Entry<String, Long> e : summary.semesterSessionCounts().entrySet()) {
                pdf.addParagraph("  * " + e.getKey() + ": " + e.getValue());
            }
        }

        pdf.addHeading("5. Equipment Usage Statistics");
        if (summary.equipmentUsageStats().isEmpty()) {
            pdf.addParagraph("No equipment usage recorded for the selected filters.");
        } else {
            for (EquipmentUsageStat stat : summary.equipmentUsageStats().values()) {
                pdf.addParagraph(String.format("- %s (%s) [%s] | Requests: %d | Units Lent: %d | Damaged: %d",
                        stat.equipmentName(), stat.equipmentId(), stat.labCode(),
                        stat.requestCount(), stat.totalUnitsLent(), stat.damagedUnits()));
            }
        }

        pdf.addHeading("6. Damaged Equipment Statistics");
        if (summary.damagedEquipmentStats().isEmpty()) {
            pdf.addParagraph("No damaged equipment recorded.");
        } else {
            for (DamagedEquipmentStat d : summary.damagedEquipmentStats()) {
                pdf.addParagraph(String.format("- %s (%s) [%s] | Condition: %s | Damaged Stock: %d | Report Incidents: %d",
                        d.equipmentName(), d.equipmentId(), d.labCode(),
                        d.currentCondition(), d.damagedUnitsInStock(), d.reportedDamageIncidents()));
            }
        }

        pdf.addHeading("7. Pending Session Reports");
        if (summary.pendingSessionReports().isEmpty()) {
            pdf.addParagraph("All matching session reports are approved and locked.");
        } else {
            for (PendingReportItem p : summary.pendingSessionReports()) {
                pdf.addParagraph(String.format("- %s | %s | %s | %s | %s | Status: %s",
                        p.sessionId(), p.sessionDate(), p.labCode(), p.teacherName(),
                        p.subjectAndExperiment(), p.reportStatus()));
            }
        }

        pdf.writeTo(destination);
    }

    /**
     * Exports a complete Campus Equipment Inventory Report to PDF 1.4,
     * including executive stock totals, lab-wise summary, and full item details.
     */
    public void exportInventoryReport(List<Equipment> items, Path destination) throws IOException {
        SimplePdfWriter pdf = new SimplePdfWriter("Campus Lab Equipment Inventory Report");
        Map<String, String> labCodeMap = dataStore.laboratories().findAll().stream()
                .collect(Collectors.toMap(Laboratory::getId, Laboratory::getCode, (a, b) -> a));

        int totalItems = items.size();
        int totalUnits = items.stream().mapToInt(Equipment::getTotalQuantity).sum();
        int availUnits = items.stream().mapToInt(Equipment::getAvailableQuantity).sum();
        int damagedUnits = items.stream().mapToInt(Equipment::getDamagedQuantity).sum();
        long maintItems = items.stream()
                .filter(e -> e.getStatus() == com.campuslab.model.EquipmentStatus.UNDER_MAINTENANCE).count();

        pdf.addTitle("CAMPUS LAB - COMPLETE EQUIPMENT INVENTORY REPORT");
        pdf.addKeyValue("Generated At", LocalDateTime.now().format(DT_FMT));
        pdf.addKeyValue("Total Catalog Items", String.valueOf(totalItems));
        pdf.addKeyValue("Total Physical Units", String.valueOf(totalUnits));
        pdf.addKeyValue("Available Units", String.valueOf(availUnits));
        pdf.addKeyValue("Damaged Units", String.valueOf(damagedUnits));
        pdf.addKeyValue("Items Under Maintenance", String.valueOf(maintItems));

        pdf.addHeading("1. Laboratory-Wise Stock Breakdown");
        for (Laboratory lab : dataStore.laboratories().findAll()) {
            List<Equipment> inLab = items.stream()
                    .filter(e -> lab.getId().equals(e.getLaboratoryId())).toList();
            int labTot = inLab.stream().mapToInt(Equipment::getTotalQuantity).sum();
            int labAvail = inLab.stream().mapToInt(Equipment::getAvailableQuantity).sum();
            pdf.addParagraph(String.format("- %s (%s) | Catalog Items: %d | Available: %d / %d units",
                    lab.getCode(), lab.getName(), inLab.size(), labAvail, labTot));
        }

        pdf.addHeading("2. Detailed Equipment Catalog");
        if (items.isEmpty()) {
            pdf.addParagraph("No equipment items in catalog.");
        } else {
            for (Equipment eq : items) {
                String labCode = labCodeMap.getOrDefault(eq.getLaboratoryId(), eq.getLaboratoryId());
                pdf.addParagraph(String.format("[%s] %s (%s) | Lab: %s | Stock: %d/%d (Damaged: %d)",
                        eq.getId(), eq.getName(), eq.getCategory().getDisplayName(), labCode,
                        eq.getAvailableQuantity(), eq.getTotalQuantity(), eq.getDamagedQuantity()));
                pdf.addParagraph(String.format("    Condition: %s | Status: %s | Manufacturer: %s | %s",
                        eq.getCondition().getDisplayName(), eq.getStatus().getDisplayName(),
                        eq.getManufacturer().isBlank() ? "-" : eq.getManufacturer(),
                        eq.getSpecificDetails()));
                pdf.addBlankLine();
            }
        }
        pdf.writeTo(destination);
    }

    /**
     * Generates a comprehensive Architecture Guide PDF documenting the Frontend (Swing UI),
     * Backend (Models, Services, Exporters), and Database / Persistence architecture.
     */
    public void exportArchitectureGuide(Path destination) throws IOException {
        SimplePdfWriter pdf = new SimplePdfWriter("CampusLab System Architecture Guide");
        pdf.addTitle("CAMPUS LAB - SYSTEM ARCHITECTURE DOCUMENTATION");
        pdf.addKeyValue("Application", "Campus Lab & Equipment Lending System (Pure Java)");
        pdf.addKeyValue("Generated At", LocalDateTime.now().format(DT_FMT));
        pdf.addKeyValue("Layers", "Frontend (Swing UI) -> Backend (Services & Exporters) -> Database (File Repositories)");

        pdf.addHeading("1. High-Level Layered Architecture");
        pdf.addParagraph("The application follows a strict 3-layer object-oriented architecture launched from com.campuslab.Main:");
        pdf.addParagraph("1) Presentation / Frontend Layer (com.campuslab.ui): Java Swing frames and panels styled with the Carbon & Crimson Theme. Views never mutate repository files directly; they invoke service methods and subscribe to DataChangeListener updates.");
        pdf.addParagraph("2) Business / Backend Layer (com.campuslab.service, com.campuslab.model, com.campuslab.export, com.campuslab.exception): Encapsulates domain models, role & department access control, state-machine transitions, analytics aggregation, and PDF/CSV exporters.");
        pdf.addParagraph("3) Database / Persistence Layer (com.campuslab.repository, com.campuslab.util): Generic Repository<T, ID> contract implemented by InMemoryFileRepository<T> backed by Java object serialization in data/*.dat, coordinated via DataStore and SeedDataLoader.");

        pdf.addHeading("2. Frontend Architecture (com.campuslab.ui)");
        pdf.addParagraph("* Theme & Custom Rendering (Theme.java, IconFactory.java, WrapLayout.java): Defines dark surface elevation colors, LCD-antialiased typography, vector icons, well-rounded corners (RoundedBorder/RoundedPanel/RoundedButton), dark modal popups, custom scrollbars/tabs, and strict vertical vs Shift+sideways table scrolling.");
        pdf.addParagraph("* Authentication Gate (LoginFrame.java): Supports role toggling (Teacher vs Lab Faculty / Assistant) and department-isolated demo accounts (Physics vs Chemistry).");
        pdf.addParagraph("* Application Shell (MainFrame.java): Hosts a balanced 3-zone top bar (CampusLab Overview button on left, centered global equipment search box, My Profile button on top-right), a collapsible left navigation rail with live session count badge, and a CardLayout content area.");
        pdf.addParagraph("* Overview Dashboard (DashboardHomePanel.java, InteractiveChartsPanel.java): Displays role-scoped KPI cards, animated bar charts, a full-width Laboratory Sessions table, and a full-width Action Center & Pending Tasks list stacked underneath.");
        pdf.addParagraph("* Sessions & Live Room (SessionPanel.java, LiveSessionRoomPanel.java, SessionDialogs.java): Always uses Cards view for Laboratory Sessions; provides branch-scoped pre-configured experiment presets, branch-filtered labs (Lab 1 to Lab 5 per branch), collapsible Selected Session Inspector, real-time elapsed timer, counter equipment issuing/returns, and direct End Live Session workflow.");
        pdf.addParagraph("* Equipment Inventory (EquipmentPanel.java): Focuses on the sideways-scrollable inventory table with a collapsible live filter bar (no Apply button) plus a Components in Lab directory mode and Inventory PDF export.");
        pdf.addParagraph("* Lending & Audit (LendingPanel.java): Tabbed workspace with sideways-scrollable tables for Request/Approval/Checkout/Return/Verification lifecycle and immutable Transaction History.");
        pdf.addParagraph("* Session Reports (SessionReportPanel.java): Shows the All Session Reports table, direct Lock Report / Request Corrections / Export PDF actions, and a hideable Equipment Damage / Missing Log panel.");
        pdf.addParagraph("* Analytics, SQL Console & Profile (AnalyticsPanel.java, SqlConsolePanel.java, ProfilePanel.java): Date/teacher-filtered analytics with PDF/CSV export, an interactive read-only SQL Console (SELECT, SHOW TABLES, DESCRIBE), and Profile management with Sign Out.");

        pdf.addHeading("3. Backend Architecture (Models, Services, Exceptions, Exporters)");
        pdf.addParagraph("* AppContext (com.campuslab.service.AppContext): Composition root wiring DataStore, AuthService, EquipmentService, SessionService, LendingService, ReportService, AnalyticsService, PdfReportExporter, and CsvReportExporter.");
        pdf.addParagraph("* Domain Inheritance & Interfaces (com.campuslab.model): Identifiable and Lendable interfaces; User abstract base class extended by Teacher and LabFaculty; Equipment abstract base class extended by ApparatusKit, MeasuringInstrument, and LabTool; Laboratory (with department Physics/Chemistry); LabSession, EquipmentRequest, LendingTransaction, SessionReport, and DamageEntry.");
        pdf.addParagraph("* AuthService: Handles credential verification, profile updates, dynamic Teacher/Lab Assistant registration, and department/lab access scoping via getAccessibleLaboratoriesForCurrentUser().");
        pdf.addParagraph("* EquipmentService: Validates inventory mutations, enforces lab-assigned faculty authorization, prevents reassigning/removing equipment with active requests, and provides stream-based searchAndFilter() and getLabComponentDirectory().");
        pdf.addParagraph("* SessionService: Enforces department isolation on session creation (Physics teachers only in Physics labs; Chemistry teachers only in Chemistry labs), manages Live Room activation, co-teacher/assistant rosters, and direct completion.");
        pdf.addParagraph("* LendingService: Implements both standard request->approve->checkout->return->verify lifecycle and immediate Live Room counterLendAndConfirm(), updating equipment available/damaged counts and writing immutable LendingTransaction audit records.");
        pdf.addParagraph("* ReportService & AnalyticsService: Auto-populates session & equipment summaries, tracks damage entries, enforces ReportLockedException on approved reports, and aggregates session/equipment/damage metrics using Java Streams.");
        pdf.addParagraph("* Exception Hierarchy (com.campuslab.exception): LabSystemException base extended by AuthenticationException, UnauthorizedAccessException, ValidationException, EntityNotFoundException, InsufficientEquipmentException, and ReportLockedException.");
        pdf.addParagraph("* Pure-Java Exporters (com.campuslab.export): SimplePdfWriter constructs valid PDF 1.4 byte streams with Type1 Helvetica fonts and xref tables; PdfReportExporter and CsvReportExporter format session, analytics, inventory, and architecture outputs.");

        pdf.addHeading("4. Database & Persistence Architecture");
        pdf.addParagraph("* Repository Pattern: Repository<T extends Identifiable, String> defines save, findById, findAll, findWhere, existsById, deleteById, count, and clear. InMemoryFileRepository<T> maintains a thread-safe LinkedHashMap cache synchronized with disk via ObjectOutputStream/ObjectInputStream.");
        pdf.addParagraph("* DataStore Files (data/*.dat): 7 entity stores - users.dat (User), laboratories.dat (Laboratory), equipment.dat (Equipment), sessions.dat (LabSession), requests.dat (EquipmentRequest), transactions.dat (LendingTransaction), and reports.dat (SessionReport).");
        pdf.addParagraph("* Branch-Isolated Schema (SeedDataLoader):");
        pdf.addParagraph("  - Laboratories (10): 5 Physics labs (LAB-001..LAB-005: PHY-1 to PHY-5, Lab 1..Lab 5) and 5 Chemistry labs (LAB-006..LAB-010: CHM-1 to CHM-5, Lab 1..Lab 5).");
        pdf.addParagraph("  - Users: Single-department Teachers (Physics OR Chemistry) and Lab Faculty assigned strictly to their department's labs.");
        pdf.addParagraph("  - Equipment: Polymorphic items partitioned into Physics labs (LAB-001..LAB-005) and Chemistry labs (LAB-006..LAB-010).");
        pdf.addParagraph("* Entity Relationships & Referential Integrity:");
        pdf.addParagraph("  - Laboratory (1) -> Equipment (N) via equipment.laboratoryId");
        pdf.addParagraph("  - Teacher (1) -> LabSession (N) via session.teacherId & participantTeacherIds; Laboratory (1) -> LabSession (N) via session.laboratoryId");
        pdf.addParagraph("  - LabSession (1) <-> EquipmentRequest (N) via request.sessionId and session.linkedRequestIds");
        pdf.addParagraph("  - Equipment (1) -> EquipmentRequest (N) via request.equipmentId");
        pdf.addParagraph("  - EquipmentRequest (1) -> LendingTransaction (N) audit trail via transaction.requestId");
        pdf.addParagraph("  - LabSession (1) -> SessionReport (0..1) via report.sessionId, embedding DamageEntry items");
        pdf.addParagraph("* Reactive Observer Sync: Every write in a service triggers DataStore.notifyChanged(event), causing MainFrame to refresh all Swing panels on the Event Dispatch Thread.");

        pdf.writeTo(destination);
    }
}
