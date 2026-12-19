package com.campuslab.ui;

import com.campuslab.model.*;
import com.campuslab.service.AppContext;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/**
 * Dark-Mode Dedicated Live Session Room ("Equipment Counter"):
 * - Clean Empty State when no live session is active
 * - Scrollable workspace so Equipment Shelf & Counter Tray tables never collapse vertically
 * - Refined Dark-Mode tables with rounded status pills and readable column widths
 */
public class LiveSessionRoomPanel extends JPanel {
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final AppContext context;
    private final Consumer<String> navigator;

    private final CardLayout stateCardLayout = new CardLayout();
    private final JPanel stateHost = new JPanel(stateCardLayout);

    // Empty State widgets
    private final JButton emptyStartLiveBtn = Theme.compactPrimaryButton("+ Start Live Session");
    private final JButton emptyPlanBtn = Theme.compactSecondaryButton("Plan a Session");
    private final DefaultTableModel plannedModel = new DefaultTableModel(
            new String[]{"Session ID", "Experiment Name", "Lab", "Date", "Time"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable plannedTable = new JTable(plannedModel);
    private final JButton launchPlannedBtn = Theme.compactSuccessButton("Launch Selected Planned Session");
    private final JPanel plannedBox = Theme.roundedCard(14, 16);

    // Active Room Header widgets
    private final JComboBox<LabSession> liveSessionSelector = new JComboBox<>();
    private final JLabel liveBadgeLabel = Theme.statusPill("LIVE • 00:00:00", Theme.PILL_TEAL_BG, Theme.PILL_TEAL_FG);
    private final JLabel roomTitleLabel = new JLabel("Live Session");
    private final JLabel roomLabPill = Theme.statusPill("LAB", Theme.PILL_BLUE_BG, Theme.PILL_BLUE_FG);
    private final JLabel participantsLabel = new JLabel("Teachers: -   |   Lab Assistants: -");

    private final JTextField eqSearchField = Theme.searchField(11, "Filter...");
    private final DefaultTableModel roomCatalogModel = new DefaultTableModel(
            new String[]{"ID", "Equipment", "Avail", "Condition", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable roomCatalogTable = new JTable(roomCatalogModel);

    private final JComboBox<LabFaculty> counterAssistantCombo = new JComboBox<>();
    private final JSpinner counterQtySpin = new JSpinner(new SpinnerNumberModel(1, 1, 50, 1));
    private final JTextField counterNotesField = new JTextField(14);

    private final DefaultTableModel counterTrayModel = new DefaultTableModel(
            new String[]{"Req ID", "Equipment", "Qty", "Status", "Confirmed By", "Time"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable counterTrayTable = new JTable(counterTrayModel);

    private final JTextArea liveActivitiesArea = new JTextArea(3, 40);

    private final JButton addTeacherBtn = Theme.compactSecondaryButton("+ Add Teacher");
    private final JButton addAssistantBtn = Theme.compactSecondaryButton("+ Add Lab Assistant");
    private final JButton quickLendOneBtn = Theme.compactSuccessButton("Quick Lend 1");
    private final JButton lendSelectedBtn = Theme.compactPrimaryButton("Lend Selected");
    private final JButton recordReturnBtn = Theme.compactSecondaryButton("Record Return");
    private final JButton verifyReturnBtn = Theme.compactSuccessButton("Verify Return");
    private final JButton saveActivitiesBtn = Theme.compactSecondaryButton("Save Notes");
    private final JButton endAndReportBtn = Theme.compactDangerButton("End Live Session");

    private String activeSessionId;
    private final Timer clockTimer;

    public LiveSessionRoomPanel(AppContext context, Consumer<String> navigator) {
        this.context = context;
        this.navigator = navigator;
        setLayout(new BorderLayout());
        setBackground(Theme.BG_CANVAS);

        stateHost.add(buildEmptyStateView(), "EMPTY");
        stateHost.add(buildActiveRoomView(), "ACTIVE");
        add(stateHost, BorderLayout.CENTER);

        this.clockTimer = new Timer(1000, e -> updateElapsedClock());
        this.clockTimer.start();
        refreshData();
    }

    public void openSession(String sessionId) {
        this.activeSessionId = sessionId;
        refreshData();
    }

    private JPanel buildEmptyStateView() {
        Theme.ScrollablePanel outer = new Theme.ScrollablePanel();
        outer.setLayout(new BorderLayout());
        outer.setBackground(Theme.BG_CANVAS);
        outer.setBorder(BorderFactory.createEmptyBorder(26, 28, 26, 28));

        Theme.RoundedPanel card = new Theme.RoundedPanel(16, Theme.BG_CARD, Theme.INPUT_BORDER);
        card.setLayout(new BorderLayout(0, 18));
        card.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setOpaque(false);

        JLabel pill = Theme.statusPill("NO LIVE SESSION ACTIVE", Theme.PILL_BLUE_BG, Theme.PILL_BLUE_FG);
        pill.setAlignmentX(Component.LEFT_ALIGNMENT);
        top.add(pill);
        top.add(Box.createVerticalStrut(12));

        JLabel h1 = new JLabel("Enter a Live Laboratory Counter");
        h1.setFont(new Font(Theme.UI_FONT_FAMILY, Font.BOLD, 21));
        h1.setForeground(Theme.TEXT_MAIN);
        h1.setAlignmentX(Component.LEFT_ALIGNMENT);
        top.add(h1);
        top.add(Box.createVerticalStrut(8));

        JTextArea desc = new JTextArea(
                "Start a live session immediately by entering its name, add Teachers & Lab Assistants, "
                        + "and lend equipment one item at a time at the counter.");
        desc.setEditable(false);
        desc.setFocusable(false);
        desc.setOpaque(false);
        desc.setLineWrap(true);
        desc.setWrapStyleWord(true);
        desc.setRows(2);
        desc.setFont(Theme.FONT_BODY);
        desc.setForeground(Theme.TEXT_MUTED);
        desc.setBorder(null);
        desc.setAlignmentX(Component.LEFT_ALIGNMENT);
        desc.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        top.add(desc);
        top.add(Box.createVerticalStrut(16));

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnRow.setOpaque(false);
        btnRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        emptyStartLiveBtn.addActionListener(e ->
                SessionDialogs.quickStartLiveSession(this, context, (c, id) -> openSession(id)));
        emptyPlanBtn.addActionListener(e -> SessionDialogs.planSession(this, context));
        btnRow.add(emptyStartLiveBtn);
        btnRow.add(emptyPlanBtn);
        top.add(btnRow);

        card.add(top, BorderLayout.NORTH);

        JLabel pTitle = new JLabel("Your Planned Sessions (Ready to Launch Live)");
        pTitle.setFont(Theme.FONT_HEADING);
        pTitle.setForeground(Theme.TEXT_MAIN);
        plannedBox.add(pTitle, BorderLayout.NORTH);

        Theme.styleTable(plannedTable);
        Theme.configureColumnWidths(plannedTable, 90, 210, 80, 96, 96);
        plannedTable.getColumnModel().getColumn(0).setCellRenderer(Theme.idCellRenderer());
        JScrollPane pScroll = Theme.wrapTableScrollPane(plannedTable);
        pScroll.setPreferredSize(new Dimension(480, 175));
        pScroll.setMinimumSize(new Dimension(300, 140));
        plannedBox.add(pScroll, BorderLayout.CENTER);

        JPanel pFoot = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 2));
        pFoot.setOpaque(false);
        launchPlannedBtn.addActionListener(e -> launchSelectedPlanned());
        pFoot.add(launchPlannedBtn);
        plannedBox.add(pFoot, BorderLayout.SOUTH);

        card.add(plannedBox, BorderLayout.CENTER);
        JPanel emptyStack = new JPanel();
        emptyStack.setLayout(new BoxLayout(emptyStack, BoxLayout.Y_AXIS));
        emptyStack.setOpaque(false);
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        emptyStack.add(card);
        emptyStack.add(Box.createVerticalStrut(10));

        JTextArea emptyHint = instructionLine(
                "Instructions: Start a live session or launch a planned one above, issue & return equipment at the counter, and click 'End Live Session' when done.");
        emptyHint.setBorder(BorderFactory.createEmptyBorder(2, 4, 0, 4));
        emptyStack.add(emptyHint);

        outer.add(emptyStack, BorderLayout.NORTH);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(Theme.BG_CANVAS);
        wrapper.add(Theme.pageScrollPane(outer), BorderLayout.CENTER);
        return wrapper;
    }

    private JPanel buildActiveRoomView() {
        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(Theme.BG_CANVAS);

        // Dark Top Header with 2 crisp GridBagLayout rows
        JPanel topHeader = new JPanel();
        topHeader.setLayout(new BoxLayout(topHeader, BoxLayout.Y_AXIS));
        topHeader.setBackground(Theme.BG_HEADER);
        topHeader.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER_COLOR));

        JPanel row1 = new JPanel(new GridBagLayout());
        row1.setBackground(Theme.BG_HEADER);
        row1.setBorder(BorderFactory.createEmptyBorder(12, 20, 10, 20));
        GridBagConstraints g1 = new GridBagConstraints();
        g1.gridy = 0;

        JPanel leftInfo = new JPanel(new BorderLayout(10, 0));
        leftInfo.setOpaque(false);
        roomTitleLabel.setFont(Theme.FONT_TITLE);
        roomTitleLabel.setForeground(Theme.TEXT_MAIN);
        roomTitleLabel.setMinimumSize(new Dimension(120, 26));
        leftInfo.add(liveBadgeLabel, BorderLayout.WEST);
        leftInfo.add(roomTitleLabel, BorderLayout.CENTER);
        leftInfo.add(roomLabPill, BorderLayout.EAST);

        g1.gridx = 0; g1.weightx = 1.0; g1.fill = GridBagConstraints.HORIZONTAL;
        g1.insets = new Insets(0, 0, 0, 12); g1.anchor = GridBagConstraints.WEST;
        row1.add(leftInfo, g1);

        JPanel rightActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightActions.setOpaque(false);
        Theme.styleComboBox(liveSessionSelector);
        liveSessionSelector.setPreferredSize(new Dimension(190, 32));
        liveSessionSelector.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof LabSession ls) {
                    String title = ls.getExperimentTitle();
                    if (title.length() > 18) title = title.substring(0, 16) + "..";
                    setText(ls.getId() + " — " + title);
                }
                return this;
            }
        });
        liveSessionSelector.addActionListener(e -> {
            LabSession sel = (LabSession) liveSessionSelector.getSelectedItem();
            if (sel != null && !sel.getId().equals(activeSessionId)) {
                activeSessionId = sel.getId();
                loadActiveSessionDetails();
            }
        });
        rightActions.add(liveSessionSelector);
        g1.gridx = 1; g1.weightx = 0; g1.fill = GridBagConstraints.NONE;
        g1.insets = new Insets(0, 0, 0, 0); g1.anchor = GridBagConstraints.EAST;
        row1.add(rightActions, g1);
        topHeader.add(row1);

        JPanel row2 = new JPanel(new GridBagLayout());
        row2.setBackground(Theme.BG_CARD);
        row2.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER_COLOR),
                BorderFactory.createEmptyBorder(7, 20, 7, 20)));
        GridBagConstraints g2 = new GridBagConstraints();
        g2.gridy = 0;

        participantsLabel.setFont(Theme.FONT_BODY);
        participantsLabel.setForeground(Theme.TEXT_MUTED);
        participantsLabel.setMinimumSize(new Dimension(120, 22));
        g2.gridx = 0; g2.weightx = 1.0; g2.fill = GridBagConstraints.HORIZONTAL;
        g2.insets = new Insets(0, 0, 0, 12); g2.anchor = GridBagConstraints.WEST;
        row2.add(participantsLabel, g2);

        JPanel partBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        partBtns.setOpaque(false);
        addTeacherBtn.addActionListener(e -> addParticipantDialog(true));
        addAssistantBtn.addActionListener(e -> addParticipantDialog(false));
        partBtns.add(addTeacherBtn);
        partBtns.add(addAssistantBtn);
        g2.gridx = 1; g2.weightx = 0; g2.fill = GridBagConstraints.NONE;
        g2.insets = new Insets(0, 0, 0, 0); g2.anchor = GridBagConstraints.EAST;
        row2.add(partBtns, g2);
        topHeader.add(row2);

        root.add(topHeader, BorderLayout.NORTH);

        // Scrollable Workspace Canvas (tracks viewport width, guarantees tables never collapse vertically)
        Theme.ScrollablePanel canvas = new Theme.ScrollablePanel();
        canvas.setLayout(new BoxLayout(canvas, BoxLayout.Y_AXIS));
        canvas.setBackground(Theme.BG_CANVAS);
        canvas.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        // Left Card: Lab Equipment Shelf
        Theme.RoundedPanel shelfCard = Theme.roundedCard(14, 16);

        JPanel shelfHeader = new JPanel(new BorderLayout(8, 0));
        shelfHeader.setOpaque(false);
        JLabel shelfTitle = new JLabel("1. Lab Equipment Shelf");
        shelfTitle.setFont(Theme.FONT_HEADING);
        shelfTitle.setForeground(Theme.TEXT_MAIN);
        shelfHeader.add(shelfTitle, BorderLayout.CENTER);

        JPanel searchWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        searchWrap.setOpaque(false);
        eqSearchField.setPreferredSize(new Dimension(115, 30));
        eqSearchField.addActionListener(e -> loadCatalogRows());
        JButton findBtn = Theme.compactSecondaryButton("Find");
        findBtn.addActionListener(e -> loadCatalogRows());
        searchWrap.add(eqSearchField);
        searchWrap.add(findBtn);
        searchWrap.setMinimumSize(searchWrap.getPreferredSize());
        shelfHeader.add(searchWrap, BorderLayout.EAST);
        shelfCard.add(shelfHeader, BorderLayout.NORTH);

        Theme.styleTable(roomCatalogTable);
        roomCatalogTable.setRowHeight(48);
        Theme.configureColumnWidths(roomCatalogTable, 90, 190, 62, 92, 108);
        roomCatalogTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        roomCatalogTable.getColumnModel().getColumn(0).setCellRenderer(Theme.idCellRenderer());
        roomCatalogTable.getColumnModel().getColumn(1).setCellRenderer(Theme.twoLineCellRenderer());
        roomCatalogTable.getColumnModel().getColumn(3).setCellRenderer(Theme.statusCellRenderer());
        roomCatalogTable.getColumnModel().getColumn(4).setCellRenderer(Theme.statusCellRenderer());
        roomCatalogTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) syncCatalogSelectionState();
        });
        JScrollPane catalogScroll = Theme.wrapTableScrollPane(roomCatalogTable);
        catalogScroll.setMinimumSize(new Dimension(260, 195));
        catalogScroll.setPreferredSize(new Dimension(440, 215));
        shelfCard.add(catalogScroll, BorderLayout.CENTER);

        Theme.RoundedPanel checkoutBox = new Theme.RoundedPanel(14, Theme.BG_SUBTLE, Theme.BORDER_COLOR);
        checkoutBox.setLayout(new GridBagLayout());
        checkoutBox.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        GridBagConstraints cb = new GridBagConstraints();
        cb.insets = new Insets(4, 4, 4, 6);
        cb.fill = GridBagConstraints.HORIZONTAL;

        Theme.styleComboBox(counterAssistantCombo);
        counterAssistantCombo.setPreferredSize(new Dimension(170, 30));
        Theme.styleSpinner(counterQtySpin);
        counterQtySpin.setPreferredSize(new Dimension(62, 30));
        Theme.styleTextField(counterNotesField, "Optional counter note...");
        counterNotesField.setPreferredSize(new Dimension(160, 30));

        cb.gridx = 0; cb.gridy = 0; cb.weightx = 0;
        checkoutBox.add(new JLabel("Assistant:"), cb);
        cb.gridx = 1; cb.weightx = 1.0;
        checkoutBox.add(counterAssistantCombo, cb);
        cb.gridx = 2; cb.weightx = 0;
        checkoutBox.add(new JLabel("Qty:"), cb);
        cb.gridx = 3; cb.weightx = 0;
        checkoutBox.add(counterQtySpin, cb);

        cb.gridx = 0; cb.gridy = 1; cb.weightx = 0;
        checkoutBox.add(new JLabel("Note:"), cb);
        cb.gridx = 1; cb.gridwidth = 3; cb.weightx = 1.0;
        checkoutBox.add(counterNotesField, cb);

        JPanel lendBtnsRow = new JPanel(new WrapLayout(FlowLayout.LEFT, 8, 2));
        lendBtnsRow.setOpaque(false);
        quickLendOneBtn.addActionListener(e -> lendFromCounter(true));
        lendSelectedBtn.addActionListener(e -> lendFromCounter(false));
        lendBtnsRow.add(quickLendOneBtn);
        lendBtnsRow.add(lendSelectedBtn);

        cb.gridx = 0; cb.gridy = 2; cb.gridwidth = 4; cb.weightx = 1.0;
        cb.insets = new Insets(6, 0, 0, 0);
        checkoutBox.add(lendBtnsRow, cb);
        shelfCard.add(checkoutBox, BorderLayout.SOUTH);

        // Right Card: Confirmed Counter Tray
        Theme.RoundedPanel trayCard = Theme.roundedCard(14, 16);
        JLabel trayTitle = new JLabel("2. Confirmed Counter Tray");
        trayTitle.setFont(Theme.FONT_HEADING);
        trayTitle.setForeground(Theme.TEXT_MAIN);
        trayCard.add(trayTitle, BorderLayout.NORTH);

        Theme.styleTable(counterTrayTable);
        Theme.configureColumnWidths(counterTrayTable, 84, 134, 48, 126, 118, 72);
        counterTrayTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        counterTrayTable.getColumnModel().getColumn(0).setCellRenderer(Theme.idCellRenderer());
        counterTrayTable.getColumnModel().getColumn(3).setCellRenderer(Theme.statusCellRenderer());
        counterTrayTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) syncTraySelectionState();
        });
        JScrollPane trayScroll = Theme.wrapTableScrollPane(counterTrayTable);
        trayScroll.setMinimumSize(new Dimension(260, 175));
        trayScroll.setPreferredSize(new Dimension(440, 240));
        trayCard.add(trayScroll, BorderLayout.CENTER);

        JPanel trayBtns = new JPanel(new WrapLayout(FlowLayout.LEFT, 8, 2));
        trayBtns.setOpaque(false);
        recordReturnBtn.addActionListener(e -> returnRow());
        verifyReturnBtn.addActionListener(e -> verifyRow());
        trayBtns.add(recordReturnBtn);
        trayBtns.add(verifyReturnBtn);
        trayCard.add(trayBtns, BorderLayout.SOUTH);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, shelfCard, trayCard);
        splitPane.setResizeWeight(0.5);
        Theme.styleSplitPane(splitPane);
        splitPane.setAlignmentX(Component.LEFT_ALIGNMENT);
        splitPane.setPreferredSize(new Dimension(760, 400));
        splitPane.setMinimumSize(new Dimension(560, 365));
        canvas.add(splitPane);
        canvas.add(Box.createVerticalStrut(14));

        // Bottom Live Notes & End Bar
        Theme.RoundedPanel bottomCard = Theme.roundedCard(12, 16);
        bottomCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        bottomCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 170));
        JLabel notesLbl = new JLabel("Live Session Activity Log & Observations");
        notesLbl.setFont(Theme.FONT_BOLD);
        notesLbl.setForeground(Theme.TEXT_MAIN);
        bottomCard.add(notesLbl, BorderLayout.NORTH);

        Theme.styleTextArea(liveActivitiesArea, true);
        JScrollPane actScroll = Theme.optimizeScrollPane(new JScrollPane(liveActivitiesArea), true);
        actScroll.setBorder(new Theme.RoundedBorder(Theme.INPUT_BORDER, 1f, 12, new Insets(2, 2, 2, 2)));
        actScroll.setPreferredSize(new Dimension(400, 68));
        bottomCard.add(actScroll, BorderLayout.CENTER);

        JPanel endBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        endBar.setOpaque(false);
        saveActivitiesBtn.addActionListener(e -> saveLiveActivities());
        endAndReportBtn.addActionListener(e -> endSessionAndGenerateReport());
        endBar.add(saveActivitiesBtn);
        endBar.add(endAndReportBtn);
        bottomCard.add(endBar, BorderLayout.SOUTH);

        canvas.add(bottomCard);
        canvas.add(Box.createVerticalStrut(10));

        JTextArea activeHint = instructionLine(
                "Instructions: Select equipment on the left to issue at the counter, record returns on the right, and click 'End Live Session' when finished.");
        activeHint.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 4));
        canvas.add(activeHint);

        root.add(Theme.pageScrollPane(canvas), BorderLayout.CENTER);
        return root;
    }

    private static JTextArea instructionLine(String text) {
        JTextArea area = new JTextArea(text);
        area.setEditable(false);
        area.setFocusable(false);
        area.setOpaque(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setRows(2);
        area.setFont(Theme.FONT_SMALL);
        area.setForeground(Theme.TEXT_MUTED);
        area.setAlignmentX(Component.LEFT_ALIGNMENT);
        area.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        return area;
    }

    public void refreshData() {
        User current = context.authService().getCurrentUser();
        if (current == null) return;

        boolean isTeacher = current instanceof Teacher;
        emptyStartLiveBtn.setVisible(isTeacher);
        emptyPlanBtn.setVisible(isTeacher);

        List<LabSession> liveSessions = context.sessionService().getActiveLiveSessionsForCurrentUser();
        liveSessionSelector.removeAllItems();
        for (LabSession s : liveSessions) {
            liveSessionSelector.addItem(s);
        }

        if (activeSessionId != null) {
            boolean stillLive = liveSessions.stream().anyMatch(s -> s.getId().equals(activeSessionId));
            if (!stillLive) {
                activeSessionId = liveSessions.isEmpty() ? null : liveSessions.get(0).getId();
            }
        } else if (!liveSessions.isEmpty()) {
            activeSessionId = liveSessions.get(0).getId();
        }

        if (activeSessionId == null) {
            populatePlannedEmptyState();
            stateCardLayout.show(stateHost, "EMPTY");
            return;
        }

        for (int i = 0; i < liveSessionSelector.getItemCount(); i++) {
            if (liveSessionSelector.getItemAt(i).getId().equals(activeSessionId)) {
                liveSessionSelector.setSelectedIndex(i);
                break;
            }
        }
        stateCardLayout.show(stateHost, "ACTIVE");
        loadActiveSessionDetails();
    }

    private void populatePlannedEmptyState() {
        plannedModel.setRowCount(0);
        Map<String, String> labMap = context.authService().getAllLaboratories().stream()
                .collect(Collectors.toMap(Laboratory::getId, Laboratory::getCode));
        List<LabSession> planned = context.sessionService().getSessionsForCurrentUser().stream()
                .filter(s -> s.getStatus() == SessionStatus.PLANNED)
                .toList();
        for (LabSession s : planned) {
            plannedModel.addRow(new Object[]{
                    s.getId(), s.getExperimentTitle(),
                    labMap.getOrDefault(s.getLaboratoryId(), s.getLaboratoryId()),
                    s.getSessionDate(), s.getStartTime() + "-" + s.getEndTime()
            });
        }
        plannedBox.setVisible(!planned.isEmpty());
    }

    private void launchSelectedPlanned() {
        int row = plannedTable.getSelectedRow();
        if (row < 0) {
            Theme.showError(this, "Select a planned session row to launch.");
            return;
        }
        String sesId = (String) plannedModel.getValueAt(row, 0);
        try {
            LabSession live = context.sessionService().startLiveSession(sesId);
            openSession(live.getId());
        } catch (Exception ex) {
            Theme.showError(this, ex);
        }
    }

    private void loadActiveSessionDetails() {
        User current = context.authService().getCurrentUser();
        boolean isTeacher = current instanceof Teacher;
        boolean isFaculty = current instanceof LabFaculty;

        verifyReturnBtn.setVisible(isFaculty);
        verifyReturnBtn.setEnabled(isFaculty);
        saveActivitiesBtn.setEnabled(isTeacher);
        endAndReportBtn.setEnabled(isTeacher);
        liveActivitiesArea.setEditable(isTeacher);

        if (activeSessionId == null) return;

        LabSession s = context.sessionService().getSessionById(activeSessionId);
        Laboratory lab = context.authService().getLaboratoryById(s.getLaboratoryId());

        String titleText = s.getId() + " — " + s.getExperimentTitle();
        if (titleText.length() > 44) titleText = titleText.substring(0, 42) + "..";
        roomTitleLabel.setText(titleText);
        roomTitleLabel.setToolTipText(s.getId() + " — " + s.getExperimentTitle());
        roomLabPill.setText(lab.getCode());

        Map<String, String> userMap = context.authService().getAllUsers().stream()
                .collect(Collectors.toMap(User::getId, User::getFullName));

        String teachersText = s.getParticipantTeacherIds().stream()
                .map(id -> userMap.getOrDefault(id, id))
                .collect(Collectors.joining(", "));
        String assistantsText = s.getAssignedAssistantIds().stream()
                .map(id -> userMap.getOrDefault(id, id))
                .collect(Collectors.joining(", "));
        participantsLabel.setText("Teachers: " + (teachersText.isBlank() ? "None" : teachersText)
                + "   |   Lab Assistants: " + (assistantsText.isBlank() ? "None" : assistantsText));

        counterAssistantCombo.removeAllItems();
        Set<String> candidateIds = new LinkedHashSet<>(s.getAssignedAssistantIds());
        for (LabFaculty lf : context.authService().getLabFacultyForLab(s.getLaboratoryId())) {
            candidateIds.add(lf.getId());
        }
        for (String fid : candidateIds) {
            User u = context.authService().getUserById(fid);
            if (u instanceof LabFaculty lf) {
                counterAssistantCombo.addItem(lf);
            }
        }

        liveActivitiesArea.setText(s.getActivitiesPerformed());
        updateElapsedClock();
        loadCatalogRows();
        loadCounterTrayRows();
        syncCatalogSelectionState();
        syncTraySelectionState();
    }

    private void syncCatalogSelectionState() {
        int row = roomCatalogTable.getSelectedRow();
        if (row < 0) {
            quickLendOneBtn.setEnabled(false);
            lendSelectedBtn.setEnabled(false);
            return;
        }
        String eqId = (String) roomCatalogModel.getValueAt(row, 0);
        try {
            Equipment eq = context.equipmentService().getEquipmentById(eqId);
            boolean canLend = eq.isAvailableForQuantity(1);
            quickLendOneBtn.setEnabled(canLend);
            lendSelectedBtn.setEnabled(canLend);
            int maxAvail = Math.max(1, eq.getAvailableQuantity());
            SpinnerNumberModel sm = (SpinnerNumberModel) counterQtySpin.getModel();
            sm.setMaximum(maxAvail);
            if ((Integer) counterQtySpin.getValue() > maxAvail) {
                counterQtySpin.setValue(maxAvail);
            }
        } catch (Exception ex) {
            quickLendOneBtn.setEnabled(false);
            lendSelectedBtn.setEnabled(false);
        }
    }

    private void syncTraySelectionState() {
        int row = counterTrayTable.getSelectedRow();
        if (row < 0) {
            recordReturnBtn.setEnabled(false);
            verifyReturnBtn.setEnabled(false);
            return;
        }
        String reqId = (String) counterTrayModel.getValueAt(row, 0);
        try {
            EquipmentRequest req = context.lendingService().getRequestById(reqId);
            RequestStatus st = req.getStatus();
            boolean isFaculty = context.authService().getCurrentUser() instanceof LabFaculty;
            recordReturnBtn.setEnabled(st == RequestStatus.CHECKED_OUT);
            verifyReturnBtn.setEnabled(isFaculty && st == RequestStatus.RETURNED);
        } catch (Exception ex) {
            recordReturnBtn.setEnabled(false);
            verifyReturnBtn.setEnabled(false);
        }
    }

    private void updateElapsedClock() {
        if (activeSessionId == null) return;
        try {
            LabSession s = context.sessionService().getSessionById(activeSessionId);
            LocalDateTime start = s.getLiveStartedAt();
            if (start == null) {
                liveBadgeLabel.setText("LIVE • 00:00:00");
                return;
            }
            Duration d = Duration.between(start, LocalDateTime.now());
            long secs = Math.max(0, d.getSeconds());
            liveBadgeLabel.setText(String.format("LIVE • %02d:%02d:%02d", secs / 3600, (secs % 3600) / 60, secs % 60));
        } catch (Exception ignored) {
        }
    }

    private void loadCatalogRows() {
        roomCatalogModel.setRowCount(0);
        if (activeSessionId == null) return;
        LabSession s = context.sessionService().getSessionById(activeSessionId);
        List<Equipment> eqList = context.equipmentService().searchAndFilter(
                eqSearchField.getText(), null, s.getLaboratoryId(), null, null);
        for (Equipment eq : eqList) {
            String sub = eq.getCategory().getDisplayName()
                    + (eq.getManufacturer().isBlank() ? "" : "  •  " + eq.getManufacturer());
            roomCatalogModel.addRow(new Object[]{
                    eq.getId(),
                    new Theme.TwoLineCell(eq.getName(), sub),
                    eq.getAvailableQuantity() + " / " + eq.getTotalQuantity(),
                    eq.getCondition().getDisplayName(),
                    eq.getStatus().getDisplayName()
            });
        }
    }

    private void loadCounterTrayRows() {
        counterTrayModel.setRowCount(0);
        if (activeSessionId == null) return;
        Map<String, String> eqMap = context.equipmentService().getAllEquipment().stream()
                .collect(Collectors.toMap(Equipment::getId, Equipment::getName));
        Map<String, String> userMap = context.authService().getAllUsers().stream()
                .collect(Collectors.toMap(User::getId, User::getFullName));

        for (EquipmentRequest r : context.lendingService().getRequestsBySession(activeSessionId)) {
            String confirmer = r.getCheckedOutByFacultyId() != null
                    ? userMap.getOrDefault(r.getCheckedOutByFacultyId(), r.getCheckedOutByFacultyId())
                    : (r.getReviewedByFacultyId() != null ? userMap.getOrDefault(r.getReviewedByFacultyId(), r.getReviewedByFacultyId()) : "-");
            String timeStr = r.getCheckedOutAt() != null
                    ? r.getCheckedOutAt().format(TIME_FMT)
                    : r.getRequestedAt().format(TIME_FMT);
            counterTrayModel.addRow(new Object[]{
                    r.getId(),
                    eqMap.getOrDefault(r.getEquipmentId(), r.getEquipmentId()),
                    r.getRequestedQuantity(),
                    r.getStatus().getDisplayName(),
                    confirmer,
                    timeStr
            });
        }
    }

    private void lendFromCounter(boolean singleUnit) {
        if (activeSessionId == null) return;
        int row = roomCatalogTable.getSelectedRow();
        if (row < 0) {
            Theme.showError(this, "Select an equipment item from the Lab Equipment Shelf first.");
            return;
        }
        String eqId = (String) roomCatalogModel.getValueAt(row, 0);
        int qty = singleUnit ? 1 : (Integer) counterQtySpin.getValue();
        LabFaculty assistant = (LabFaculty) counterAssistantCombo.getSelectedItem();
        String assistantId = assistant != null ? assistant.getId() : null;

        Equipment eq = context.equipmentService().getEquipmentById(eqId);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Confirm Counter Lending?\n\nEquipment: " + eq.getName() + " (" + eq.getId() + ")"
                        + "\nQuantity: " + qty
                        + "\nCounter Assistant: " + (assistant != null ? assistant.getFullName() : "Auto/Room Faculty"),
                "Confirm Equipment at Counter", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            EquipmentRequest req = context.lendingService().counterLendAndConfirm(
                    activeSessionId, eqId, qty, assistantId, counterNotesField.getText());
            counterNotesField.setText("");
            Theme.showInfo(this, "Confirmed & Issued " + eq.getName() + " x" + qty + " (" + req.getId() + ").");
        } catch (Exception ex) {
            Theme.showError(this, ex);
        }
    }

    private void returnRow() {
        int row = counterTrayTable.getSelectedRow();
        if (row < 0) {
            Theme.showError(this, "Select a checked-out item in the Counter Tray first.");
            return;
        }
        String reqId = (String) counterTrayModel.getValueAt(row, 0);
        String notes = JOptionPane.showInputDialog(this, "Return notes (optional):", "Returned at session counter");
        if (notes == null) return;
        try {
            context.lendingService().recordReturn(reqId, LocalDateTime.now(), notes);
            Theme.showInfo(this, "Return recorded for " + reqId + ".");
        } catch (Exception ex) {
            Theme.showError(this, ex);
        }
    }

    private void verifyRow() {
        int row = counterTrayTable.getSelectedRow();
        if (row < 0) {
            Theme.showError(this, "Select a returned item in the Counter Tray first.");
            return;
        }
        String reqId = (String) counterTrayModel.getValueAt(row, 0);
        EquipmentRequest r = context.lendingService().getRequestById(reqId);
        JComboBox<EquipmentCondition> condBox = new JComboBox<>(EquipmentCondition.values());
        Theme.styleComboBox(condBox);
        condBox.setSelectedItem(EquipmentCondition.GOOD);
        JSpinner dmgSpin = new JSpinner(new SpinnerNumberModel(0, 0, r.getRequestedQuantity(), 1));
        Theme.styleSpinner(dmgSpin);
        JTextField notesF = new JTextField(16);
        Theme.styleTextField(notesF);

        JPanel panel = new JPanel(new GridLayout(0, 2, 10, 8));
        panel.add(new JLabel("Returned Condition:")); panel.add(condBox);
        panel.add(new JLabel("Damaged/Missing Count:")); panel.add(dmgSpin);
        panel.add(new JLabel("Verification Notes:")); panel.add(notesF);

        int res = JOptionPane.showConfirmDialog(this, panel, "Verify Return — " + reqId,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) return;
        try {
            context.lendingService().verifyReturnedEquipment(
                    reqId, (EquipmentCondition) condBox.getSelectedItem(),
                    (Integer) dmgSpin.getValue(), notesF.getText());
            Theme.showInfo(this, "Return verified for " + reqId + ".");
        } catch (Exception ex) {
            Theme.showError(this, ex);
        }
    }

    private void addParticipantDialog(boolean isTeacher) {
        if (activeSessionId == null) return;
        LabSession session = context.sessionService().getSessionById(activeSessionId);
        Laboratory sessionLab = context.authService().getLaboratoryById(session.getLaboratoryId());
        String dept = sessionLab.getDepartment();

        JTabbedPane modeTabs = new JTabbedPane();
        Theme.styleTabbedPane(modeTabs);
        JComboBox<User> existingBox = new JComboBox<>();
        Theme.styleComboBox(existingBox);
        if (isTeacher) {
            for (Teacher t : context.authService().getAllTeachers()) {
                if (dept.equalsIgnoreCase(t.getDepartment())) {
                    existingBox.addItem(t);
                }
            }
        } else {
            for (LabFaculty lf : context.authService().getAllLabFaculty()) {
                if (dept.equalsIgnoreCase(lf.getDepartment()) || lf.canManageLab(session.getLaboratoryId())) {
                    existingBox.addItem(lf);
                }
            }
        }
        JPanel existingPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 14));
        existingPanel.add(new JLabel(isTeacher ? "Select Teacher (" + dept + "):" : "Select Lab Assistant (" + dept + "):"));
        existingPanel.add(existingBox);
        modeTabs.addTab("Select Existing", existingPanel);

        JTextField fullNameF = new JTextField(16);
        JTextField usernameF = new JTextField(16);
        JPasswordField passF = new JPasswordField("pass123", 16);
        JTextField emailF = new JTextField(16);
        JTextField deptF = new JTextField(dept, 16);
        deptF.setEditable(false);
        JTextField phoneF = new JTextField("9876500000", 16);
        JTextField extraF = new JTextField(isTeacher ? dept + " Practicals" : dept + " Lab Assistant", 16);
        Theme.styleTextField(fullNameF);
        Theme.styleTextField(usernameF);
        Theme.styleTextField(passF);
        Theme.styleTextField(emailF);
        Theme.styleTextField(deptF);
        Theme.styleTextField(phoneF);
        Theme.styleTextField(extraF);

        JPanel newPanel = new JPanel(new GridLayout(0, 2, 8, 6));
        newPanel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        newPanel.add(new JLabel("Full Name:")); newPanel.add(fullNameF);
        newPanel.add(new JLabel("Username:")); newPanel.add(usernameF);
        newPanel.add(new JLabel("Password:")); newPanel.add(passF);
        newPanel.add(new JLabel("Email:")); newPanel.add(emailF);
        newPanel.add(new JLabel("Department:")); newPanel.add(deptF);
        newPanel.add(new JLabel("Phone:")); newPanel.add(phoneF);
        newPanel.add(new JLabel(isTeacher ? "Subjects:" : "Designation:")); newPanel.add(extraF);
        modeTabs.addTab("Create & Add New", newPanel);

        int res = JOptionPane.showConfirmDialog(this, modeTabs,
                isTeacher ? "Add Teacher to Live Session " + session.getId() : "Add Lab Assistant to Live Session " + session.getId(),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) return;

        try {
            if (modeTabs.getSelectedIndex() == 0) {
                User sel = (User) existingBox.getSelectedItem();
                if (sel == null) {
                    Theme.showError(this, "No user selected.");
                    return;
                }
                if (isTeacher) {
                    context.sessionService().addTeacherToSession(session.getId(), sel.getId());
                } else {
                    context.sessionService().addAssistantToSession(session.getId(), sel.getId());
                }
                Theme.showInfo(this, sel.getFullName() + " added to live session " + session.getId() + ".");
            } else {
                String rawPwd = new String(passF.getPassword());
                if (isTeacher) {
                    Teacher created = context.authService().registerTeacher(
                            usernameF.getText(), rawPwd, fullNameF.getText(),
                            emailF.getText(), deptF.getText(), phoneF.getText(),
                            null, List.of(extraF.getText().split(",")));
                    context.sessionService().addTeacherToSession(session.getId(), created.getId());
                    Theme.showInfo(this, "Registered & added Teacher " + created.getFullName() + " to live session.");
                } else {
                    LabFaculty created = context.authService().registerLabAssistant(
                            usernameF.getText(), rawPwd, fullNameF.getText(),
                            emailF.getText(), deptF.getText(), phoneF.getText(),
                            extraF.getText(), Set.of(session.getLaboratoryId()));
                    context.sessionService().addAssistantToSession(session.getId(), created.getId());
                    Theme.showInfo(this, "Registered & added Lab Assistant " + created.getFullName()
                            + " (authorized for " + session.getLaboratoryId() + ").");
                }
            }
        } catch (Exception ex) {
            Theme.showError(this, ex);
        }
    }

    private void saveLiveActivities() {
        if (activeSessionId == null) return;
        try {
            context.sessionService().updateSessionActivitiesAndStatus(
                    activeSessionId, SessionStatus.ACTIVE, liveActivitiesArea.getText());
            Theme.showInfo(this, "Live session notes saved.");
        } catch (Exception ex) {
            Theme.showError(this, ex);
        }
    }

    private void endSessionAndGenerateReport() {
        if (activeSessionId == null) return;
        try {
            context.sessionService().markSessionCompleted(activeSessionId, liveActivitiesArea.getText());
            SessionReport report = context.reportService().generateOrGetReportForSession(activeSessionId);
            activeSessionId = null;
            Theme.showInfo(this, "Live session ended and report " + report.getId() + " generated!");
            navigator.accept("REPORTS");
        } catch (Exception ex) {
            Theme.showError(this, ex);
        }
    }
}
