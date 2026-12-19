package com.campuslab.ui;

import com.campuslab.model.LabSession;
import com.campuslab.model.Laboratory;
import com.campuslab.model.Teacher;
import com.campuslab.model.User;
import com.campuslab.service.AppContext;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.function.BiConsumer;

/**
 * Shared dialogs for the two session creation modes:
 * 1) Start Live Session (branch-scoped presets + labs, starts live immediately into the Live Room)
 * 2) Plan a Session (branch-scoped presets + labs for a chosen date, time, and lab)
 */
public final class SessionDialogs {
    private record ExperimentPreset(String title, String subjectCode, String subjectName,
                                    String details, boolean custom) {
        @Override
        public String toString() {
            return title;
        }
    }

    private static final List<ExperimentPreset> PHYSICS_PRESETS = List.of(
            new ExperimentPreset("Focal Length of a Convex Lens", "PH104", "Optics & Wave Physics",
                    "Determine focal length of a convex lens using u-v and displacement methods.", false),
            new ExperimentPreset("Laser Diffraction Grating Wavelength", "PH104", "Optics & Laser Physics",
                    "Measure fringe spacing and determine He-Ne laser wavelength.", false),
            new ExperimentPreset("Newton's Rings Wavelength Measurement", "PH104", "Applied Optics",
                    "Determine wavelength of sodium light from circular interference fringes.", false),
            new ExperimentPreset("Refractive Index of Prism (Spectrometer)", "PH202", "Spectroscopy & Optics",
                    "Measure angle of minimum deviation using Vernier prism spectrometer.", false),
            new ExperimentPreset("Conservation of Momentum (Photogate)", "PH220", "Mechanics & Motion",
                    "Verify linear momentum conservation in elastic and inelastic collisions.", false),
            new ExperimentPreset("Custom Physics Experiment...", "PH101", "Physics Practical", "", true)
    );

    private static final List<ExperimentPreset> CHEMISTRY_PRESETS = List.of(
            new ExperimentPreset("Qualitative Salt Analysis (Cation & Anion)", "CH105", "Inorganic Chemistry",
                    "Systematic group-wise identification of acidic and basic radicals.", false),
            new ExperimentPreset("Acid-Base Potentiometric Titration", "CH202", "Analytical Chemistry",
                    "Standardize NaOH and plot pH equivalence curve of weak acid.", false),
            new ExperimentPreset("Beer-Lambert UV-Vis Calibration", "CH310", "Instrumental Analysis",
                    "Plot absorbance vs concentration calibration curve for CuSO4 & KMnO4.", false),
            new ExperimentPreset("Esterification & Fractional Distillation", "CH305", "Organic Synthesis",
                    "Synthesize ethyl acetate and purify by fractional distillation.", false),
            new ExperimentPreset("Aspirin Synthesis & Recrystallization", "CH305", "Organic Chemistry",
                    "Acetylation of salicylic acid and melting point purity verification.", false),
            new ExperimentPreset("Custom Chemistry Experiment...", "CH101", "Chemistry Practical", "", true)
    );

    private SessionDialogs() {
    }

    private static List<ExperimentPreset> presetsForTeacher(Teacher teacher) {
        String dept = teacher.getDepartment() == null ? "" : teacher.getDepartment().trim().toLowerCase();
        return dept.contains("chem") ? CHEMISTRY_PRESETS : PHYSICS_PRESETS;
    }

    public static void quickStartLiveSession(Component parent, AppContext context,
                                             BiConsumer<String, String> liveRoomOpener) {
        User current = context.authService().getCurrentUser();
        if (!(current instanceof Teacher teacher)) {
            Theme.showError(parent, "Only Teachers can start a new Live Session.");
            return;
        }
        List<ExperimentPreset> presets = presetsForTeacher(teacher);
        JComboBox<ExperimentPreset> presetBox = new JComboBox<>(presets.toArray(new ExperimentPreset[0]));
        Theme.styleComboBox(presetBox);
        JTextField nameField = new JTextField(24);
        List<Laboratory> accessibleLabs = context.authService().getAccessibleLaboratoriesForCurrentUser();
        JComboBox<Laboratory> labBox = new JComboBox<>(accessibleLabs.toArray(new Laboratory[0]));
        Theme.styleComboBox(labBox);
        JTextField subjectCodeF = new JTextField(14);
        JTextField subjectNameF = new JTextField(24);

        Runnable applyPreset = () -> {
            ExperimentPreset p = (ExperimentPreset) presetBox.getSelectedItem();
            if (p == null) return;
            if (p.custom()) {
                nameField.setText("");
            } else {
                nameField.setText(p.title());
            }
            subjectCodeF.setText(p.subjectCode());
            subjectNameF.setText(p.subjectName());
        };
        presetBox.addActionListener(e -> applyPreset.run());
        applyPreset.run();

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addRow(panel, gbc, 0, "Pre-Configured Experiment:", presetBox);
        addRow(panel, gbc, 1, "Session / Experiment Name *:", nameField);
        addRow(panel, gbc, 2, "Laboratory Room:", labBox);
        addRow(panel, gbc, 3, "Subject Code *:", subjectCodeF);
        addRow(panel, gbc, 4, "Subject Name *:", subjectNameF);

        int res = JOptionPane.showConfirmDialog(parent, panel, "Start Live Session",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) return;

        String expName = nameField.getText().trim();
        if (expName.isEmpty()) {
            Theme.showError(parent, "Please enter a session name to start the live session.");
            return;
        }
        try {
            Laboratory lab = (Laboratory) labBox.getSelectedItem();
            if (lab == null) {
                Theme.showError(parent, "No laboratories available for your department.");
                return;
            }
            ExperimentPreset selPreset = (ExperimentPreset) presetBox.getSelectedItem();
            String details = (selPreset != null && !selPreset.custom() && !selPreset.details().isBlank())
                    ? selPreset.details()
                    : "Started directly in Live Session mode.";
            LocalTime now = LocalTime.now().withSecond(0).withNano(0);
            if (!now.isBefore(LocalTime.of(23, 58))) {
                now = LocalTime.of(23, 50);
            }
            LocalTime end = now.plusHours(2).isAfter(now) ? now.plusHours(2) : LocalTime.of(23, 59);
            LabSession created = context.sessionService().createSession(
                    lab.getId(),
                    subjectCodeF.getText().isBlank() ? "LAB-LIVE" : subjectCodeF.getText().trim(),
                    subjectNameF.getText().isBlank() ? teacher.getDepartment() + " Practical" : subjectNameF.getText().trim(),
                    expName,
                    details,
                    LocalDate.now(),
                    now,
                    end);
            context.sessionService().startLiveSession(created.getId());
            if (liveRoomOpener != null) {
                liveRoomOpener.accept("LIVE_ROOM", created.getId());
            }
        } catch (Exception ex) {
            Theme.showError(parent, ex);
        }
    }

    public static void planSession(Component parent, AppContext context) {
        User current = context.authService().getCurrentUser();
        if (!(current instanceof Teacher teacher)) {
            Theme.showError(parent, "Only Teachers can plan a session.");
            return;
        }
        List<ExperimentPreset> presets = presetsForTeacher(teacher);
        JComboBox<ExperimentPreset> presetBox = new JComboBox<>(presets.toArray(new ExperimentPreset[0]));
        Theme.styleComboBox(presetBox);

        List<Laboratory> accessibleLabs = context.authService().getAccessibleLaboratoriesForCurrentUser();
        JComboBox<Laboratory> labBox = new JComboBox<>(accessibleLabs.toArray(new Laboratory[0]));
        Theme.styleComboBox(labBox);
        JTextField subCodeF = new JTextField(16);
        JTextField subNameF = new JTextField(22);
        JTextField expTitleF = new JTextField(22);
        JTextField expDetailsF = new JTextField(22);
        JTextField dateF = new JTextField(LocalDate.now().plusDays(1).toString(), 14);
        JTextField startF = new JTextField("10:00", 10);
        JTextField endF = new JTextField("12:00", 10);

        Runnable applyPreset = () -> {
            ExperimentPreset p = (ExperimentPreset) presetBox.getSelectedItem();
            if (p == null) return;
            if (p.custom()) {
                expTitleF.setText("");
                expDetailsF.setText("");
            } else {
                expTitleF.setText(p.title());
                expDetailsF.setText(p.details());
            }
            subCodeF.setText(p.subjectCode());
            subNameF.setText(p.subjectName());
        };
        presetBox.addActionListener(e -> applyPreset.run());
        applyPreset.run();

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addRow(panel, gbc, 0, "Pre-Configured Experiment:", presetBox);
        addRow(panel, gbc, 1, "Session / Experiment Name *:", expTitleF);
        addRow(panel, gbc, 2, "Laboratory:", labBox);
        addRow(panel, gbc, 3, "Subject Code *:", subCodeF);
        addRow(panel, gbc, 4, "Subject Name *:", subNameF);
        addRow(panel, gbc, 5, "Experiment / Session Details:", expDetailsF);
        addRow(panel, gbc, 6, "Planned Date (yyyy-MM-dd):", dateF);
        addRow(panel, gbc, 7, "Start Time (HH:mm):", startF);
        addRow(panel, gbc, 8, "End Time (HH:mm):", endF);

        int res = JOptionPane.showConfirmDialog(parent, panel, "Plan a Laboratory Session",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) return;

        try {
            Laboratory lab = (Laboratory) labBox.getSelectedItem();
            if (lab == null) {
                Theme.showError(parent, "Please select a laboratory.");
                return;
            }
            LocalDate parsedDate;
            LocalTime parsedStart;
            LocalTime parsedEnd;
            try {
                parsedDate = LocalDate.parse(dateF.getText().trim());
                parsedStart = LocalTime.parse(startF.getText().trim());
                parsedEnd = LocalTime.parse(endF.getText().trim());
            } catch (java.time.format.DateTimeParseException dtEx) {
                Theme.showError(parent, "Invalid date or time format. Use yyyy-MM-dd (e.g. 2026-12-20) and HH:mm (e.g. 10:00).");
                return;
            }
            LabSession created = context.sessionService().createSession(
                    lab.getId(), subCodeF.getText(), subNameF.getText(),
                    expTitleF.getText(), expDetailsF.getText(),
                    parsedDate, parsedStart, parsedEnd);
            Theme.showInfo(parent, "Planned session " + created.getId() + " (" + created.getExperimentTitle() + ") created.");
        } catch (Exception ex) {
            Theme.showError(parent, ex);
        }
    }

    private static void addRow(JPanel panel, GridBagConstraints gbc, int row, String label, JComponent field) {
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.35;
        panel.add(new JLabel(label), gbc);
        gbc.gridx = 1; gbc.weightx = 0.65;
        field.setPreferredSize(new Dimension(250, 32));
        if (field instanceof JTextField tf) {
            Theme.styleTextField(tf);
        }
        panel.add(field, gbc);
    }
}
