package com.campuslab.ui;

import com.campuslab.model.Teacher;
import com.campuslab.service.AnalyticsService.AnalyticsSummary;
import com.campuslab.service.AnalyticsService.DamagedEquipmentStat;
import com.campuslab.service.AnalyticsService.EquipmentUsageStat;
import com.campuslab.service.AnalyticsService.PendingReportItem;
import com.campuslab.service.AppContext;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Map;

/**
 * Module 6 UI — Overall Analytics, Date/Teacher Filters, Monthly/Semester Views, and Consolidated Exports.
 */
public class AnalyticsPanel extends JPanel {
    private final AppContext context;

    private final JTextField fromDateField = Theme.searchField(9, "yyyy-MM-dd");
    private final JTextField toDateField = Theme.searchField(9, "yyyy-MM-dd");
    private final JComboBox<Object> teacherFilterBox = new JComboBox<>();

    private final JLabel kpiTotalSessions = new JLabel("0");
    private final JLabel kpiCompletedSessions = new JLabel("0");
    private final JLabel kpiPendingReports = new JLabel("0");
    private final JLabel kpiLockedReports = new JLabel("0");
    private final JLabel kpiDamagedUnits = new JLabel("0");

    private final DefaultTableModel teacherModel = nonEditableModel("Teacher", "Sessions Conducted");
    private final DefaultTableModel labModel = nonEditableModel("Laboratory", "Sessions Conducted");
    private final DefaultTableModel monthlyModel = nonEditableModel("Month (YYYY-MM)", "Sessions");
    private final DefaultTableModel semesterModel = nonEditableModel("Academic Semester", "Sessions");
    private final DefaultTableModel usageModel = nonEditableModel("Equipment ID", "Name", "Lab", "Requests", "Units Lent", "Damaged");
    private final DefaultTableModel damagedModel = nonEditableModel("Equipment ID", "Name", "Lab", "Condition", "Damaged Stock", "Report Incidents");
    private final DefaultTableModel pendingModel = nonEditableModel("Session ID", "Date", "Lab", "Teacher", "Subject / Experiment", "Report Status");

    private AnalyticsSummary currentSummary;

    public AnalyticsPanel(AppContext context) {
        this.context = context;
        setLayout(new BorderLayout(0, 0));
        setBackground(Theme.BG_APP);
        buildUi();
        refreshData();
    }

    private void buildUi() {
        // Dark Header + Compact Filter & Export Bar (separated so title and wrapped filters can never overlap)
        JPanel titleRow = new JPanel(new BorderLayout(12, 0));
        titleRow.setBackground(Theme.BG_HEADER);
        titleRow.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER_COLOR),
                BorderFactory.createEmptyBorder(12, 22, 10, 22)));
        JLabel title = new JLabel("Analytics & Consolidated Reports");
        title.setFont(Theme.FONT_HERO);
        title.setForeground(Theme.TEXT_MAIN);
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 12));
        titleRow.add(title, BorderLayout.CENTER);

        JPanel exportBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        exportBtns.setOpaque(false);
        JButton pdfBtn = Theme.compactPrimaryButton("Export PDF");
        pdfBtn.setToolTipText("Export Consolidated Analytics PDF");
        pdfBtn.addActionListener(e -> exportReport(true));
        JButton csvBtn = Theme.compactSecondaryButton("Export CSV");
        csvBtn.setToolTipText("Export Consolidated Analytics CSV");
        csvBtn.addActionListener(e -> exportReport(false));
        exportBtns.add(pdfBtn);
        exportBtns.add(csvBtn);
        titleRow.add(exportBtns, BorderLayout.EAST);
        add(titleRow, BorderLayout.NORTH);

        JPanel bodyWrap = new JPanel(new BorderLayout());
        bodyWrap.setBackground(Theme.BG_CANVAS);

        JPanel filterPanel = new JPanel(new WrapLayout(FlowLayout.LEFT, 10, 6));
        filterPanel.setBackground(Theme.BG_HEADER);
        filterPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER_COLOR),
                BorderFactory.createEmptyBorder(4, 16, 8, 16)));
        fromDateField.setPreferredSize(new Dimension(108, 30));
        toDateField.setPreferredSize(new Dimension(108, 30));
        Theme.styleComboBox(teacherFilterBox);
        teacherFilterBox.setPreferredSize(new Dimension(185, 30));
        teacherFilterBox.setRenderer(Theme.styledComboRenderer(val -> {
            if (val instanceof Teacher t) return t.getFullName();
            return val != null ? val.toString() : "";
        }));

        filterPanel.add(Theme.fieldPair("From:", fromDateField));
        filterPanel.add(Theme.fieldPair("To:", toDateField));
        filterPanel.add(Theme.fieldPair("Teacher:", teacherFilterBox));

        JPanel filterBtns = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        filterBtns.setOpaque(false);
        JButton applyBtn = Theme.compactPrimaryButton("Apply");
        applyBtn.addActionListener(e -> computeAndRender());
        JButton resetBtn = Theme.compactSecondaryButton("Reset");
        resetBtn.addActionListener(e -> {
            fromDateField.setText("");
            toDateField.setText("");
            teacherFilterBox.setSelectedIndex(0);
            computeAndRender();
        });
        filterBtns.add(applyBtn);
        filterBtns.add(resetBtn);
        filterPanel.add(filterBtns);
        bodyWrap.add(filterPanel, BorderLayout.NORTH);
        bodyWrap.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                filterPanel.revalidate();
                bodyWrap.revalidate();
            }
        });

        // Vertically Scrollable Canvas so KPI cards & Analytics tables never collapse on 1040x680
        Theme.ScrollablePanel canvas = new Theme.ScrollablePanel();
        canvas.setLayout(new BoxLayout(canvas, BoxLayout.Y_AXIS));
        canvas.setBackground(Theme.BG_CANVAS);
        canvas.setBorder(BorderFactory.createEmptyBorder(16, 20, 20, 20));

        JPanel kpiRow = new JPanel(new GridLayout(1, 5, 12, 0));
        kpiRow.setOpaque(false);
        kpiRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        kpiRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
        kpiRow.add(kpiBox("Total Sessions", kpiTotalSessions, Theme.PRIMARY));
        kpiRow.add(kpiBox("Completed", kpiCompletedSessions, Theme.SUCCESS_DARK));
        kpiRow.add(kpiBox("Pending Reports", kpiPendingReports, Theme.WARNING));
        kpiRow.add(kpiBox("Locked Reports", kpiLockedReports, Theme.LINK_BLUE));
        kpiRow.add(kpiBox("Damaged Units", kpiDamagedUnits, Theme.DANGER));
        canvas.add(kpiRow);
        canvas.add(Box.createVerticalStrut(16));

        JTabbedPane tabs = new JTabbedPane();
        Theme.styleTabbedPane(tabs);
        tabs.setAlignmentX(Component.LEFT_ALIGNMENT);
        tabs.setPreferredSize(new Dimension(700, 620));
        tabs.setMinimumSize(new Dimension(400, 480));

        Theme.ScrollablePanel breakdownPanel = new Theme.ScrollablePanel();
        breakdownPanel.setLayout(new BoxLayout(breakdownPanel, BoxLayout.Y_AXIS));
        breakdownPanel.setBackground(Theme.BG_CANVAS);
        breakdownPanel.setBorder(BorderFactory.createEmptyBorder(12, 4, 8, 4));
        JPanel t1 = wrapTable("Sessions Conducted by Each Teacher", teacherModel, 185);
        JPanel t2 = wrapTable("Laboratory-Wise Session Statistics", labModel, 185);
        JPanel t3 = wrapTable("Monthly Session Report", monthlyModel, 175);
        JPanel t4 = wrapTable("Semester-Wise Session Report", semesterModel, 175);
        for (JPanel card : new JPanel[]{t1, t2, t3, t4}) {
            card.setAlignmentX(Component.LEFT_ALIGNMENT);
            card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));
            breakdownPanel.add(card);
            breakdownPanel.add(Box.createVerticalStrut(12));
        }

        tabs.addTab("Sessions & Trends", Theme.optimizeScrollPane(Theme.pageScrollPane(breakdownPanel), true));
        tabs.addTab("Equipment Usage", wrapTable("Equipment Usage Statistics", usageModel, 340));
        tabs.addTab("Damaged Stock", wrapTable("Damaged Equipment Statistics", damagedModel, 340));
        tabs.addTab("Pending Reports", wrapTable("Pending / Unlocked Session Reports", pendingModel, 340));

        canvas.add(tabs);

        bodyWrap.add(Theme.pageScrollPane(canvas), BorderLayout.CENTER);
        add(bodyWrap, BorderLayout.CENTER);
    }

    public void refreshData() {
        Object prevTeacher = teacherFilterBox.getSelectedItem();
        teacherFilterBox.removeAllItems();
        teacherFilterBox.addItem("All Teachers");
        for (Teacher t : context.authService().getAllTeachers()) {
            teacherFilterBox.addItem(t);
        }
        if (prevTeacher instanceof Teacher pt) {
            for (int i = 1; i < teacherFilterBox.getItemCount(); i++) {
                if (teacherFilterBox.getItemAt(i) instanceof Teacher item && item.getId().equals(pt.getId())) {
                    teacherFilterBox.setSelectedIndex(i);
                    break;
                }
            }
        }
        computeAndRender();
    }

    private void computeAndRender() {
        try {
            LocalDate from = fromDateField.getText().isBlank() ? null : LocalDate.parse(fromDateField.getText().trim());
            LocalDate to = toDateField.getText().isBlank() ? null : LocalDate.parse(toDateField.getText().trim());
            if (from != null && to != null && to.isBefore(from)) {
                Theme.showError(this, "'To' date cannot be before 'From' date.");
                return;
            }
            String teacherId = teacherFilterBox.getSelectedItem() instanceof Teacher t ? t.getId() : null;
            currentSummary = context.analyticsService().generateAnalytics(from, to, teacherId);

            kpiTotalSessions.setText(String.valueOf(currentSummary.totalSessions()));
            kpiCompletedSessions.setText(String.valueOf(currentSummary.completedSessions()));
            kpiPendingReports.setText(String.valueOf(currentSummary.pendingReportsCount()));
            kpiLockedReports.setText(String.valueOf(currentSummary.lockedReportsCount()));
            kpiDamagedUnits.setText(String.valueOf(currentSummary.totalDamagedInventoryUnits()));

            fillMapTable(teacherModel, currentSummary.sessionsByTeacher());
            fillMapTable(labModel, currentSummary.sessionsByLaboratory());
            fillMapTable(monthlyModel, currentSummary.monthlySessionCounts());
            fillMapTable(semesterModel, currentSummary.semesterSessionCounts());

            usageModel.setRowCount(0);
            for (EquipmentUsageStat s : currentSummary.equipmentUsageStats().values()) {
                usageModel.addRow(new Object[]{
                        s.equipmentId(), s.equipmentName(), s.labCode(),
                        s.requestCount(), s.totalUnitsLent(), s.damagedUnits()
                });
            }

            damagedModel.setRowCount(0);
            for (DamagedEquipmentStat d : currentSummary.damagedEquipmentStats()) {
                damagedModel.addRow(new Object[]{
                        d.equipmentId(), d.equipmentName(), d.labCode(),
                        d.currentCondition().getDisplayName(), d.damagedUnitsInStock(), d.reportedDamageIncidents()
                });
            }

            pendingModel.setRowCount(0);
            for (PendingReportItem p : currentSummary.pendingSessionReports()) {
                pendingModel.addRow(new Object[]{
                        p.sessionId(), p.sessionDate(), p.labCode(),
                        p.teacherName(), p.subjectAndExperiment(), p.reportStatus()
                });
            }
        } catch (Exception ex) {
            Theme.showError(this, "Invalid filter input: " + ex.getMessage());
        }
    }

    private void exportReport(boolean asPdf) {
        if (currentSummary == null) {
            computeAndRender();
        }
        JFileChooser chooser = new JFileChooser(new File("exports"));
        chooser.setSelectedFile(new File(asPdf ? "Consolidated_Lab_Report.pdf" : "Consolidated_Lab_Report.csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try {
            Path dest = chooser.getSelectedFile().toPath();
            if (asPdf) {
                context.pdfExporter().exportConsolidatedAnalytics(currentSummary, dest);
            } else {
                context.csvExporter().exportConsolidatedAnalytics(currentSummary, dest);
            }
            Theme.showInfo(this, "Consolidated report exported to:\n" + dest.toAbsolutePath());
        } catch (Exception ex) {
            Theme.showError(this, ex);
        }
    }

    private static void fillMapTable(DefaultTableModel model, Map<String, Long> data) {
        model.setRowCount(0);
        for (Map.Entry<String, Long> e : data.entrySet()) {
            model.addRow(new Object[]{e.getKey(), e.getValue()});
        }
    }

    private static JPanel wrapTable(String title, DefaultTableModel model, int prefHeight) {
        Theme.RoundedPanel card = Theme.roundedCard(14, 16);
        card.setPreferredSize(new Dimension(320, prefHeight));
        JLabel lbl = new JLabel(title);
        lbl.setFont(Theme.FONT_BOLD);
        lbl.setForeground(Theme.TEXT_MAIN);
        card.add(lbl, BorderLayout.NORTH);
        JTable tbl = new JTable(model);
        Theme.styleTable(tbl);
        card.add(Theme.wrapTableScrollPane(tbl), BorderLayout.CENTER);
        return card;
    }

    private static JPanel kpiBox(String title, JLabel valLabel, Color accent) {
        Theme.RoundedPanel card = new Theme.RoundedPanel(12, Theme.BG_CARD, Theme.BORDER_COLOR);
        card.setLayout(new BorderLayout(4, 4));
        card.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        JLabel t = new JLabel(title);
        t.setFont(Theme.FONT_SMALL_BOLD);
        t.setForeground(Theme.TEXT_MUTED);
        valLabel.setFont(new Font(Theme.UI_FONT_FAMILY, Font.BOLD, 24));
        valLabel.setForeground(accent);
        card.add(t, BorderLayout.NORTH);
        card.add(valLabel, BorderLayout.CENTER);
        return card;
    }

    private static DefaultTableModel nonEditableModel(String... cols) {
        return new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }
}
