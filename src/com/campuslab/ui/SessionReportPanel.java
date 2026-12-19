package com.campuslab.ui;

import com.campuslab.model.*;
import com.campuslab.service.AppContext;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Module 5 UI — User-friendly Session Reporting Workspace:
 * - Clean reports table with crisp ID & Status pills
 * - Visual workflow status stepper (Draft -> Submitted -> Approved & Locked)
 * - Spacious 2-column workspace: Auto-Summary + Damage Log on left, Observations + Remarks + Actions on right
 */
public class SessionReportPanel extends JPanel {
    private final AppContext context;

    private final DefaultTableModel reportModel = new DefaultTableModel(
            new String[]{"Report ID", "Session", "Teacher", "Lab", "Issues", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(reportModel);

    private final DefaultListModel<DamageEntry> damageListModel = new DefaultListModel<>();
    private final JList<DamageEntry> damageList = new JList<>(damageListModel);

    private final JButton generateBtn = Theme.compactPrimaryButton("+ Open / New Report");
    private final JButton exportPdfBtn = Theme.compactSecondaryButton("Export PDF");
    private final JButton toggleDamageBtn = Theme.compactSecondaryButton("Damage Log (+)");
    private final JButton addDamageBtn = Theme.compactSecondaryButton("+ Report Damage");
    private final JButton approveLockBtn = Theme.compactSuccessButton("Lock Report");
    private final JButton correctionsBtn = Theme.compactDangerButton("Request Corrections");

    private Theme.RoundedPanel damageCard;
    private SessionReport selectedReport;

    public SessionReportPanel(AppContext context) {
        this.context = context;
        setLayout(new BorderLayout(0, 0));
        setBackground(Theme.BG_APP);
        buildUi();
        refreshData();
    }

    private void buildUi() {
        // Dark Header Bar
        JPanel headerBar = new JPanel(new BorderLayout(12, 0));
        headerBar.setBackground(Theme.BG_HEADER);
        headerBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER_COLOR),
                BorderFactory.createEmptyBorder(12, 22, 12, 22)));

        JLabel title = new JLabel("Session Reports");
        title.setFont(Theme.FONT_HERO);
        title.setForeground(Theme.TEXT_MAIN);
        headerBar.add(title, BorderLayout.CENTER);

        JPanel topBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        topBtns.setOpaque(false);
        generateBtn.addActionListener(e -> generateFromSessionDialog());
        exportPdfBtn.addActionListener(e -> exportSelectedPdf());
        toggleDamageBtn.setToolTipText("Show or hide Equipment Damage Log");
        toggleDamageBtn.addActionListener(e -> setDamageCardVisible(damageCard != null && !damageCard.isVisible()));
        topBtns.add(toggleDamageBtn);
        topBtns.add(generateBtn);
        topBtns.add(exportPdfBtn);
        headerBar.add(topBtns, BorderLayout.EAST);
        add(headerBar, BorderLayout.NORTH);

        // Scrollable Midnight Canvas Body
        Theme.ScrollablePanel canvas = new Theme.ScrollablePanel();
        canvas.setLayout(new BoxLayout(canvas, BoxLayout.Y_AXIS));
        canvas.setBackground(Theme.BG_CANVAS);
        canvas.setBorder(BorderFactory.createEmptyBorder(16, 20, 20, 20));

        // 1. Reports Directory Table Card (primary focus)
        Theme.RoundedPanel listCard = Theme.roundedCard(12, 14);
        listCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel listTitle = new JLabel("All Session Reports");
        listTitle.setFont(Theme.FONT_HEADING);
        listTitle.setForeground(Theme.TEXT_MAIN);
        listCard.add(listTitle, BorderLayout.NORTH);

        Theme.styleTable(table);
        Theme.configureColumnWidths(table, 92, 92, 170, 88, 70, 152);
        Theme.lockColumnMinWidth(table, 0, 88);
        Theme.lockColumnMinWidth(table, 1, 88);
        Theme.lockColumnMinWidth(table, 3, 82);
        Theme.lockColumnMinWidth(table, 5, 140);
        table.getColumnModel().getColumn(0).setCellRenderer(Theme.idCellRenderer());
        table.getColumnModel().getColumn(1).setCellRenderer(Theme.idCellRenderer());
        table.getColumnModel().getColumn(3).setCellRenderer(Theme.statusCellRenderer());
        table.getColumnModel().getColumn(5).setCellRenderer(Theme.statusCellRenderer());
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) loadSelectedReport();
        });
        JScrollPane tableScroll = Theme.wrapTableScrollPane(table);
        tableScroll.setPreferredSize(new Dimension(680, 380));
        tableScroll.setMinimumSize(new Dimension(400, 260));
        listCard.add(tableScroll, BorderLayout.CENTER);

        // Workflow actions bar beneath the table
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        actions.setOpaque(false);
        approveLockBtn.addActionListener(e -> approveAndLockSelected());
        correctionsBtn.addActionListener(e -> requestCorrectionsSelected());

        actions.add(approveLockBtn);
        actions.add(correctionsBtn);
        listCard.add(actions, BorderLayout.SOUTH);

        listCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 540));
        canvas.add(listCard);
        canvas.add(Box.createVerticalStrut(14));

        // 2. Hideable Equipment Damage / Missing Log Card (hidden by default)
        damageCard = Theme.roundedCard(12, 14);
        damageCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        damageCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 220));
        damageCard.setVisible(false);

        JPanel dmgHead = new JPanel(new BorderLayout(8, 0));
        dmgHead.setOpaque(false);
        JLabel dmgLbl = new JLabel("Equipment Damage / Missing Log");
        dmgLbl.setFont(Theme.FONT_HEADING);
        dmgLbl.setForeground(Theme.TEXT_MAIN);
        addDamageBtn.addActionListener(e -> addDamageEntryDialog());
        JButton hideDmgBtn = Theme.compactSecondaryButton("Hide");
        hideDmgBtn.addActionListener(e -> setDamageCardVisible(false));
        JPanel dmgHeadBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        dmgHeadBtns.setOpaque(false);
        dmgHeadBtns.add(addDamageBtn);
        dmgHeadBtns.add(hideDmgBtn);
        dmgHead.add(dmgLbl, BorderLayout.WEST);
        dmgHead.add(dmgHeadBtns, BorderLayout.EAST);
        damageCard.add(dmgHead, BorderLayout.NORTH);

        damageList.setVisibleRowCount(4);
        damageList.setBackground(Theme.BG_INPUT);
        damageList.setForeground(Theme.TEXT_MAIN);
        damageList.setFont(Theme.FONT_SMALL);
        JScrollPane dmgScroll = Theme.optimizeScrollPane(new JScrollPane(damageList), true);
        dmgScroll.setPreferredSize(new Dimension(640, 120));
        dmgScroll.setBorder(new Theme.RoundedBorder(Theme.BORDER_COLOR, 1f, 12, new Insets(2, 2, 2, 2)));
        damageCard.add(dmgScroll, BorderLayout.CENTER);

        canvas.add(damageCard);

        add(Theme.pageScrollPane(canvas), BorderLayout.CENTER);
    }

    private void setDamageCardVisible(boolean visible) {
        if (damageCard != null) {
            damageCard.setVisible(visible);
            toggleDamageBtn.setText(visible ? "Damage Log (-)" : "Damage Log (+)");
            damageCard.revalidate();
            revalidate();
            repaint();
        }
    }

    public void refreshData() {
        User current = context.authService().getCurrentUser();
        boolean isTeacher = current instanceof Teacher;
        boolean isFaculty = current instanceof LabFaculty;

        generateBtn.setVisible(isTeacher);
        addDamageBtn.setVisible(isTeacher);
        approveLockBtn.setVisible(isTeacher || isFaculty);
        correctionsBtn.setVisible(isFaculty);

        if (current == null) return;

        Map<String, String> userMap = context.authService().getAllUsers().stream()
                .collect(Collectors.toMap(User::getId, User::getFullName));
        Map<String, String> labMap = context.authService().getAllLaboratories().stream()
                .collect(Collectors.toMap(Laboratory::getId, Laboratory::getCode));

        String prevId = selectedReport != null ? selectedReport.getId() : null;
        reportModel.setRowCount(0);
        int selectRow = -1;
        List<SessionReport> reports = context.reportService().getReportsForCurrentUser();
        for (int i = 0; i < reports.size(); i++) {
            SessionReport r = reports.get(i);
            reportModel.addRow(new Object[]{
                    r.getId(),
                    r.getSessionId(),
                    userMap.getOrDefault(r.getTeacherId(), r.getTeacherId()),
                    labMap.getOrDefault(r.getLaboratoryId(), r.getLaboratoryId()),
                    r.getDamageEntries().size(),
                    r.getStatus().getDisplayName()
            });
            if (r.getId().equals(prevId)) {
                selectRow = i;
            }
        }
        if (selectRow >= 0) {
            table.setRowSelectionInterval(selectRow, selectRow);
        } else if (reportModel.getRowCount() > 0) {
            table.setRowSelectionInterval(0, 0);
        } else {
            selectedReport = null;
            clearEditor();
        }
    }

    private void loadSelectedReport() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        String id = (String) reportModel.getValueAt(row, 0);
        selectedReport = context.reportService().getReportById(id);

        damageListModel.clear();
        for (DamageEntry entry : selectedReport.getDamageEntries()) {
            damageListModel.addElement(entry);
        }

        boolean locked = selectedReport.isLocked();
        boolean isTeacher = context.authService().getCurrentUser() instanceof Teacher;
        boolean editable = isTeacher && !locked;

        addDamageBtn.setEnabled(editable);
        approveLockBtn.setEnabled(!locked);
        correctionsBtn.setEnabled(!locked);
    }

    private void clearEditor() {
        damageListModel.clear();
        addDamageBtn.setEnabled(false);
        approveLockBtn.setEnabled(false);
        correctionsBtn.setEnabled(false);
    }

    private void generateFromSessionDialog() {
        List<LabSession> sessions = context.sessionService().getSessionsForCurrentUser();
        if (sessions.isEmpty()) {
            Theme.showError(this, "No sessions available. Create a session first.");
            return;
        }
        LabSession chosen = (LabSession) JOptionPane.showInputDialog(
                this, "Select Laboratory Session to generate/open its report:",
                "Generate Session Report", JOptionPane.QUESTION_MESSAGE, null,
                sessions.toArray(), sessions.get(0));
        if (chosen == null) return;
        try {
            SessionReport rep = context.reportService().generateOrGetReportForSession(chosen.getId());
            selectedReport = rep;
            refreshData();
            Theme.showInfo(this, "Opened report " + rep.getId() + " with auto-populated session & equipment info.");
        } catch (Exception ex) {
            Theme.showError(this, ex);
        }
    }

    private void addDamageEntryDialog() {
        if (selectedReport == null) {
            Theme.showError(this, "Select a report first.");
            return;
        }
        List<Equipment> labEq = context.equipmentService().searchAndFilter(null, null, selectedReport.getLaboratoryId(), null, null);
        if (labEq.isEmpty()) {
            labEq = context.equipmentService().getAllEquipment();
        }
        JComboBox<Equipment> eqBox = new JComboBox<>(labEq.toArray(new Equipment[0]));
        Theme.styleComboBox(eqBox);
        JComboBox<String> typeBox = new JComboBox<>(new String[]{"DAMAGED", "MISSING"});
        Theme.styleComboBox(typeBox);
        JSpinner qtySpin = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));
        Theme.styleSpinner(qtySpin);
        JTextField descF = new JTextField(18);
        Theme.styleTextField(descF);

        Runnable syncDmgMax = () -> {
            Equipment sel = (Equipment) eqBox.getSelectedItem();
            if (sel != null) {
                int maxTot = Math.max(1, sel.getTotalQuantity());
                SpinnerNumberModel sm = (SpinnerNumberModel) qtySpin.getModel();
                sm.setMaximum(maxTot);
                if ((Integer) qtySpin.getValue() > maxTot) {
                    qtySpin.setValue(maxTot);
                }
            }
        };
        eqBox.addActionListener(e -> syncDmgMax.run());
        syncDmgMax.run();

        JPanel panel = new JPanel(new GridLayout(0, 2, 10, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        panel.add(new JLabel("Equipment:")); panel.add(eqBox);
        panel.add(new JLabel("Issue Type:")); panel.add(typeBox);
        panel.add(new JLabel("Quantity Affected:")); panel.add(qtySpin);
        panel.add(new JLabel("Description:")); panel.add(descF);

        int res = JOptionPane.showConfirmDialog(this, panel, "Report Equipment Damage / Missing Item",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) return;
        try {
            Equipment eq = (Equipment) eqBox.getSelectedItem();
            context.reportService().addDamageEntry(
                    selectedReport.getId(), eq.getId(), (Integer) qtySpin.getValue(),
                    (String) typeBox.getSelectedItem(), descF.getText());
            Theme.showInfo(this, "Damage/missing entry added to report.");
        } catch (Exception ex) {
            Theme.showError(this, ex);
        }
    }

    private void approveAndLockSelected() {
        if (selectedReport == null) {
            Theme.showError(this, "Please select a report first.");
            return;
        }
        try {
            context.reportService().approveAndLockReport(selectedReport.getId(), "Approved & Locked");
            Theme.showInfo(this, "Report " + selectedReport.getId() + " is now locked.");
        } catch (Exception ex) {
            Theme.showError(this, ex);
        }
    }

    private void requestCorrectionsSelected() {
        if (selectedReport == null) {
            Theme.showError(this, "Please select a report first.");
            return;
        }
        String feedback = JOptionPane.showInputDialog(this, "Enter requested corrections for Teacher:");
        if (feedback == null) return;
        try {
            context.reportService().requestCorrections(selectedReport.getId(), feedback);
            Theme.showInfo(this, "Returned report " + selectedReport.getId() + " for corrections.");
        } catch (Exception ex) {
            Theme.showError(this, ex);
        }
    }

    private void exportSelectedPdf() {
        if (selectedReport == null) {
            Theme.showError(this, "Please select a report first.");
            return;
        }
        JFileChooser chooser = new JFileChooser(new File("exports"));
        chooser.setSelectedFile(new File(selectedReport.getId() + ".pdf"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try {
            Path dest = chooser.getSelectedFile().toPath();
            context.pdfExporter().exportSessionReport(selectedReport, dest);
            Theme.showInfo(this, "Exported PDF report to:\n" + dest.toAbsolutePath());
        } catch (Exception ex) {
            Theme.showError(this, ex);
        }
    }
}
