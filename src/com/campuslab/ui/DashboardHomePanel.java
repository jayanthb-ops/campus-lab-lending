package com.campuslab.ui;

import com.campuslab.model.*;
import com.campuslab.service.AppContext;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/**
 * Uncluttered Dark-Mode Overview Dashboard featuring:
 * - Focused Header CTAs ("+ Start Live", "Plan Session", and active "Live Room" link)
 * - Spacious KPI Metric Cards with crisp vector icons and top accent highlights
 * - Stacked, animated InteractiveChartsPanel (no collapse/tab clutter)
 * - Clearly framed Laboratory Sessions table & Action Center
 */
public class DashboardHomePanel extends JPanel {
    private final AppContext context;
    private final Consumer<String> navigator;
    private final BiConsumer<String, String> liveRoomOpener;

    private final JLabel greetingLabel = new JLabel();
    private final JLabel subGreetingLabel = new JLabel();
    private final JButton startLiveHeroBtn = Theme.compactPrimaryButton("+ Start Live");
    private final JButton planHeroBtn = Theme.compactSecondaryButton("Plan Session");
    private final JButton enterLiveHeroBtn = Theme.compactSuccessButton("Live Room");

    private final JPanel kpiGrid = new JPanel(new GridLayout(1, 4, 16, 0));
    private final InteractiveChartsPanel chartsPanel;

    private final DefaultTableModel sessionsModel = new DefaultTableModel(
            new String[]{"ID", "Experiment / Session", "Lab", "Date", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable sessionsTable = new JTable(sessionsModel);
    private final DefaultListModel<String> actionQueueModel = new DefaultListModel<>();
    private final JList<String> actionQueueList = new JList<>(actionQueueModel);

    private String featuredLiveSessionId;

    public DashboardHomePanel(AppContext context, Consumer<String> navigator, BiConsumer<String, String> liveRoomOpener) {
        this.context = context;
        this.navigator = navigator;
        this.liveRoomOpener = liveRoomOpener;
        this.chartsPanel = new InteractiveChartsPanel(context);

        setLayout(new BorderLayout(0, 0));
        setBackground(Theme.BG_APP);
        buildUi();
        refreshData();
    }

    private void buildUi() {
        // Clean Dark Header Bar
        JPanel headerBar = new JPanel(new BorderLayout(12, 6));
        headerBar.setBackground(Theme.BG_HEADER);
        headerBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER_COLOR),
                BorderFactory.createEmptyBorder(10, 22, 10, 22)));

        JPanel titleStack = new JPanel(new GridLayout(2, 1, 0, 2));
        titleStack.setOpaque(false);
        greetingLabel.setFont(new Font(Theme.UI_FONT_FAMILY, Font.BOLD, 15));
        greetingLabel.setForeground(Theme.TEXT_MAIN);
        subGreetingLabel.setFont(Theme.FONT_SMALL);
        subGreetingLabel.setForeground(Theme.TEXT_MUTED);
        titleStack.add(greetingLabel);
        titleStack.add(subGreetingLabel);
        headerBar.add(titleStack, BorderLayout.CENTER);

        JPanel ctaBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 2));
        ctaBar.setOpaque(false);
        startLiveHeroBtn.addActionListener(e -> SessionDialogs.quickStartLiveSession(this, context, liveRoomOpener));
        planHeroBtn.addActionListener(e -> SessionDialogs.planSession(this, context));
        enterLiveHeroBtn.addActionListener(e -> {
            if (featuredLiveSessionId != null) {
                liveRoomOpener.accept("LIVE_ROOM", featuredLiveSessionId);
            }
        });

        ctaBar.add(startLiveHeroBtn);
        ctaBar.add(planHeroBtn);
        ctaBar.add(enterLiveHeroBtn);
        headerBar.add(ctaBar, BorderLayout.EAST);
        add(headerBar, BorderLayout.NORTH);

        // Airy Scrollable Dark Canvas Body
        Theme.ScrollablePanel canvas = new Theme.ScrollablePanel();
        canvas.setLayout(new BoxLayout(canvas, BoxLayout.Y_AXIS));
        canvas.setBackground(Theme.BG_CANVAS);
        canvas.setBorder(BorderFactory.createEmptyBorder(20, 24, 24, 24));

        kpiGrid.setOpaque(false);
        kpiGrid.setAlignmentX(Component.LEFT_ALIGNMENT);
        kpiGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 114));
        canvas.add(kpiGrid);
        canvas.add(Box.createVerticalStrut(18));

        chartsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        chartsPanel.setPreferredSize(new Dimension(700, 710));
        chartsPanel.setMinimumSize(new Dimension(400, 680));
        chartsPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 740));
        canvas.add(chartsPanel);
        canvas.add(Box.createVerticalStrut(18));

        // Full-width stacked cards: Laboratory Sessions above Action Center
        // Top card: Laboratory Sessions
        Theme.RoundedPanel sessionCard = Theme.roundedCard(16, 18);
        sessionCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        sessionCard.setPreferredSize(new Dimension(700, 285));
        sessionCard.setMinimumSize(new Dimension(400, 240));
        sessionCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 320));
        JPanel sTop = new JPanel(new BorderLayout());
        sTop.setOpaque(false);
        JLabel sTitle = new JLabel("Laboratory Sessions",
                IconFactory.vectorIcon(IconFactory.Kind.SESSIONS, 16, Theme.LINK_BLUE), SwingConstants.LEFT);
        sTitle.setIconTextGap(8);
        sTitle.setFont(Theme.FONT_HEADING);
        sTitle.setForeground(Theme.TEXT_MAIN);
        sTop.add(sTitle, BorderLayout.WEST);

        JButton openRoomBtn = Theme.compactSuccessButton("Enter Room");
        openRoomBtn.addActionListener(e -> openSelectedSessionRoom());
        sTop.add(openRoomBtn, BorderLayout.EAST);
        sessionCard.add(sTop, BorderLayout.NORTH);

        Theme.styleTable(sessionsTable);
        sessionsTable.setRowHeight(46);
        Theme.configureColumnWidths(sessionsTable, 90, 152, 86, 106, 102);
        Theme.lockColumnMinWidth(sessionsTable, 0, 88);
        Theme.lockColumnMinWidth(sessionsTable, 2, 82);
        Theme.lockColumnMinWidth(sessionsTable, 3, 102);
        Theme.lockColumnMinWidth(sessionsTable, 4, 96);
        sessionsTable.getColumnModel().getColumn(0).setCellRenderer(Theme.idCellRenderer());
        sessionsTable.getColumnModel().getColumn(1).setCellRenderer(Theme.twoLineCellRenderer());
        sessionsTable.getColumnModel().getColumn(4).setCellRenderer(Theme.statusCellRenderer());
        JScrollPane sScroll = Theme.wrapTableScrollPane(sessionsTable);
        sScroll.setMinimumSize(new Dimension(240, 180));
        sessionCard.add(sScroll, BorderLayout.CENTER);

        JPanel sFoot = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        sFoot.setOpaque(false);
        JButton allSesBtn = Theme.compactSecondaryButton("Session Board");
        allSesBtn.addActionListener(e -> navigator.accept("SESSIONS"));
        JButton eqBtn = Theme.compactSecondaryButton("Inventory");
        eqBtn.addActionListener(e -> navigator.accept("EQUIPMENT"));
        sFoot.add(allSesBtn);
        sFoot.add(eqBtn);
        sessionCard.add(sFoot, BorderLayout.SOUTH);
        canvas.add(sessionCard);
        canvas.add(Box.createVerticalStrut(18));

        // Bottom card: Action Queue (full width below Laboratory Sessions)
        Theme.RoundedPanel actionCard = Theme.roundedCard(16, 18);
        actionCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        actionCard.setPreferredSize(new Dimension(700, 250));
        actionCard.setMinimumSize(new Dimension(400, 210));
        actionCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 300));
        JLabel aTitle = new JLabel("Action Center & Pending Tasks",
                IconFactory.vectorIcon(IconFactory.Kind.SPARK, 16, Theme.LIVE_TEAL), SwingConstants.LEFT);
        aTitle.setIconTextGap(8);
        aTitle.setFont(Theme.FONT_HEADING);
        aTitle.setForeground(Theme.TEXT_MAIN);
        actionCard.add(aTitle, BorderLayout.NORTH);

        actionQueueList.setFont(Theme.FONT_BODY);
        actionQueueList.setBackground(Theme.BG_CARD);
        actionQueueList.setForeground(Theme.TEXT_MAIN);
        actionQueueList.setFixedCellHeight(42);
        actionQueueList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                JLabel lbl = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                String text = value == null ? "" : value.toString();
                lbl.setFont(Theme.FONT_BODY);
                lbl.setBackground(isSelected ? Theme.BG_ROW_SEL : (index % 2 == 0 ? Theme.BG_CARD : Theme.BG_ROW_ALT));
                lbl.setForeground(isSelected ? Color.WHITE : Theme.TEXT_MAIN);
                lbl.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.TABLE_GRID),
                        BorderFactory.createEmptyBorder(0, 14, 0, 14)));
                lbl.setToolTipText(text);
                return lbl;
            }
        });
        JScrollPane actionScroll = Theme.optimizeScrollPane(new JScrollPane(actionQueueList), true);
        actionScroll.setBorder(new Theme.RoundedBorder(Theme.BORDER_COLOR, 1f, 12, new Insets(2, 2, 2, 2)));
        actionScroll.getViewport().setBackground(Theme.BG_CARD);
        actionCard.add(actionScroll, BorderLayout.CENTER);

        JPanel quickBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        quickBar.setOpaque(false);
        JButton lendBtn = Theme.compactPrimaryButton("Lending Queue");
        lendBtn.addActionListener(e -> navigator.accept("LENDING"));
        JButton repBtn = Theme.compactSecondaryButton("Session Reports");
        repBtn.addActionListener(e -> navigator.accept("REPORTS"));
        JButton anaBtn = Theme.compactSecondaryButton("Analytics");
        anaBtn.addActionListener(e -> navigator.accept("ANALYTICS"));
        quickBar.add(lendBtn);
        quickBar.add(repBtn);
        quickBar.add(anaBtn);
        actionCard.add(quickBar, BorderLayout.SOUTH);
        canvas.add(actionCard);

        add(Theme.pageScrollPane(canvas), BorderLayout.CENTER);
    }

    public void refreshData() {
        User user = context.authService().getCurrentUser();
        if (user == null) return;

        greetingLabel.setText("Overview — " + user.getFullName());
        String todayStr = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, MMM dd, yyyy"));

        List<LabSession> mySessions = context.sessionService().getSessionsForCurrentUser();
        List<LabSession> liveSessions = context.sessionService().getActiveLiveSessionsForCurrentUser();
        featuredLiveSessionId = liveSessions.isEmpty() ? null : liveSessions.get(0).getId();

        boolean isTeacher = user instanceof Teacher;
        startLiveHeroBtn.setVisible(isTeacher);
        planHeroBtn.setVisible(isTeacher);
        enterLiveHeroBtn.setVisible(featuredLiveSessionId != null);
        if (featuredLiveSessionId != null) {
            enterLiveHeroBtn.setText("Live Room (" + featuredLiveSessionId + ")");
        }

        kpiGrid.removeAll();
        actionQueueModel.clear();

        if (isTeacher) {
            subGreetingLabel.setText(todayStr + "  •  Teacher Workspace (" + user.getDepartment() + ")");
            List<EquipmentRequest> reqs = context.lendingService().getRequestsForCurrentUser();
            List<SessionReport> reps = context.reportService().getReportsForCurrentUser();
            long checkedOut = reqs.stream().filter(r -> r.getStatus() == RequestStatus.CHECKED_OUT).count();
            long openReps = reps.stream().filter(r -> !r.isLocked()).count();

            kpiGrid.add(statCard("Live Sessions", String.valueOf(liveSessions.size()), Theme.LIVE_TEAL,
                    "Active lab rooms", IconFactory.Kind.LIVE_ROOM));
            kpiGrid.add(statCard("My Sessions", String.valueOf(mySessions.size()), Theme.LINK_BLUE,
                    "Planned & completed", IconFactory.Kind.SESSIONS));
            kpiGrid.add(statCard("Checked-Out Kits", String.valueOf(checkedOut), Theme.WARNING,
                    "Pending return", IconFactory.Kind.LENDING));
            kpiGrid.add(statCard("Open Reports", String.valueOf(openReps), Theme.DANGER,
                    "Draft / corrections", IconFactory.Kind.REPORTS));

            for (LabSession ls : liveSessions) {
                actionQueueModel.addElement("LIVE NOW: " + ls.getId() + " — " + ls.getExperimentTitle());
            }
            for (EquipmentRequest r : reqs) {
                if (r.getStatus() == RequestStatus.CHECKED_OUT) {
                    actionQueueModel.addElement("Return Due: " + r.getId() + " (" + r.getEquipmentId() + " x" + r.getRequestedQuantity() + ")");
                }
            }
            for (SessionReport rep : reps) {
                if (rep.getStatus() == ReportStatus.CORRECTIONS_REQUESTED) {
                    actionQueueModel.addElement("Corrections Requested on " + rep.getId() + ": " + rep.getFacultyFeedback());
                } else if (rep.getStatus() == ReportStatus.DRAFT) {
                    actionQueueModel.addElement("Draft Report ready to submit: " + rep.getId());
                }
            }
        } else if (user instanceof LabFaculty faculty) {
            subGreetingLabel.setText(todayStr + "  •  Lab Faculty (" + faculty.getAssignedLabIds().size() + " assigned labs)");
            List<EquipmentRequest> labReqs = context.lendingService().getRequestsForCurrentUser();
            List<SessionReport> labReps = context.reportService().getReportsForCurrentUser();
            long pendingApp = labReqs.stream().filter(r -> r.getStatus() == RequestStatus.PENDING).count();
            long toVerify = labReqs.stream().filter(r -> r.getStatus() == RequestStatus.RETURNED).count();
            long toReview = labReps.stream().filter(r -> r.getStatus() == ReportStatus.SUBMITTED).count();

            kpiGrid.add(statCard("Live Sessions", String.valueOf(liveSessions.size()), Theme.LIVE_TEAL,
                    "Active counters", IconFactory.Kind.LIVE_ROOM));
            kpiGrid.add(statCard("Pending Approvals", String.valueOf(pendingApp), Theme.WARNING,
                    "Lending requests", IconFactory.Kind.LENDING));
            kpiGrid.add(statCard("Returns to Verify", String.valueOf(toVerify), Theme.LINK_BLUE,
                    "Condition checks", IconFactory.Kind.INVENTORY));
            kpiGrid.add(statCard("Reports to Review", String.valueOf(toReview), Theme.DANGER,
                    "Approve & lock", IconFactory.Kind.REPORTS));

            for (LabSession ls : liveSessions) {
                actionQueueModel.addElement("LIVE COUNTER: " + ls.getId() + " — " + ls.getExperimentTitle());
            }
            for (EquipmentRequest r : labReqs) {
                if (r.getStatus() == RequestStatus.PENDING) {
                    actionQueueModel.addElement("Approve/Reject Request: " + r.getId() + " (" + r.getEquipmentId() + " x" + r.getRequestedQuantity() + ")");
                } else if (r.getStatus() == RequestStatus.RETURNED) {
                    actionQueueModel.addElement("Verify Returned Equipment: " + r.getId());
                }
            }
            for (SessionReport rep : labReps) {
                if (rep.getStatus() == ReportStatus.SUBMITTED) {
                    actionQueueModel.addElement("Review & Lock Report: " + rep.getId() + " (" + rep.getSessionId() + ")");
                }
            }
        }

        if (actionQueueModel.isEmpty()) {
            actionQueueModel.addElement("All caught up! No pending actions right now.");
        }

        Map<String, String> labMap = context.authService().getAllLaboratories().stream()
                .collect(Collectors.toMap(Laboratory::getId, Laboratory::getCode));
        sessionsModel.setRowCount(0);
        for (LabSession s : mySessions) {
            sessionsModel.addRow(new Object[]{
                    s.getId(),
                    new Theme.TwoLineCell(s.getExperimentTitle(), s.getSubjectCode() + "  •  " + s.getSubjectName()),
                    labMap.getOrDefault(s.getLaboratoryId(), s.getLaboratoryId()),
                    s.getSessionDate(),
                    s.getStatus() == SessionStatus.ACTIVE ? "LIVE" : s.getStatus().getDisplayName()
            });
        }

        chartsPanel.refreshCharts();
        kpiGrid.revalidate();
        kpiGrid.repaint();
    }

    private void openSelectedSessionRoom() {
        int row = sessionsTable.getSelectedRow();
        if (row >= 0) {
            String sesId = (String) sessionsModel.getValueAt(row, 0);
            LabSession s = context.sessionService().getSessionById(sesId);
            if (s.getStatus() == SessionStatus.COMPLETED || s.getStatus() == SessionStatus.CANCELLED) {
                Theme.showError(this, "Completed or cancelled sessions cannot enter the Live Room.");
                return;
            }
            if (s.getStatus() == SessionStatus.PLANNED) {
                int res = JOptionPane.showConfirmDialog(this,
                        "Start planned session " + s.getId() + " (" + s.getExperimentTitle() + ") LIVE now?",
                        "Start Live Session", JOptionPane.YES_NO_OPTION);
                if (res != JOptionPane.YES_OPTION) return;
                try {
                    context.sessionService().startLiveSession(s.getId());
                } catch (Exception ex) {
                    Theme.showError(this, ex);
                    return;
                }
            }
            liveRoomOpener.accept("LIVE_ROOM", s.getId());
        } else if (featuredLiveSessionId != null) {
            liveRoomOpener.accept("LIVE_ROOM", featuredLiveSessionId);
        } else {
            Theme.showError(this, "Select an active or planned session row first.");
        }
    }

    private JPanel statCard(String title, String value, Color accent, String subtitle, IconFactory.Kind iconKind) {
        Theme.RoundedPanel card = new Theme.RoundedPanel(12, Theme.BG_CARD, Theme.BORDER_COLOR);
        card.setLayout(new BorderLayout(6, 4));
        card.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);
        JLabel titleLbl = new JLabel(title.toUpperCase());
        titleLbl.setFont(Theme.FONT_SMALL_BOLD);
        titleLbl.setForeground(Theme.TEXT_MUTED);
        topRow.add(titleLbl, BorderLayout.WEST);
        topRow.add(new JLabel(IconFactory.vectorIcon(iconKind, 18, accent)), BorderLayout.EAST);

        JLabel valLbl = new JLabel(value);
        valLbl.setFont(new Font(Theme.UI_FONT_FAMILY, Font.BOLD, 28));
        valLbl.setForeground(Theme.TEXT_MAIN);

        JLabel subLbl = new JLabel(subtitle);
        subLbl.setFont(Theme.FONT_SMALL);
        subLbl.setForeground(accent);

        card.add(topRow, BorderLayout.NORTH);
        card.add(valLbl, BorderLayout.CENTER);
        card.add(subLbl, BorderLayout.SOUTH);
        return card;
    }
}
