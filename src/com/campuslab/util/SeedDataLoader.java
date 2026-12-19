package com.campuslab.util;

import com.campuslab.model.*;
import com.campuslab.repository.DataStore;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;

/**
 * Seeds Physics & Chemistry laboratories, teachers, lab assistants/faculty, equipment,
 * experimental & presentation sessions, lending records, and reports on first startup.
 */
public final class SeedDataLoader {
    private SeedDataLoader() {
    }

    public static void seedIfEmpty(DataStore ds) {
        if (ds.users().count() > 0) {
            return;
        }

        // 5 Physics Labs (Lab 1 - Lab 5) & 5 Chemistry Labs (Lab 1 - Lab 5)
        Laboratory lab1 = new Laboratory("LAB-001", "PHY-1", "Lab 1", "Physics", "Science Block A", 36);
        Laboratory lab2 = new Laboratory("LAB-002", "PHY-2", "Lab 2", "Physics", "Science Block A", 36);
        Laboratory lab3 = new Laboratory("LAB-003", "PHY-3", "Lab 3", "Physics", "Science Block A", 32);
        Laboratory lab4 = new Laboratory("LAB-004", "PHY-4", "Lab 4", "Physics", "Science Block A", 32);
        Laboratory lab5 = new Laboratory("LAB-005", "PHY-5", "Lab 5", "Physics", "Science Block A", 40);

        Laboratory lab6 = new Laboratory("LAB-006", "CHM-1", "Lab 1", "Chemistry", "Science Block B", 36);
        Laboratory lab7 = new Laboratory("LAB-007", "CHM-2", "Lab 2", "Chemistry", "Science Block B", 32);
        Laboratory lab8 = new Laboratory("LAB-008", "CHM-3", "Lab 3", "Chemistry", "Science Block B", 32);
        Laboratory lab9 = new Laboratory("LAB-009", "CHM-4", "Lab 4", "Chemistry", "Science Block B", 30);
        Laboratory lab10 = new Laboratory("LAB-010", "CHM-5", "Lab 5", "Chemistry", "Science Block B", 30);

        ds.laboratories().save(lab1);
        ds.laboratories().save(lab2);
        ds.laboratories().save(lab3);
        ds.laboratories().save(lab4);
        ds.laboratories().save(lab5);
        ds.laboratories().save(lab6);
        ds.laboratories().save(lab7);
        ds.laboratories().save(lab8);
        ds.laboratories().save(lab9);
        ds.laboratories().save(lab10);

        // Single-Branch Teachers (Physics OR Chemistry) & Lab Faculty
        Teacher t1 = new Teacher("USR-T01", "rajeshwari", "pass123", "Dr. Rajeshwari Nair",
                "rajeshwari.nair@college.edu", "Physics", "9876543210", "EMP-101",
                List.of("Optics & Laser Physics", "Wave Optics"));
        Teacher t2 = new Teacher("USR-T02", "karthik", "pass123", "Prof. Karthik Subramanian",
                "karthik.s@college.edu", "Chemistry", "9876543211", "EMP-102",
                List.of("Analytical Chemistry", "Volumetric & Potentiometric Titration"));
        Teacher t3 = new Teacher("USR-T03", "ananya", "pass123", "Dr. Ananya Deshmukh",
                "ananya.d@college.edu", "Chemistry", "9876543214", "EMP-103",
                List.of("Inorganic Salt Analysis", "Organic Synthesis"));
        Teacher t4 = new Teacher("USR-T04", "rohan", "pass123", "Dr. Rohan Kulkarni",
                "rohan.k@college.edu", "Physics", "9876543216", "EMP-104",
                List.of("Mechanics", "Thermodynamics"));

        LabFaculty f1 = new LabFaculty("USR-F01", "vikram", "pass123", "Mr. Vikram Kulkarni",
                "vikram.k@college.edu", "Physics", "9876543212", "Senior Physics Lab Faculty",
                Set.of("LAB-001", "LAB-002", "LAB-003", "LAB-004", "LAB-005"));
        LabFaculty f2 = new LabFaculty("USR-F02", "deepika", "pass123", "Ms. Deepika Menon",
                "deepika.m@college.edu", "Chemistry", "9876543213", "Senior Chemistry Lab Faculty",
                Set.of("LAB-006", "LAB-007", "LAB-008", "LAB-009", "LAB-010"));
        LabFaculty f3 = new LabFaculty("USR-F03", "siddharth", "pass123", "Mr. Siddharth Rao",
                "siddharth.r@college.edu", "Physics", "9876543215", "Physics Lab Assistant",
                Set.of("LAB-001", "LAB-002", "LAB-003"));

        ds.users().save(t1);
        ds.users().save(t2);
        ds.users().save(t3);
        ds.users().save(t4);
        ds.users().save(f1);
        ds.users().save(f2);
        ds.users().save(f3);

        // Physics Equipment (LAB-001 to LAB-005)
        ApparatusKit eq1 = new ApparatusKit("EQ-PHY-0001", "Optical Bench & Laser Diffraction Kit", "LAB-001",
                12, EquipmentCondition.EXCELLENT, "Thorlabs", "Precision laser optics and interference rail",
                "He-Ne 632.8nm Laser", "1.5m Optical Rail, Single/Double Slits, Convex Lens, Screen, Vernier Carrier");
        ApparatusKit eq2 = new ApparatusKit("EQ-PHY-0002", "Newton's Rings Interferometer Set", "LAB-001",
                10, EquipmentCondition.GOOD, "OptoSci", "Monochromatic circular fringe measurement bench",
                "Sodium Vapor 589nm", "Plano-Convex Lens, Optical Flat, Travelling Microscope, Condenser");
        MeasuringInstrument eq3 = new MeasuringInstrument("EQ-MSI-0001", "Vernier Prism Spectrometer", "LAB-001",
                8, EquipmentCondition.GOOD, "Olympus Edu", "Optical goniometer for refractive index & dispersion",
                "0 - 360 deg (1 arcmin vernier)", true);
        ApparatusKit eq13 = new ApparatusKit("EQ-PHY-0004", "Convex Lens Focal Length Bench", "LAB-002",
                14, EquipmentCondition.EXCELLENT, "OptoSci", "Optical bench for focal length of a convex lens",
                "Illuminated Object Pin", "Optical Bench, Convex Lens Holder, Screen, Parallax Pins");
        MeasuringInstrument eq14 = new MeasuringInstrument("EQ-MSI-0005", "Simple Pendulum & Digital Timer Set", "LAB-003",
                15, EquipmentCondition.GOOD, "PASCO", "Oscillation and g-measurement setup",
                "0.01 s resolution", true);
        LabTool eq11 = new LabTool("EQ-SNS-0001", "Photogate & Ultrasonic Motion Logger", EquipmentCategory.LAB_SENSOR_LOGGER,
                "LAB-004", 14, EquipmentCondition.EXCELLENT, "PASCO", "High-speed collision & kinematics data logger",
                "0.1 ms timing / USB-C Telemetry", false);
        ApparatusKit eq12 = new ApparatusKit("EQ-PHY-0003", "Bomb Calorimeter & Thermodynamics Kit", "LAB-005",
                6, EquipmentCondition.GOOD, "Parr Instrument", "Constant-volume combustion calorimetry bench",
                "Digital Pt100 RTD", "Ignition Cup, Oxygen Vessel, Digital Thermometer, Motor Stirrer");

        // Chemistry Equipment (LAB-006 to LAB-010)
        LabTool eq7 = new LabTool("EQ-GLS-0001", "Borosilicate Acid-Base Titration Set", EquipmentCategory.CHEMICAL_GLASSWARE,
                "LAB-006", 20, EquipmentCondition.GOOD, "Borosil", "Class-A calibrated titration glassware bundle",
                "50mL Burette, 250mL Conical Flask, 25mL Pipette", true);
        MeasuringInstrument eq6 = new MeasuringInstrument("EQ-MSI-0004", "Digital pH & Conductivity Meter", "LAB-006",
                12, EquipmentCondition.FAIR, "Thermo Scientific", "Benchtop potentiometric pH & TDS meter",
                "0.00 - 14.00 pH / 0-200 mS", true);
        eq6.setDamagedQuantity(1);
        eq6.setAvailableQuantity(11);
        MeasuringInstrument eq4 = new MeasuringInstrument("EQ-MSI-0002", "Analytical Balance (0.1 mg)", "LAB-007",
                10, EquipmentCondition.EXCELLENT, "Sartorius", "Draft-shielded micro-analytical balance",
                "0.0001g - 220g", true);
        LabTool eq15 = new LabTool("EQ-GLS-0003", "Qualitative Salt Analysis Kit", EquipmentCategory.CHEMICAL_GLASSWARE,
                "LAB-007", 24, EquipmentCondition.EXCELLENT, "Borosil", "Cation/anion group testing tubes, Bunsen burner & reagent rack",
                "12 Borosilicate Tubes, Wire Loop, Dropper Rack", true);
        MeasuringInstrument eq5 = new MeasuringInstrument("EQ-MSI-0003", "UV-Vis Double-Beam Spectrophotometer", "LAB-008",
                4, EquipmentCondition.GOOD, "Shimadzu", "Absorption & Beer-Lambert spectral analyzer",
                "190 - 1100 nm", true);
        LabTool eq8 = new LabTool("EQ-GLS-0002", "Fractional Distillation Glassware Kit", EquipmentCategory.CHEMICAL_GLASSWARE,
                "LAB-009", 8, EquipmentCondition.EXCELLENT, "Pyrex", "Standard 24/40 taper joint distillation assembly",
                "250mL RB Flask, Vigreux Column, Liebig Condenser", true);
        LabTool eq9 = new LabTool("EQ-THM-0001", "Digital Magnetic Stirrer & Hotplate", EquipmentCategory.THERMAL_SAFETY_TOOL,
                "LAB-009", 12, EquipmentCondition.GOOD, "IKA", "Ceramic-top heated magnetic stirrer",
                "1500 RPM / up to 340 C", true);
        LabTool eq10 = new LabTool("EQ-THM-0002", "High-Temp Muffle Furnace (1100C)", EquipmentCategory.THERMAL_SAFETY_TOOL,
                "LAB-010", 3, EquipmentCondition.FAIR, "Nabertherm", "Ashing and ceramic calcination chamber furnace",
                "300 - 1100 C / 3.0 kW", true);
        eq10.setMaintenanceMode(true);

        ds.equipment().save(eq1);
        ds.equipment().save(eq2);
        ds.equipment().save(eq3);
        ds.equipment().save(eq4);
        ds.equipment().save(eq5);
        ds.equipment().save(eq6);
        ds.equipment().save(eq7);
        ds.equipment().save(eq8);
        ds.equipment().save(eq9);
        ds.equipment().save(eq10);
        ds.equipment().save(eq11);
        ds.equipment().save(eq12);
        ds.equipment().save(eq13);
        ds.equipment().save(eq14);
        ds.equipment().save(eq15);

        // Laboratory & Presentation Sessions
        LocalDate today = LocalDate.now();
        LabSession s1 = new LabSession("SES-0001", "USR-T01", "LAB-001", "PH104", "Applied Optics",
                "Laser Single-Slit & Double-Slit Diffraction",
                "Measure fringe spacing and determine laser wavelength using optical bench.",
                today.minusDays(14), LocalTime.of(10, 0), LocalTime.of(12, 0));
        s1.addAssignedAssistant("USR-F01");
        s1.setStatus(SessionStatus.COMPLETED);
        s1.setActivitiesPerformed("32 students aligned He-Ne beams on optical rails and recorded diffraction maxima.");

        LabSession s2 = new LabSession("SES-0002", "USR-T02", "LAB-006", "CH202", "Analytical Chemistry",
                "Acid-Base Potentiometric Titration Curve",
                "Plot pH equivalence curve of CH3COOH against standardized NaOH.",
                today.minusDays(9), LocalTime.of(14, 0), LocalTime.of(16, 0));
        s2.addAssignedAssistant("USR-F02");
        s2.setStatus(SessionStatus.COMPLETED);
        s2.setActivitiesPerformed("Calibrated pH probes with pH 4.0/7.0 buffers and plotted first-derivative curves.");

        LabSession s3 = new LabSession("SES-0003", "USR-T01", "LAB-001", "PH104", "Applied Optics",
                "Newton's Rings Wavelength Measurement",
                "Determine wavelength of sodium light from circular interference fringes.",
                today, LocalTime.of(9, 30), LocalTime.of(11, 30));
        s3.addAssignedAssistant("USR-F01");
        s3.addAssignedAssistant("USR-F03");
        s3.setLiveStartedAt(LocalDateTime.now().minusMinutes(25));
        s3.setStatus(SessionStatus.ACTIVE);
        s3.setActivitiesPerformed("Sodium lamps warmed up; groups measuring 5th to 20th dark ring diameters.");

        // Extra Presentation / Seminar Sessions (Completed & Planned)
        LabSession s4 = new LabSession("SES-0004", "USR-T02", "LAB-008", "CH310", "Chemistry Seminar",
                "Presentation: UV-Vis Spectroscopy Calibration Demo",
                "Student teams present Beer-Lambert calibration curves for CuSO4 & KMnO4.",
                today.minusDays(6), LocalTime.of(11, 0), LocalTime.of(12, 30));
        s4.addParticipantTeacher("USR-T03");
        s4.addAssignedAssistant("USR-F02");
        s4.setStatus(SessionStatus.COMPLETED);
        s4.setActivitiesPerformed("6 student teams presented Beer-Lambert absorbance spectra and unknown concentration findings.");

        LabSession s5 = new LabSession("SES-0005", "USR-T04", "LAB-004", "PH220", "Physics Colloquium",
                "Presentation: Conservation of Momentum Live Demo",
                "Live photogate collision demonstration & seminar presentation for 42 attendees.",
                today.minusDays(3), LocalTime.of(15, 0), LocalTime.of(16, 30));
        s5.addParticipantTeacher("USR-T01");
        s5.addAssignedAssistant("USR-F01");
        s5.setStatus(SessionStatus.COMPLETED);
        s5.setActivitiesPerformed("Presented live elastic vs. inelastic collision velocity-time telemetry using photogate loggers.");

        LabSession s6 = new LabSession("SES-0006", "USR-T03", "LAB-009", "CH305", "Organic Synthesis",
                "Esterification & Fractional Distillation",
                "Synthesize ethyl acetate via Fischer esterification and purify by distillation.",
                today.minusDays(2), LocalTime.of(13, 30), LocalTime.of(16, 30));
        s6.addAssignedAssistant("USR-F02");
        s6.setStatus(SessionStatus.COMPLETED);
        s6.setActivitiesPerformed("Completed reflux heating at 80 C and collected pure ester fraction at 77 C.");

        LabSession s7 = new LabSession("SES-0007", "USR-T03", "LAB-007", "CH105", "Inorganic Chemistry",
                "Qualitative Salt Analysis (Cation & Anion)",
                "Systematic group-wise identification of acidic and basic radicals.",
                today.plusDays(1), LocalTime.of(10, 0), LocalTime.of(12, 30));
        s7.addAssignedAssistant("USR-F02");
        s7.setStatus(SessionStatus.PLANNED);

        LabSession s8 = new LabSession("SES-0008", "USR-T04", "LAB-005", "PH290", "Physics Capstone Viva",
                "Presentation: Bomb Calorimetry & Enthalpy Showcase",
                "Capstone presentation demonstrating combustion enthalpy curves of biofuels.",
                today.plusDays(2), LocalTime.of(14, 0), LocalTime.of(16, 0));
        s8.addAssignedAssistant("USR-F01");
        s8.setStatus(SessionStatus.PLANNED);

        // Lending Requests & Transactions
        EquipmentRequest r1 = new EquipmentRequest("REQ-0001", "SES-0001", "USR-T01", "LAB-001",
                "EQ-PHY-0001", 6, "Need 6 optical benches for diffraction groups.");
        r1.setStatus(RequestStatus.VERIFIED);
        r1.setReviewedByFacultyId("USR-F01");
        r1.setReviewedAt(LocalDateTime.now().minusDays(14));
        r1.setReviewRemarks("Approved for Physics batch A");
        r1.setCheckedOutAt(LocalDateTime.now().minusDays(14).withHour(9).withMinute(45));
        r1.setCheckedOutByFacultyId("USR-F01");
        r1.setReturnedAt(LocalDateTime.now().minusDays(14).withHour(12).withMinute(10));
        r1.setVerifiedByFacultyId("USR-F01");
        r1.setVerifiedAt(LocalDateTime.now().minusDays(14).withHour(12).withMinute(20));
        r1.setReturnedCondition(EquipmentCondition.EXCELLENT);
        r1.setVerificationNotes("All 6 optical benches and lasers returned intact.");
        s1.linkRequest("REQ-0001");

        EquipmentRequest r2 = new EquipmentRequest("REQ-0002", "SES-0002", "USR-T02", "LAB-006",
                "EQ-MSI-0004", 5, "Need 5 pH meters for titration experiment.");
        r2.setStatus(RequestStatus.VERIFIED);
        r2.setReviewedByFacultyId("USR-F02");
        r2.setReviewedAt(LocalDateTime.now().minusDays(9));
        r2.setReviewRemarks("Approved for Chemistry batch");
        r2.setCheckedOutAt(LocalDateTime.now().minusDays(9).withHour(13).withMinute(50));
        r2.setCheckedOutByFacultyId("USR-F02");
        r2.setReturnedAt(LocalDateTime.now().minusDays(9).withHour(16).withMinute(15));
        r2.setVerifiedByFacultyId("USR-F02");
        r2.setVerifiedAt(LocalDateTime.now().minusDays(9).withHour(16).withMinute(30));
        r2.setReturnedCondition(EquipmentCondition.FAIR);
        r2.setDamagedOrMissingCount(1);
        r2.setVerificationNotes("1 glass pH electrode bulb cracked during rinse.");
        s2.linkRequest("REQ-0002");

        EquipmentRequest r3 = new EquipmentRequest("REQ-0003", "SES-0003", "USR-T01", "LAB-001",
                "EQ-PHY-0002", 4, "Issued at live room counter for Newton's Rings lab.");
        r3.setStatus(RequestStatus.CHECKED_OUT);
        r3.setReviewedByFacultyId("USR-F01");
        r3.setReviewedAt(LocalDateTime.now().minusMinutes(22));
        r3.setReviewRemarks("Confirmed at live room counter");
        r3.setCheckedOutAt(LocalDateTime.now().minusMinutes(22));
        r3.setCheckedOutByFacultyId("USR-F01");
        s3.linkRequest("REQ-0003");
        eq2.allocate(4);
        ds.equipment().save(eq2);

        EquipmentRequest r4 = new EquipmentRequest("REQ-0004", "SES-0003", "USR-T01", "LAB-001",
                "EQ-MSI-0001", 2, "Backup prism spectrometers for calibration check.");
        s3.linkRequest("REQ-0004");

        EquipmentRequest r5 = new EquipmentRequest("REQ-0005", "SES-0004", "USR-T02", "LAB-008",
                "EQ-MSI-0003", 2, "Spectrophotometers for student seminar presentation.");
        r5.setStatus(RequestStatus.VERIFIED);
        r5.setReviewedByFacultyId("USR-F02");
        r5.setReviewedAt(LocalDateTime.now().minusDays(6));
        r5.setReviewRemarks("Approved for Chemistry Seminar presentation");
        r5.setCheckedOutAt(LocalDateTime.now().minusDays(6).withHour(10).withMinute(45));
        r5.setCheckedOutByFacultyId("USR-F02");
        r5.setReturnedAt(LocalDateTime.now().minusDays(6).withHour(12).withMinute(40));
        r5.setVerifiedByFacultyId("USR-F02");
        r5.setVerifiedAt(LocalDateTime.now().minusDays(6).withHour(12).withMinute(50));
        r5.setReturnedCondition(EquipmentCondition.GOOD);
        r5.setVerificationNotes("Cuvettes cleaned and spectrophotometers calibrated.");
        s4.linkRequest("REQ-0005");

        EquipmentRequest r6 = new EquipmentRequest("REQ-0006", "SES-0005", "USR-T04", "LAB-004",
                "EQ-SNS-0001", 3, "Photogate loggers for Physics Colloquium presentation.");
        r6.setStatus(RequestStatus.VERIFIED);
        r6.setReviewedByFacultyId("USR-F01");
        r6.setReviewedAt(LocalDateTime.now().minusDays(3));
        r6.setReviewRemarks("Approved for colloquium demo");
        r6.setCheckedOutAt(LocalDateTime.now().minusDays(3).withHour(14).withMinute(45));
        r6.setCheckedOutByFacultyId("USR-F01");
        r6.setReturnedAt(LocalDateTime.now().minusDays(3).withHour(16).withMinute(40));
        r6.setVerifiedByFacultyId("USR-F01");
        r6.setVerifiedAt(LocalDateTime.now().minusDays(3).withHour(16).withMinute(50));
        r6.setReturnedCondition(EquipmentCondition.EXCELLENT);
        r6.setVerificationNotes("Sensors and USB-C cables returned intact.");
        s5.linkRequest("REQ-0006");

        EquipmentRequest r7 = new EquipmentRequest("REQ-0007", "SES-0006", "USR-T03", "LAB-009",
                "EQ-GLS-0002", 4, "Distillation assemblies for organic synthesis.");
        r7.setStatus(RequestStatus.VERIFIED);
        r7.setReviewedByFacultyId("USR-F02");
        r7.setReviewedAt(LocalDateTime.now().minusDays(2));
        r7.setReviewRemarks("Approved for CH305");
        r7.setCheckedOutAt(LocalDateTime.now().minusDays(2).withHour(13).withMinute(20));
        r7.setCheckedOutByFacultyId("USR-F02");
        r7.setReturnedAt(LocalDateTime.now().minusDays(2).withHour(16).withMinute(40));
        r7.setVerifiedByFacultyId("USR-F02");
        r7.setVerifiedAt(LocalDateTime.now().minusDays(2).withHour(16).withMinute(50));
        r7.setReturnedCondition(EquipmentCondition.EXCELLENT);
        r7.setVerificationNotes("Glassware washed, dried, and verified complete.");
        s6.linkRequest("REQ-0007");

        EquipmentRequest r8 = new EquipmentRequest("REQ-0008", "SES-0008", "USR-T04", "LAB-005",
                "EQ-PHY-0003", 2, "Calorimeters reserved for capstone presentation.");
        r8.setStatus(RequestStatus.APPROVED);
        r8.setReviewedByFacultyId("USR-F01");
        r8.setReviewedAt(LocalDateTime.now().minusHours(2));
        r8.setReviewRemarks("Pre-approved for capstone showcase");
        s8.linkRequest("REQ-0008");

        ds.sessions().save(s1);
        ds.sessions().save(s2);
        ds.sessions().save(s3);
        ds.sessions().save(s4);
        ds.sessions().save(s5);
        ds.sessions().save(s6);
        ds.sessions().save(s7);
        ds.sessions().save(s8);
        ds.requests().save(r1);
        ds.requests().save(r2);
        ds.requests().save(r3);
        ds.requests().save(r4);
        ds.requests().save(r5);
        ds.requests().save(r6);
        ds.requests().save(r7);
        ds.requests().save(r8);

        // Transactions Audit Log
        ds.transactions().save(new LendingTransaction("TXN-0001", "REQ-0001", "SES-0001", "EQ-PHY-0001", "LAB-001",
                "USR-T01", TransactionType.REQUESTED, 6, LocalDateTime.now().minusDays(14), "Requested for SES-0001"));
        ds.transactions().save(new LendingTransaction("TXN-0002", "REQ-0001", "SES-0001", "EQ-PHY-0001", "LAB-001",
                "USR-F01", TransactionType.VERIFIED, 6, LocalDateTime.now().minusDays(14), "Verified 6 optical benches intact"));
        ds.transactions().save(new LendingTransaction("TXN-0003", "REQ-0002", "SES-0002", "EQ-MSI-0004", "LAB-006",
                "USR-F02", TransactionType.DAMAGE_FLAGGED, 1, LocalDateTime.now().minusDays(9), "1 pH glass electrode cracked"));
        ds.transactions().save(new LendingTransaction("TXN-0004", "REQ-0005", "SES-0004", "EQ-MSI-0003", "LAB-008",
                "USR-F02", TransactionType.VERIFIED, 2, LocalDateTime.now().minusDays(6), "Verified spectrophotometers after presentation"));
        ds.transactions().save(new LendingTransaction("TXN-0005", "REQ-0006", "SES-0005", "EQ-SNS-0001", "LAB-004",
                "USR-F01", TransactionType.VERIFIED, 3, LocalDateTime.now().minusDays(3), "Verified photogate loggers after colloquium"));
        ds.transactions().save(new LendingTransaction("TXN-0006", "REQ-0007", "SES-0006", "EQ-GLS-0002", "LAB-009",
                "USR-F02", TransactionType.VERIFIED, 4, LocalDateTime.now().minusDays(2), "Verified distillation glassware complete"));
        ds.transactions().save(new LendingTransaction("TXN-0007", "REQ-0003", "SES-0003", "EQ-PHY-0002", "LAB-001",
                "USR-F01", TransactionType.CHECKED_OUT, 4, LocalDateTime.now().minusMinutes(22), "Checked out 4 Newton's Rings sets at counter"));

        // Sample Reports (Experiments + Presentations)
        SessionReport rep1 = new SessionReport("REP-0001", "SES-0001", "USR-T01", "LAB-001",
                "Session SES-0001 | PH104 - Applied Optics | Laser Single-Slit & Double-Slit Diffraction",
                "- Optical Bench & Laser Diffraction Kit (EQ-PHY-0001) | Qty: 6 | Status: Verified & Closed");
        rep1.setObservations("Measured He-Ne wavelength averaged 632.5 nm within 0.5% error across all groups.");
        rep1.setRemarks("Session completed smoothly with laser safety goggles worn by all.");
        rep1.setStatus(ReportStatus.APPROVED_LOCKED);
        rep1.setSubmittedAt(LocalDateTime.now().minusDays(13));
        rep1.setReviewedByFacultyId("USR-F01");
        rep1.setReviewedAt(LocalDateTime.now().minusDays(12));
        rep1.setFacultyFeedback("Verified and archived.");
        rep1.setLocked(true);

        SessionReport rep2 = new SessionReport("REP-0002", "SES-0002", "USR-T02", "LAB-006",
                "Session SES-0002 | CH202 - Analytical Chemistry | Acid-Base Potentiometric Titration Curve",
                "- Digital pH & Conductivity Meter (EQ-MSI-0004) | Qty: 5 | Status: Verified | Damaged/Missing: 1");
        rep2.setObservations("Equivalence point observed cleanly at pH 8.72 for weak acid titration.");
        rep2.setRemarks("One pH probe electrode glass bulb cracked during rinsing; replacement ordered.");
        rep2.addDamageEntry(new DamageEntry("EQ-MSI-0004", "Digital pH & Conductivity Meter", 1, "DAMAGED",
                "Glass electrode bulb cracked during post-titration distilled water rinse"));
        rep2.setStatus(ReportStatus.SUBMITTED);
        rep2.setSubmittedAt(LocalDateTime.now().minusDays(8));

        SessionReport rep3 = new SessionReport("REP-0003", "SES-0004", "USR-T02", "LAB-008",
                "Session SES-0004 | CH310 - Chemistry Seminar | Presentation: UV-Vis Spectroscopy Calibration Demo",
                "- UV-Vis Double-Beam Spectrophotometer (EQ-MSI-0003) | Qty: 2 | Status: Verified & Closed");
        rep3.setObservations("6 student groups presented R^2 > 0.996 Beer-Lambert calibration curves for CuSO4.");
        rep3.setRemarks("Presentation session evaluated cleanly; quartz cuvettes cleaned and stored.");
        rep3.setStatus(ReportStatus.APPROVED_LOCKED);
        rep3.setSubmittedAt(LocalDateTime.now().minusDays(5));
        rep3.setReviewedByFacultyId("USR-F02");
        rep3.setReviewedAt(LocalDateTime.now().minusDays(5));
        rep3.setFacultyFeedback("Excellent presentation session; equipment verified.");
        rep3.setLocked(true);

        SessionReport rep4 = new SessionReport("REP-0004", "SES-0005", "USR-T04", "LAB-004",
                "Session SES-0005 | PH220 - Physics Colloquium | Presentation: Conservation of Momentum Live Demo",
                "- Photogate & Ultrasonic Motion Logger (EQ-SNS-0001) | Qty: 3 | Status: Verified & Closed");
        rep4.setObservations("Demonstrated elastic vs inelastic cart collisions with < 1.2% momentum discrepancy.");
        rep4.setRemarks("Colloquium presentation well received by 42 attendees.");
        rep4.setStatus(ReportStatus.SUBMITTED);
        rep4.setSubmittedAt(LocalDateTime.now().minusDays(2));

        SessionReport rep5 = new SessionReport("REP-0005", "SES-0006", "USR-T03", "LAB-009",
                "Session SES-0006 | CH305 - Organic Synthesis | Esterification & Fractional Distillation",
                "- Fractional Distillation Glassware Kit (EQ-GLS-0002) | Qty: 4 | Status: Verified & Closed");
        rep5.setObservations("Average ethyl acetate yield 74%; refractive index matched literature standard.");
        rep5.setRemarks("All condenser joints greased and returned intact.");
        rep5.setStatus(ReportStatus.APPROVED_LOCKED);
        rep5.setSubmittedAt(LocalDateTime.now().minusDays(1));
        rep5.setReviewedByFacultyId("USR-F02");
        rep5.setReviewedAt(LocalDateTime.now().minusDays(1));
        rep5.setFacultyFeedback("Verified & locked.");
        rep5.setLocked(true);

        ds.reports().save(rep1);
        ds.reports().save(rep2);
        ds.reports().save(rep3);
        ds.reports().save(rep4);
        ds.reports().save(rep5);
    }
}
