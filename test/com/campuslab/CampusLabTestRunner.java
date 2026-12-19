package com.campuslab;

import com.campuslab.exception.*;
import com.campuslab.model.*;
import com.campuslab.service.AnalyticsService.AnalyticsSummary;
import com.campuslab.service.AppContext;
import com.campuslab.ui.*;
import com.campuslab.util.SeedDataLoader;

import javax.swing.*;
import java.awt.*;
import java.awt.event.InputEvent;
import java.awt.event.MouseWheelEvent;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Self-contained pure-Java integration & unit test suite covering Modules 1 through 6,
 * Live Session Room counter lending, dynamic Teacher/Lab Assistant assignment in live sessions,
 * OOP polymorphism, role & laboratory access restrictions, report locking, PDF/CSV export, and persistence.
 */
public class CampusLabTestRunner {
    private static int passed = 0;
    private static String createdTestSessionId;

    public static void main(String[] args) throws Exception {
        Path tempDir = Files.createTempDirectory("campuslab-test-");
        Path dataDir = tempDir.resolve("data");
        Path exportDir = tempDir.resolve("exports");
        Files.createDirectories(exportDir);

        AppContext ctx = new AppContext(dataDir);
        SeedDataLoader.seedIfEmpty(ctx.dataStore());

        testModule1ProfileAndRestrictions(ctx);
        testModule2EquipmentManagement(ctx);
        testModule3And4SessionsAndLendingLifecycle(ctx);
        testLiveSessionRoomCounterAndParticipants(ctx);
        testModule5SessionReportingLockAndPdf(ctx, exportDir);
        testModule6AnalyticsAndConsolidatedExports(ctx, exportDir);
        testEdgeCasesAndValidation(ctx);
        testPersistenceAcrossRestart(dataDir);
        testThemeColorContrastAndPalette();
        testUiPanelsLayoutAndNoOverlap(ctx);

        System.out.println("\nALL TESTS PASSED (" + passed + " assertions verified).");
        System.out.println("Test artifacts generated in: " + exportDir);
        System.exit(0);
    }

    private static void testModule1ProfileAndRestrictions(AppContext ctx) {
        User rajeshwari = ctx.authService().login("rajeshwari", "pass123", Role.TEACHER);
        assertTrue(rajeshwari instanceof Teacher, "rajeshwari should log in as Teacher");
        assertThrows(AuthenticationException.class,
                () -> ctx.authService().login("rajeshwari", "pass123", Role.LAB_FACULTY),
                "Logging in as wrong role must fail");
        assertThrows(AuthenticationException.class,
                () -> ctx.authService().login("rajeshwari", "wrong", Role.TEACHER),
                "Wrong password must fail");

        // Own profile management & validation
        ctx.authService().updateProfile(rajeshwari.getId(), "Dr. Rajeshwari Nair",
                "rajeshwari.new@college.edu", "Physics", "9998887776", "Optics, Quantum Physics", "");
        assertEquals("rajeshwari.new@college.edu", ctx.authService().getUserById(rajeshwari.getId()).getEmail(),
                "Teacher profile email should update");
        assertThrows(ValidationException.class,
                () -> ctx.authService().updateProfile(rajeshwari.getId(), "Dr. Rajeshwari Nair",
                        "invalid-email", "Physics", "9998887776", "Optics", ""),
                "Invalid email format must fail");
        assertThrows(ValidationException.class,
                () -> ctx.authService().updateProfile(rajeshwari.getId(), "Dr. Rajeshwari Nair",
                        "rajeshwari.new@college.edu", "Physics", "123", "Optics", ""),
                "Too-short phone number must fail");

        // Logged-in user cannot edit someone else's profile
        assertThrows(UnauthorizedAccessException.class,
                () -> ctx.authService().updateProfile("USR-T02", "Tamper", "a@b.c", "Chemistry", "9998887776", "", ""),
                "Users can only edit their own profile");

        // Teacher cannot add equipment (role restriction)
        assertThrows(UnauthorizedAccessException.class,
                () -> ctx.equipmentService().addEquipment("Spectrometer", EquipmentCategory.MEASURING_INSTRUMENT,
                        "LAB-001", 2, EquipmentCondition.EXCELLENT, "Olympus", "Optical", "0-360 deg", "", true),
                "Teachers cannot add equipment");

        // Lab Faculty login & assigned lab restriction (Vikram is Physics LAB-001..LAB-005, NOT Chemistry LAB-006)
        ctx.authService().login("vikram", "pass123", Role.LAB_FACULTY);
        assertThrows(UnauthorizedAccessException.class,
                () -> ctx.equipmentService().addEquipment("pH Meter", EquipmentCategory.MEASURING_INSTRUMENT,
                        "LAB-006", 2, EquipmentCondition.GOOD, "Thermo", "pH meter", "0-14 pH", "", true),
                "Lab Faculty cannot manage equipment in an unassigned lab");

        // Branch isolation: Physics teacher sees only 5 Physics labs, Chemistry teacher sees only 5 Chemistry labs
        ctx.authService().login("rajeshwari", "pass123", Role.TEACHER);
        List<Laboratory> phyLabs = ctx.authService().getAccessibleLaboratoriesForCurrentUser();
        assertEquals(5, phyLabs.size(), "Physics teacher must see exactly 5 Physics labs");
        assertTrue(phyLabs.stream().allMatch(l -> "Physics".equalsIgnoreCase(l.getDepartment())),
                "All accessible labs for Physics teacher must belong to Physics");
        assertThrows(UnauthorizedAccessException.class,
                () -> ctx.sessionService().createSession("LAB-006", "CH101", "Chem", "Cross-branch test",
                        "Should fail", LocalDate.now(), LocalTime.of(10, 0), LocalTime.of(11, 0)),
                "Physics teacher must not create session in Chemistry lab");

        ctx.authService().login("karthik", "pass123", Role.TEACHER);
        List<Laboratory> chmLabs = ctx.authService().getAccessibleLaboratoriesForCurrentUser();
        assertEquals(5, chmLabs.size(), "Chemistry teacher must see exactly 5 Chemistry labs");
        assertTrue(chmLabs.stream().allMatch(l -> "Chemistry".equalsIgnoreCase(l.getDepartment())),
                "All accessible labs for Chemistry teacher must belong to Chemistry");
        passed += 14;
    }

    private static void testModule2EquipmentManagement(AppContext ctx) {
        ctx.authService().login("vikram", "pass123", Role.LAB_FACULTY);

        Equipment added = ctx.equipmentService().addEquipment(
                "Michelson Interferometer Kit", EquipmentCategory.PHYSICS_APPARATUS, "LAB-001",
                5, EquipmentCondition.EXCELLENT, "Thorlabs", "Precision beam-splitter interferometer",
                "He-Ne 632.8nm", "Beam Splitter, Compensator Plate, Micrometer Mirror", true);
        assertTrue(added.getId().startsWith("EQ-PHY-"), "Unique ID should have category prefix EQ-PHY-");
        assertTrue(added instanceof ApparatusKit, "Polymorphic subclass ApparatusKit should be created");

        ctx.equipmentService().updateEquipment(added.getId(), "Michelson Interferometer Pro", "LAB-001",
                6, EquipmentCondition.GOOD, "Thorlabs", "Updated desc",
                "He-Ne 632.8nm", "Beam Splitter, Compensator, Precision Mirror", true);
        assertEquals(6, ctx.equipmentService().getEquipmentById(added.getId()).getTotalQuantity(),
                "Updated total quantity should be 6");

        List<Equipment> filtered = ctx.equipmentService().searchAndFilter(
                "Michelson", EquipmentCategory.PHYSICS_APPARATUS, "LAB-001", EquipmentStatus.AVAILABLE, EquipmentCondition.GOOD);
        assertEquals(1, filtered.size(), "Search and filter should locate updated Michelson kit");

        ctx.equipmentService().toggleMaintenanceStatus(added.getId());
        assertEquals(EquipmentStatus.UNDER_MAINTENANCE,
                ctx.equipmentService().getEquipmentById(added.getId()).getStatus(),
                "Status should toggle to UNDER_MAINTENANCE");
        ctx.equipmentService().toggleMaintenanceStatus(added.getId());
        assertEquals(EquipmentStatus.AVAILABLE,
                ctx.equipmentService().getEquipmentById(added.getId()).getStatus(),
                "Status should toggle back to AVAILABLE");

        ctx.equipmentService().assignEquipmentToLab(added.getId(), "LAB-004");
        assertEquals("LAB-004", ctx.equipmentService().getEquipmentById(added.getId()).getLaboratoryId(),
                "Equipment should be reassigned to LAB-004");

        // Verify Lab Components Directory & sub-component extraction
        List<Equipment> lab1Eq = ctx.equipmentService().getComponentsInLab("LAB-001");
        assertTrue(lab1Eq.size() >= 3, "LAB-001 should list at least 3 equipment items");
        var dirBySubPart = ctx.equipmentService().getLabComponentDirectory("LAB-001", "Double Slits");
        assertTrue(dirBySubPart.size() == 1 && dirBySubPart.get(0).equipment().getId().equals("EQ-PHY-0001"),
                "Searching lab directory by sub-component 'Double Slits' should locate Optical Bench & Laser Diffraction Kit");
        assertTrue(dirBySubPart.get(0).subComponents().contains("Vernier Carrier"),
                "Extracted sub-components for Optical Bench kit should include Vernier Carrier");

        ctx.equipmentService().removeEquipment(added.getId());
        assertThrows(EntityNotFoundException.class,
                () -> ctx.equipmentService().getEquipmentById(added.getId()),
                "Removed equipment should no longer exist");
        passed += 11;
    }

    private static void testModule3And4SessionsAndLendingLifecycle(AppContext ctx) {
        ctx.authService().login("rajeshwari", "pass123", Role.TEACHER);
        LabSession session = ctx.sessionService().createSession(
                "LAB-001", "PH401", "Optics Lab", "Polarization & Malus Law",
                "Verify Malus's law using laser & polarizer bench.", LocalDate.now(),
                LocalTime.of(14, 0), LocalTime.of(16, 0));
        createdTestSessionId = session.getId();
        assertEquals(SessionStatus.PLANNED, session.getStatus(), "New session starts PLANNED");

        int beforeAvail = ctx.equipmentService().getEquipmentById("EQ-PHY-0001").getAvailableQuantity();
        EquipmentRequest req = ctx.lendingService().requestEquipment(session.getId(), "EQ-PHY-0001", 2, "For optics bench");
        assertEquals(RequestStatus.PENDING, req.getStatus(), "New request starts PENDING");
        assertTrue(ctx.sessionService().getSessionById(session.getId()).getLinkedRequestIds().contains(req.getId()),
                "Request should be linked to session");

        // Deepika (LAB-002/LAB-003 only) cannot approve LAB-001 request
        ctx.authService().login("deepika", "pass123", Role.LAB_FACULTY);
        assertThrows(UnauthorizedAccessException.class,
                () -> ctx.lendingService().approveRequest(req.getId(), "Trying cross-lab"),
                "Deepika must not approve LAB-001 request");

        // Vikram (LAB-001) approves & checks out
        ctx.authService().login("vikram", "pass123", Role.LAB_FACULTY);
        ctx.lendingService().approveRequest(req.getId(), "Approved for Optics demo");
        ctx.lendingService().recordCheckout(req.getId());
        assertEquals(beforeAvail - 2, ctx.equipmentService().getEquipmentById("EQ-PHY-0001").getAvailableQuantity(),
                "Checkout must decrement available quantity");

        // Teacher records return date/time & completes session
        ctx.authService().login("rajeshwari", "pass123", Role.TEACHER);
        ctx.lendingService().recordReturn(req.getId(), LocalDateTime.now().plusMinutes(5), "Returned after optics check");
        assertEquals(RequestStatus.RETURNED, ctx.lendingService().getRequestById(req.getId()).getStatus(),
                "Status should be RETURNED");

        ctx.sessionService().markSessionCompleted(session.getId(), "Students plotted cosine-squared intensity curve.");
        assertEquals(SessionStatus.COMPLETED, ctx.sessionService().getSessionById(session.getId()).getStatus(),
                "Session should be COMPLETED");

        // Lab Faculty verifies returned equipment (with 1 damaged unit)
        ctx.authService().login("vikram", "pass123", Role.LAB_FACULTY);
        assertThrows(ValidationException.class,
                () -> ctx.lendingService().verifyReturnedEquipment(req.getId(), EquipmentCondition.EXCELLENT, 1, "Invalid cond"),
                "Cannot mark condition EXCELLENT when damaged count > 0");
        ctx.lendingService().verifyReturnedEquipment(req.getId(), EquipmentCondition.FAIR, 1, "1 slit mount cracked");
        Equipment afterVerify = ctx.equipmentService().getEquipmentById("EQ-PHY-0001");
        assertEquals(beforeAvail - 1, afterVerify.getAvailableQuantity(),
                "1 usable unit returned to available stock, 1 damaged unit withheld");
        assertEquals(1, afterVerify.getDamagedQuantity(), "Damaged quantity should increment by 1");
        assertTrue(ctx.lendingService().getTransactionHistoryForCurrentUser().size() >= 5,
                "Complete transaction history should record lifecycle events");
        passed += 12;
    }

    private static void testLiveSessionRoomCounterAndParticipants(AppContext ctx) {
        // Teacher starts a live session room
        ctx.authService().login("rajeshwari", "pass123", Role.TEACHER);
        LabSession live = ctx.sessionService().createSession(
                "LAB-001", "PH410", "Spectroscopy Lab", "Prism Refractive Index Live Demo",
                "Measure mercury spectral lines using Vernier Spectrometer.", LocalDate.now(),
                LocalTime.of(16, 0), LocalTime.of(18, 0));
        ctx.sessionService().startLiveSession(live.getId());
        assertEquals(SessionStatus.ACTIVE, ctx.sessionService().getSessionById(live.getId()).getStatus(),
                "Live session must become ACTIVE");

        // Register & add a new co-teacher and a new lab assistant right inside the live session
        Teacher coTeacher = ctx.authService().registerTeacher(
                "meera", "pass123", "Prof. Meera Iyer", "meera@college.edu", "Physics", "9876500111",
                "EMP-109", List.of("Laser Spectroscopy"));
        ctx.sessionService().addTeacherToSession(live.getId(), coTeacher.getId());

        LabFaculty newAssistant = ctx.authService().registerLabAssistant(
                "arjun", "pass123", "Mr. Arjun Verma", "arjun@college.edu", "Physics", "9876500222",
                "Junior Lab Assistant", Set.of("LAB-001"));
        ctx.sessionService().addAssistantToSession(live.getId(), newAssistant.getId());

        LabSession refreshed = ctx.sessionService().getSessionById(live.getId());
        assertTrue(refreshed.getParticipantTeacherIds().contains(coTeacher.getId()),
                "Co-teacher should be added to live session");
        assertTrue(refreshed.getAssignedAssistantIds().contains(newAssistant.getId()),
                "Lab assistant should be added to live session");

        // Co-teacher enters the live room and lends 1 equipment at the counter and confirms
        ctx.authService().login("meera", "pass123", Role.TEACHER);
        int availBefore = ctx.equipmentService().getEquipmentById("EQ-MSI-0001").getAvailableQuantity();
        EquipmentRequest counterReq = ctx.lendingService().counterLendAndConfirm(
                live.getId(), "EQ-MSI-0001", 1, newAssistant.getId(), "Counter issue in live room");
        assertEquals(RequestStatus.CHECKED_OUT, counterReq.getStatus(),
                "Counter lend & confirm must immediately check out equipment");
        assertEquals(availBefore - 1, ctx.equipmentService().getEquipmentById("EQ-MSI-0001").getAvailableQuantity(),
                "Counter checkout must decrement stock by 1");

        // Return & verify at the counter
        ctx.lendingService().recordReturn(counterReq.getId(), LocalDateTime.now().plusMinutes(5), "Returned to counter");
        ctx.authService().login("arjun", "pass123", Role.LAB_FACULTY);
        ctx.lendingService().verifyReturnedEquipment(counterReq.getId(), EquipmentCondition.EXCELLENT, 0, "Verified intact");
        assertEquals(availBefore, ctx.equipmentService().getEquipmentById("EQ-MSI-0001").getAvailableQuantity(),
                "Stock must restore after return verification");

        // Complete live session directly even without recorded activities
        ctx.authService().login("rajeshwari", "pass123", Role.TEACHER);
        ctx.sessionService().markSessionCompleted(live.getId(), "  ");
        assertEquals(SessionStatus.COMPLETED, ctx.sessionService().getSessionById(live.getId()).getStatus(),
                "Live session should end directly without requiring activities");
        passed += 8;
    }

    private static void testModule5SessionReportingLockAndPdf(AppContext ctx, Path exportDir) throws Exception {
        ctx.authService().login("rajeshwari", "pass123", Role.TEACHER);
        LabSession targetSession = ctx.sessionService().getSessionById(createdTestSessionId);

        SessionReport rep = ctx.reportService().generateOrGetReportForSession(targetSession.getId());
        assertTrue(rep.getAutoSessionSummary().contains(targetSession.getExperimentTitle()),
                "Report must auto-include session info");
        assertTrue(rep.getAutoEquipmentSummary().contains("Optical Bench & Laser Diffraction Kit"),
                "Report must auto-include linked equipment info");

        ctx.reportService().updateReportContent(rep.getId(), "Polarization angle curve verified.", "Good batch.", null);
        assertThrows(ValidationException.class,
                () -> ctx.reportService().addDamageEntry(rep.getId(), "EQ-PHY-0001", 1, "DAMAGED", "  "),
                "Damage entry must require a description");
        ctx.reportService().addDamageEntry(rep.getId(), "EQ-PHY-0001", 1, "DAMAGED", "Slit mount alignment screw cracked");
        ctx.reportService().submitReport(rep.getId());
        assertEquals(ReportStatus.SUBMITTED, ctx.reportService().getReportById(rep.getId()).getStatus(),
                "Report should be SUBMITTED");

        ctx.authService().login("vikram", "pass123", Role.LAB_FACULTY);
        ctx.reportService().requestCorrections(rep.getId(), "Include batch student count.");
        assertEquals(ReportStatus.CORRECTIONS_REQUESTED, ctx.reportService().getReportById(rep.getId()).getStatus(),
                "Status should be CORRECTIONS_REQUESTED");

        ctx.authService().login("rajeshwari", "pass123", Role.TEACHER);
        ctx.reportService().updateReportContent(rep.getId(), "Malus law verified for 28 students.", "Good batch.", null);
        // Directly lock report without submitting for review first
        ctx.reportService().approveAndLockReport(rep.getId(), "Locked directly by teacher.");
        SessionReport locked = ctx.reportService().getReportById(rep.getId());
        assertTrue(locked.isLocked() && locked.getStatus() == ReportStatus.APPROVED_LOCKED,
                "Report must lock directly without SUBMITTED intermediate step");

        ctx.authService().login("rajeshwari", "pass123", Role.TEACHER);
        assertThrows(ReportLockedException.class,
                () -> ctx.reportService().updateReportContent(rep.getId(), "Tamper", "Tamper", null),
                "Locked report must block further edits");

        Path pdfOut = exportDir.resolve(rep.getId() + ".pdf");
        ctx.pdfExporter().exportSessionReport(locked, pdfOut);
        assertTrue(Files.exists(pdfOut) && Files.size(pdfOut) > 500, "Session report PDF should be written");
        String header = new String(Files.readAllBytes(pdfOut)).substring(0, 8);
        assertTrue(header.startsWith("%PDF-1.4"), "Exported file must have valid PDF 1.4 header");

        Path archPdfOut = exportDir.resolve("CampusLab_Architecture.pdf");
        ctx.pdfExporter().exportArchitectureGuide(archPdfOut);
        assertTrue(Files.exists(archPdfOut) && Files.size(archPdfOut) > 1500, "Architecture PDF should be written");
        String archHeader = new String(Files.readAllBytes(archPdfOut)).substring(0, 8);
        assertTrue(archHeader.startsWith("%PDF-1.4"), "Architecture PDF must have valid PDF 1.4 header");
        passed += 12;
    }

    private static void testModule6AnalyticsAndConsolidatedExports(AppContext ctx, Path exportDir) throws Exception {
        AnalyticsSummary full = ctx.analyticsService().generateAnalytics(null, null, null);
        assertTrue(full.totalSessions() >= 5, "Should include all sessions");
        assertTrue(full.completedSessions() >= 4, "Should count completed sessions");
        assertTrue(!full.sessionsByTeacher().isEmpty(), "Should compute teacher breakdown");
        assertTrue(!full.sessionsByLaboratory().isEmpty(), "Should compute lab breakdown");
        assertTrue(!full.monthlySessionCounts().isEmpty(), "Should compute monthly breakdown");
        assertTrue(!full.semesterSessionCounts().isEmpty(), "Should compute semester breakdown");
        assertTrue(!full.damagedEquipmentStats().isEmpty(), "Should compute damaged equipment stats");

        AnalyticsSummary filtered = ctx.analyticsService().generateAnalytics(
                LocalDate.now().minusDays(30), LocalDate.now(), "USR-T01");
        assertEquals(1, filtered.sessionsByTeacher().size(), "Teacher filter should isolate Dr. Rajeshwari Nair");

        Path pdfOut = exportDir.resolve("Consolidated_Analytics.pdf");
        Path csvOut = exportDir.resolve("Consolidated_Analytics.csv");
        Path invPdfOut = exportDir.resolve("Campus_Inventory_Report.pdf");
        ctx.pdfExporter().exportConsolidatedAnalytics(full, pdfOut);
        ctx.csvExporter().exportConsolidatedAnalytics(full, csvOut);
        ctx.pdfExporter().exportInventoryReport(ctx.equipmentService().getAllEquipment(), invPdfOut);
        assertTrue(Files.exists(pdfOut) && Files.size(pdfOut) > 800, "Consolidated PDF should be generated");
        assertTrue(Files.exists(csvOut) && Files.readString(csvOut).contains("TEACHER_SESSIONS"),
                "Consolidated CSV should contain analytics sections");
        assertTrue(Files.exists(invPdfOut) && Files.size(invPdfOut) > 800, "Inventory PDF should be generated");
        String invHeader = new String(Files.readAllBytes(invPdfOut)).substring(0, 8);
        assertTrue(invHeader.startsWith("%PDF-1.4"), "Inventory PDF must have valid PDF 1.4 header");
        passed += 12;
    }

    private static void testEdgeCasesAndValidation(AppContext ctx) {
        // Duplicate username, invalid username, and blank password validation
        ctx.authService().login("rajeshwari", "pass123", Role.TEACHER);
        assertThrows(ValidationException.class,
                () -> ctx.authService().registerTeacher("rajeshwari", "pass123", "Dup", "d@c.edu", "Physics", "9876543210", "EMP-X", List.of("Optics")),
                "Duplicate username registration must fail");
        assertThrows(ValidationException.class,
                () -> ctx.authService().registerTeacher("bad user!", "pass123", "Bad User", "b@c.edu", "Physics", "9876543210", "EMP-Z", List.of("Optics")),
                "Invalid username characters must fail");
        assertThrows(ValidationException.class,
                () -> ctx.authService().registerTeacher("newuser99", "", "Blank Pwd", "b@c.edu", "Physics", "9876543210", "EMP-Y", List.of("Optics")),
                "Blank password registration must fail");

        // Past session date must fail
        assertThrows(ValidationException.class,
                () -> ctx.sessionService().createSession("LAB-001", "PH499", "Edge Lab", "Past Check",
                        "Cannot plan in past.", LocalDate.now().minusDays(1), LocalTime.of(9, 0), LocalTime.of(11, 0)),
                "Past session date must fail");

        // Insufficient stock request must throw InsufficientEquipmentException
        LabSession ses = ctx.sessionService().createSession(
                "LAB-001", "PH499", "Edge Test Lab", "Stock Limit Check",
                "Verify insufficient stock validation.", LocalDate.now(),
                LocalTime.of(9, 0), LocalTime.of(11, 0));
        assertThrows(InsufficientEquipmentException.class,
                () -> ctx.lendingService().requestEquipment(ses.getId(), "EQ-PHY-0001", 9999, "Too many"),
                "Requesting more than available stock must fail");

        // Cannot record return before checkout
        EquipmentRequest pendingReq = ctx.lendingService().requestEquipment(ses.getId(), "EQ-PHY-0001", 1, "Valid 1 unit");
        assertThrows(ValidationException.class,
                () -> ctx.lendingService().recordReturn(pendingReq.getId(), LocalDateTime.now(), "Early return"),
                "Cannot return an un-checked-out request");

        // Lab Faculty cannot verify with damagedCount > requestedQuantity, cannot double-approve, and cannot return before checkout
        ctx.authService().login("vikram", "pass123", Role.LAB_FACULTY);
        assertThrows(ValidationException.class,
                () -> ctx.equipmentService().addEquipment("Zero Qty Item", EquipmentCategory.LAB_SENSOR_LOGGER,
                        "LAB-001", 0, EquipmentCondition.GOOD, "PASCO", "Zero", "Spec", "", false),
                "Creating equipment with zero quantity must fail");
        assertThrows(ValidationException.class,
                () -> ctx.equipmentService().getEquipmentById("EQ-PHY-0001").setTotalQuantity(0),
                "Cannot reduce total quantity below damaged/unavailable units");

        ctx.lendingService().approveRequest(pendingReq.getId(), "Approved");
        assertThrows(ValidationException.class,
                () -> ctx.equipmentService().assignEquipmentToLab("EQ-PHY-0001", "LAB-001"),
                "Cannot assign equipment to the same lab");
        assertThrows(ValidationException.class,
                () -> ctx.equipmentService().assignEquipmentToLab("EQ-PHY-0001", "LAB-004"),
                "Cannot reassign equipment with active lending request");
        assertThrows(ValidationException.class,
                () -> ctx.equipmentService().updateCondition("EQ-PHY-0001", EquipmentCondition.EXCELLENT),
                "Cannot mark equipment Excellent while damaged units remain");
        assertThrows(ValidationException.class,
                () -> ctx.lendingService().approveRequest(pendingReq.getId(), "Double approve"),
                "Cannot approve an already approved request");
        ctx.lendingService().recordCheckout(pendingReq.getId());

        ctx.authService().login("rajeshwari", "pass123", Role.TEACHER);
        assertThrows(ValidationException.class,
                () -> ctx.lendingService().recordReturn(pendingReq.getId(), LocalDateTime.now().minusHours(2), "Backdated return"),
                "Return timestamp before checkout time must fail");
        ctx.lendingService().recordReturn(pendingReq.getId(), LocalDateTime.now().plusMinutes(5), "Returned");

        ctx.authService().login("vikram", "pass123", Role.LAB_FACULTY);
        assertThrows(ValidationException.class,
                () -> ctx.lendingService().verifyReturnedEquipment(pendingReq.getId(), EquipmentCondition.FAIR, 5, "Too many damaged"),
                "Damaged count exceeding requested quantity must fail");
        ctx.lendingService().verifyReturnedEquipment(pendingReq.getId(), EquipmentCondition.GOOD, 0, "Verified");

        // Analytics future date range returns zero sessions
        AnalyticsSummary emptyRange = ctx.analyticsService().generateAnalytics(
                LocalDate.now().plusYears(10), LocalDate.now().plusYears(11), null);
        assertEquals(0, emptyRange.totalSessions(), "Future date filter should yield 0 sessions");

        // Completed session cannot revert back to PLANNED
        ctx.authService().login("rajeshwari", "pass123", Role.TEACHER);
        assertThrows(ValidationException.class,
                () -> ctx.sessionService().updateSessionActivitiesAndStatus(createdTestSessionId, SessionStatus.PLANNED, "Revert check"),
                "Completed session cannot change back to PLANNED");
        passed += 17;
    }

    private static void testPersistenceAcrossRestart(Path dataDir) {
        AppContext reloaded = new AppContext(dataDir);
        assertTrue(reloaded.authService().getAllUsers().size() == 9, "Reloaded DataStore should keep 7 seeded + 2 newly added users");
        assertTrue(reloaded.sessionService().getAllSessions().size() >= 11, "Reloaded DataStore should persist sessions");
        assertTrue(reloaded.dataStore().reports().count() >= 6, "Reloaded DataStore should persist reports");
        passed += 3;
    }

    private static void testThemeColorContrastAndPalette() {
        // Verify 4-tier dark surface elevation colors are distinct
        assertTrue(!Theme.BG_APP.equals(Theme.BG_HEADER), "BG_APP and BG_HEADER must differ for surface separation");
        assertTrue(!Theme.BG_HEADER.equals(Theme.BG_CARD), "BG_HEADER and BG_CARD must differ");
        assertTrue(!Theme.BG_CARD.equals(Theme.BG_SUBTLE), "BG_CARD and BG_SUBTLE must differ");
        assertTrue(!Theme.BG_APP.equals(Theme.BG_CARD), "BG_APP and BG_CARD must differ");

        // Verify WCAG contrast ratio >= 4.5 for main text and semantic pills
        assertTrue(contrastRatio(Theme.TEXT_MAIN, Theme.BG_CARD) >= 10.0, "Main text on card must have high contrast");
        assertTrue(contrastRatio(Theme.TEXT_MUTED, Theme.BG_CARD) >= 4.5, "Muted text on card must meet WCAG AA");
        assertTrue(contrastRatio(Theme.PILL_GREEN_FG, Theme.PILL_GREEN_BG) >= 4.5, "Green pill contrast >= 4.5");
        assertTrue(contrastRatio(Theme.PILL_TEAL_FG, Theme.PILL_TEAL_BG) >= 4.5, "Teal pill contrast >= 4.5");
        assertTrue(contrastRatio(Theme.PILL_AMBER_FG, Theme.PILL_AMBER_BG) >= 4.5, "Amber pill contrast >= 4.5");
        assertTrue(contrastRatio(Theme.PILL_RED_FG, Theme.PILL_RED_BG) >= 4.5, "Red pill contrast >= 4.5");
        assertTrue(contrastRatio(Theme.PILL_BLUE_FG, Theme.PILL_BLUE_BG) >= 4.5, "Blue pill contrast >= 4.5");
        passed += 11;
    }

    private static void testUiPanelsLayoutAndNoOverlap(AppContext ctx) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Theme.applyLookAndFeel();
            ctx.authService().login("vikram", "pass123", Role.LAB_FACULTY);

            int[][] sizes = {{1040, 680}, {1340, 840}};
            for (int[] sz : sizes) {
                int w = sz[0];
                int h = sz[1];

                // Test each panel directly at constrained width/height
                List<JPanel> panels = List.of(
                        new DashboardHomePanel(ctx, s -> {}, (c, id) -> {}),
                        new SessionPanel(ctx, (c, id) -> {}),
                        new LiveSessionRoomPanel(ctx, s -> {}),
                        new EquipmentPanel(ctx),
                        new LendingPanel(ctx),
                        new SessionReportPanel(ctx),
                        new AnalyticsPanel(ctx),
                        new SqlConsolePanel(ctx),
                        new HelpPanel(ctx, s -> {}),
                        new ProfilePanel(ctx)
                );

                for (JPanel p : panels) {
                    p.setSize(w - 192, h - 58);
                    layoutRecursively(p);
                    paintOffscreen(p);
                    assertNoSiblingOverlap(p, p.getClass().getSimpleName() + "@" + w + "x" + h);
                }

                // Verify EquipmentPanel "Components in Lab" mode renders without overlap at both sizes
                EquipmentPanel epLabMode = new EquipmentPanel(ctx);
                epLabMode.setLabViewActive(true);
                epLabMode.setSize(w - 192, h - 58);
                layoutRecursively(epLabMode);
                paintOffscreen(epLabMode);
                assertNoSiblingOverlap(epLabMode, "EquipmentPanel(LabComponentsMode)@" + w + "x" + h);

                // Verify ProfilePanel Save button is not truncated
                ProfilePanel pp = new ProfilePanel(ctx);
                pp.setSize(w - 192, h - 58);
                layoutRecursively(pp);
                JButton saveBtn = findButtonByText(pp, "Save Profile Changes");
                assertTrue(saveBtn != null && saveBtn.getWidth() >= saveBtn.getPreferredSize().width - 2,
                        "Profile Save button must not truncate at " + w + "x" + h);

                // Verify EquipmentPanel table keeps generous height >= 280px even at 1040x680,
                // and has no red Apply button or Category label
                EquipmentPanel epCheck = (EquipmentPanel) panels.get(3);
                assertTrue(findButtonByText(epCheck, "Apply") == null,
                        "EquipmentPanel must not have an Apply filter button");
                assertTrue(!containsLabelWithText(epCheck, "Category:"),
                        "EquipmentPanel must not show Category filter");
                SessionReportPanel rpCheck = (SessionReportPanel) panels.get(5);
                assertTrue(findButtonByText(rpCheck, "Submit for Review") == null,
                        "SessionReportPanel must not have Submit for Review button");
                assertTrue(findButtonByText(rpCheck, "Lock Report") != null,
                        "SessionReportPanel must expose Lock Report button");
                LiveSessionRoomPanel lrCheck = (LiveSessionRoomPanel) panels.get(2);
                assertTrue(findButtonByText(lrCheck, "Confirm Pending") == null,
                        "LiveSessionRoomPanel must not have Confirm Pending button");
                JTable eqTable = findFirstTable(epCheck);
                assertTrue(eqTable != null && eqTable.getParent() != null && eqTable.getParent().getHeight() >= 260,
                        "EquipmentPanel inventory table must not collapse vertically at " + w + "x" + h);

                // Verify SessionPanel is always in Cards view (no Table/Cards view switcher)
                SessionPanel spCheck = (SessionPanel) panels.get(1);
                assertTrue(findButtonByText(spCheck, "Table") == null,
                        "SessionPanel must not have Table view button");
                assertTrue(findButtonByText(spCheck, "Cards") == null,
                        "SessionPanel must not have Cards view button");

                // Verify SqlConsolePanel executes read-only queries & blocks writes
                SqlConsolePanel sqlCheck = (SqlConsolePanel) panels.get(7);
                assertEquals(7, sqlCheck.executeQueryText("SHOW TABLES").rows().size(),
                        "SQL Console SHOW TABLES must list 7 repositories");
                assertEquals(5, sqlCheck.executeQueryText("SELECT id, code FROM laboratories WHERE department = 'Physics'").rows().size(),
                        "SQL Console must return 5 Physics labs");
                assertEquals(2, sqlCheck.executeQueryText("SELECT id AS lab_id, code FROM laboratories WHERE department = 'Chemistry' ORDER BY code DESC LIMIT 2").rows().size(),
                        "SQL Console must support AS alias, WHERE, ORDER BY DESC, LIMIT");
                assertEquals(1, sqlCheck.executeQueryText("SELECT COUNT(*) FROM sessions").rows().size(),
                        "SQL Console must support COUNT(*)");
                assertTrue(sqlCheck.executeQueryText("DESCRIBE equipment").rows().size() >= 8,
                        "SQL Console DESCRIBE must list columns");
                assertTrue(sqlCheck.executeQueryText("DELETE FROM equipment").error() != null,
                        "SQL Console must block DELETE");
                assertTrue(sqlCheck.executeQueryText("INSERT INTO laboratories VALUES (1)").error() != null,
                        "SQL Console must block INSERT");
                assertTrue(sqlCheck.executeQueryText("SELECT * FROM equipment; DROP TABLE users").error() != null,
                        "SQL Console must block multi-statement chaining");

                // Test collapsible sections open cleanly without overlap
                JButton filtersToggle = findButtonByText(epCheck, "Filters (+)");
                assertTrue(filtersToggle != null, "EquipmentPanel must expose Filters toggle");
                filtersToggle.doClick();
                layoutRecursively(epCheck);
                paintOffscreen(epCheck);
                assertNoSiblingOverlap(epCheck, "EquipmentPanel(FiltersOpen)@" + w + "x" + h);

                JButton dmgToggle = findButtonByText(rpCheck, "Damage Log (+)");
                assertTrue(dmgToggle != null, "SessionReportPanel must expose Damage Log toggle");
                dmgToggle.doClick();
                layoutRecursively(rpCheck);
                paintOffscreen(rpCheck);
                assertNoSiblingOverlap(rpCheck, "SessionReportPanel(DamageOpen)@" + w + "x" + h);

                JButton inspToggle = findButtonByText(spCheck, "+ Selected Session Inspector");
                assertTrue(inspToggle != null, "SessionPanel must expose collapsible inspector toggle");
                inspToggle.doClick();
                layoutRecursively(spCheck);
                paintOffscreen(spCheck);
                assertNoSiblingOverlap(spCheck, "SessionPanel(InspectorOpen)@" + w + "x" + h);

                // Verify Chemistry teacher EquipmentPanel scopes only to Chemistry labs & searches cleanly
                ctx.authService().login("karthik", "pass123", Role.TEACHER);
                EquipmentPanel chemEp = new EquipmentPanel(ctx);
                chemEp.setSize(w - 192, h - 58);
                layoutRecursively(chemEp);
                chemEp.applyQuickSearch("Titration");
                assertTrue(findFirstTable(chemEp).getRowCount() >= 1,
                        "Chemistry teacher quick search must locate Chemistry titration equipment");
                chemEp.applyQuickSearch("");
                ctx.authService().login("vikram", "pass123", Role.LAB_FACULTY);

                LiveSessionRoomPanel lrActive = new LiveSessionRoomPanel(ctx, s -> {});
                ctx.authService().login("rajeshwari", "pass123", Role.TEACHER);
                lrActive.openSession("SES-0003");
                lrActive.setSize(w - 192, h - 58);
                layoutRecursively(lrActive);
                paintOffscreen(lrActive);
                assertNoSiblingOverlap(lrActive, "LiveSessionRoomPanel(Active)@" + w + "x" + h);
                ctx.authService().login("vikram", "pass123", Role.LAB_FACULTY);

                List<JPanel> scrollTargets = new ArrayList<>(panels);
                scrollTargets.add(lrActive);
                for (JPanel p : scrollTargets) {
                    List<JTable> tables = findAllTables(p);
                    for (JTable tbl : tables) {
                        assertTrue(tbl.getAutoResizeMode() == JTable.AUTO_RESIZE_OFF,
                                "All tables must use AUTO_RESIZE_OFF for sideways scrolling: " + p.getClass().getSimpleName());
                        JScrollPane sp = (JScrollPane) SwingUtilities.getAncestorOfClass(JScrollPane.class, tbl);
                        assertTrue(sp != null && sp.getHorizontalScrollBarPolicy() != ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER,
                                "Table scrollpane must allow horizontal scrolling in " + p.getClass().getSimpleName());
                        verifyRepeatedTableScrolling(sp, tbl, p.getClass().getSimpleName() + "@" + w + "x" + h);
                    }
                }
                // Verify Inventory table column width fits full names & specs without truncation
                assertTrue(eqTable.getColumnModel().getColumn(1).getPreferredWidth() >= 220,
                        "Equipment name/specs column must expand to show full names and specs");

                // Verify InteractiveChartsPanel has no Collapse button, stacks cleanly, and scopes to current account
                InteractiveChartsPanel charts = new InteractiveChartsPanel(ctx);
                charts.setSize(w - 230, 710);
                layoutRecursively(charts);
                paintOffscreen(charts);
                assertTrue(findButtonByText(charts, "Collapse") == null,
                        "InteractiveChartsPanel must not have a Collapse button at " + w + "x" + h);
                assertTrue(findButtonByText(charts, "Expand Charts") == null,
                        "InteractiveChartsPanel must not have an Expand button at " + w + "x" + h);
                assertTrue(findButtonByText(charts, "Refresh") != null,
                        "InteractiveChartsPanel must expose a Refresh button");
                assertNoSiblingOverlap(charts, "InteractiveChartsPanel(Stacked)@" + w + "x" + h);
            }

            // Verify charts update their scoped text when switching accounts
            ctx.authService().login("rajeshwari", "pass123", Role.TEACHER);
            InteractiveChartsPanel teacherCharts = new InteractiveChartsPanel(ctx);
            teacherCharts.refreshCharts();
            assertTrue(containsLabelWithText(teacherCharts, "Dr. Rajeshwari Nair"),
                    "Charts must display logged-in teacher scope badge");
            ctx.authService().login("arjun", "pass123", Role.LAB_FACULTY);
            InteractiveChartsPanel facultyCharts = new InteractiveChartsPanel(ctx);
            facultyCharts.refreshCharts();
            assertTrue(containsLabelWithText(facultyCharts, "Arjun Verma"),
                    "Charts must update scope badge to logged-in lab faculty");

            if (!GraphicsEnvironment.isHeadless()) {
                User vikram = ctx.authService().login("vikram", "pass123", Role.LAB_FACULTY);
                MainFrame mf = new MainFrame(ctx, vikram);
                mf.setSize(1040, 680);
                mf.addNotify();
                mf.validate();
                layoutRecursively(mf.getContentPane());
                JButton brandBtn = findButtonByText(mf.getContentPane(), "CampusLab");
                assertTrue(brandBtn != null && brandBtn.getHeight() >= 28 && brandBtn.getY() < 50,
                        "Top bar CampusLab logo button must stay aligned inside the 58px topBar");
                assertTrue(findButtonByText(mf.getContentPane(), "Search") == null,
                        "Top bar Search button must be removed");
                assertTrue(findButtonByText(mf.getContentPane(), "Help") == null,
                        "Top bar Help button must be removed");
                JButton hiddenProfileSignOut = findButtonByText(mf.getContentPane(), "Sign Out");
                assertTrue(hiddenProfileSignOut == null || !hiddenProfileSignOut.isShowing(),
                        "Sign Out button must not be visible before opening Profile page");
                JButton profileTopBtn = findButtonByText(mf.getContentPane(), "My Profile");
                assertTrue(profileTopBtn != null && profileTopBtn.getY() < 50,
                        "My Profile button must be in the top bar right corner");
                assertNoSiblingOverlap(mf.getContentPane(), "MainFrame@1040x680");

                for (String navLabel : List.of("Sessions", "Inventory", "Lending", "Reports", "Analytics", "SQL Console")) {
                    JButton navBtn = findButtonByText(mf.getContentPane(), navLabel);
                    assertTrue(navBtn != null, "Sidebar must include " + navLabel);
                    navBtn.doClick();
                    mf.validate();
                    layoutRecursively(mf.getContentPane());
                    assertNoSiblingOverlap(mf.getContentPane(), "MainFrame(" + navLabel + ")@1040x680");
                }
                profileTopBtn.doClick();
                mf.validate();
                layoutRecursively(mf.getContentPane());
                assertNoSiblingOverlap(mf.getContentPane(), "MainFrame(Profile)@1040x680");
                JButton profileSignOutBtn = findButtonByText(mf.getContentPane(), "Sign Out");
                assertTrue(profileSignOutBtn != null && profileSignOutBtn.isVisible(),
                        "Profile page must show Sign Out button");
                mf.dispose();

                for (String demoUser : List.of("rajeshwari", "karthik", "vikram", "deepika")) {
                    User u = ctx.authService().login(demoUser, "pass123");
                    MainFrame roleMf = new MainFrame(ctx, u);
                    roleMf.setSize(1040, 680);
                    roleMf.addNotify();
                    roleMf.validate();
                    layoutRecursively(roleMf.getContentPane());
                    assertNoSiblingOverlap(roleMf.getContentPane(), "MainFrame(" + demoUser + ")@1040x680");
                    for (String navLabel : List.of("Overview", "Sessions", "Live Room", "Inventory", "Lending", "Reports", "Analytics", "SQL Console")) {
                        JButton navBtn = findButtonByText(roleMf.getContentPane(), navLabel);
                        assertTrue(navBtn != null, "Sidebar must include " + navLabel + " for " + demoUser);
                        navBtn.doClick();
                        roleMf.validate();
                        layoutRecursively(roleMf.getContentPane());
                        assertNoSiblingOverlap(roleMf.getContentPane(), "MainFrame(" + demoUser + ":" + navLabel + ")@1040x680");
                    }
                    roleMf.dispose();
                }

                LoginFrame lf = new LoginFrame(ctx);
                lf.setSize(880, 580);
                lf.addNotify();
                lf.validate();
                layoutRecursively(lf.getContentPane());
                assertNoSiblingOverlap(lf.getContentPane(), "LoginFrame@880x580");
                lf.dispose();
            }
        });
        passed += 52;
    }

    private static void verifyRepeatedTableScrolling(JScrollPane sp, JTable tbl, String label) {
        JScrollBar hsb = sp.getHorizontalScrollBar();
        JScrollBar vsb = sp.getVerticalScrollBar();
        for (int round = 0; round < 5; round++) {
            int hMax = Math.max(0, hsb.getMaximum() - hsb.getVisibleAmount());
            if (hMax > 0) {
                hsb.setValue(hMax);
                assertTrue(hsb.getValue() > 0, "Horizontal scroll right failed in " + label + " round " + round);
                paintOffscreen(sp);
                hsb.setValue(hsb.getMinimum());
                assertEquals(hsb.getMinimum(), hsb.getValue(), "Horizontal scroll reset failed in " + label);

                MouseWheelEvent wheelRight = new MouseWheelEvent(
                        sp, MouseWheelEvent.MOUSE_WHEEL, System.currentTimeMillis(),
                        InputEvent.SHIFT_DOWN_MASK, 20, 20, 0, false,
                        MouseWheelEvent.WHEEL_UNIT_SCROLL, 1, 2);
                sp.dispatchEvent(wheelRight);
                assertTrue(hsb.getValue() > 0, "Shift+wheel sideways scroll failed in " + label);

                MouseWheelEvent wheelLeft = new MouseWheelEvent(
                        sp, MouseWheelEvent.MOUSE_WHEEL, System.currentTimeMillis(),
                        InputEvent.SHIFT_DOWN_MASK, 20, 20, 0, false,
                        MouseWheelEvent.WHEEL_UNIT_SCROLL, 1, -4);
                sp.dispatchEvent(wheelLeft);
                assertEquals(hsb.getMinimum(), hsb.getValue(), "Shift+wheel sideways scroll back failed in " + label);
            }
            int vMax = Math.max(0, vsb.getMaximum() - vsb.getVisibleAmount());
            if (vMax > 0) {
                vsb.setValue(vMax);
                assertTrue(vsb.getValue() > 0, "Vertical scroll down failed in " + label);
                paintOffscreen(sp);
                vsb.setValue(vsb.getMinimum());
            }
            hsb.setValue(hsb.getMinimum());
            int hBeforeVertWheel = hsb.getValue();
            MouseWheelEvent wheelVert = new MouseWheelEvent(
                    sp, MouseWheelEvent.MOUSE_WHEEL, System.currentTimeMillis(),
                    0, 20, 20, 0, false,
                    MouseWheelEvent.WHEEL_UNIT_SCROLL, 1, 2);
            sp.dispatchEvent(wheelVert);
            assertEquals(hBeforeVertWheel, hsb.getValue(),
                    "Vertical mouse wheel must NEVER scroll sideways in " + label);
        }
        paintOffscreen(tbl);
    }

    private static List<JTable> findAllTables(Container root) {
        List<JTable> list = new ArrayList<>();
        for (Component c : root.getComponents()) {
            if (c instanceof JTable t) {
                list.add(t);
            } else if (c instanceof Container sub) {
                list.addAll(findAllTables(sub));
            }
        }
        return list;
    }

    private static boolean containsLabelWithText(Container root, String needle) {
        for (Component c : root.getComponents()) {
            if (c instanceof JLabel lbl && lbl.getText() != null && lbl.getText().contains(needle)) {
                return true;
            }
            if (c instanceof Container sub && containsLabelWithText(sub, needle)) {
                return true;
            }
        }
        return false;
    }

    private static void layoutRecursively(Container c) {
        c.doLayout();
        for (Component child : c.getComponents()) {
            if (child instanceof Container sub) {
                layoutRecursively(sub);
            }
        }
    }

    private static void paintOffscreen(Component c) {
        BufferedImage img = new BufferedImage(Math.max(1, c.getWidth()), Math.max(1, c.getHeight()), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        c.paint(g2);
        g2.dispose();
    }

    private static void assertNoSiblingOverlap(Container parent, String contextName) {
        if (!parent.isVisible()) return;
        // JViewport / JLayeredPane / JTabbedPane children intentionally overlap or scroll; skip them
        if (parent instanceof JViewport || parent instanceof JLayeredPane || parent instanceof JTabbedPane
                || parent instanceof JScrollPane || parent instanceof JComboBox || parent instanceof JSpinner) {
            return;
        }
        List<Component> visible = new ArrayList<>();
        for (Component child : parent.getComponents()) {
            if (child.isVisible() && child.getWidth() > 0 && child.getHeight() > 0) {
                visible.add(child);
            }
        }
        for (int i = 0; i < visible.size(); i++) {
            Rectangle r1 = visible.get(i).getBounds();
            for (int j = i + 1; j < visible.size(); j++) {
                Rectangle r2 = visible.get(j).getBounds();
                if (r1.intersects(r2)) {
                    Rectangle inter = r1.intersection(r2);
                    if (inter.width > 1 && inter.height > 1) {
                        throw new AssertionError("UI overlap detected in " + contextName + " inside "
                                + parent.getClass().getSimpleName() + ": "
                                + visible.get(i).getClass().getSimpleName() + r1 + " overlaps "
                                + visible.get(j).getClass().getSimpleName() + r2);
                    }
                }
            }
        }
        for (Component child : visible) {
            if (child instanceof Container sub) {
                assertNoSiblingOverlap(sub, contextName);
            }
        }
    }

    private static JTable findFirstTable(Container root) {
        for (Component c : root.getComponents()) {
            if (c instanceof JTable t) {
                return t;
            }
            if (c instanceof Container sub) {
                JTable found = findFirstTable(sub);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static JButton findButtonByText(Container root, String text) {
        for (Component c : root.getComponents()) {
            if (c instanceof JButton b && text.equals(b.getText())) {
                return b;
            }
            if (c instanceof Container sub) {
                JButton found = findButtonByText(sub, text);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static double contrastRatio(Color fg, Color bg) {
        double l1 = relativeLuminance(fg);
        double l2 = relativeLuminance(bg);
        double hi = Math.max(l1, l2);
        double lo = Math.min(l1, l2);
        return (hi + 0.05) / (lo + 0.05);
    }

    private static double relativeLuminance(Color c) {
        double r = linearize(c.getRed() / 255.0);
        double g = linearize(c.getGreen() / 255.0);
        double b = linearize(c.getBlue() / 255.0);
        return 0.2126 * r + 0.7152 * g + 0.0722 * b;
    }

    private static double linearize(double channel) {
        return channel <= 0.03928 ? channel / 12.92 : Math.pow((channel + 0.055) / 1.055, 2.4);
    }

    private static void assertTrue(boolean condition, String msg) {
        if (!condition) {
            throw new AssertionError("Assertion failed: " + msg);
        }
    }

    private static void assertEquals(Object expected, Object actual, String msg) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError("Assertion failed (" + msg + "): expected <" + expected + "> but got <" + actual + ">");
        }
    }

    private static void assertThrows(Class<? extends Throwable> exClass, Runnable action, String msg) {
        try {
            action.run();
        } catch (Throwable t) {
            if (exClass.isInstance(t)) {
                return;
            }
            throw new AssertionError("Expected " + exClass.getSimpleName() + " (" + msg + ") but got " + t);
        }
        throw new AssertionError("Expected " + exClass.getSimpleName() + " (" + msg + ") but nothing was thrown");
    }
}
