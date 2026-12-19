package com.campuslab.ui;

import com.campuslab.model.*;
import com.campuslab.service.AppContext;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.stream.Collectors;

/**
 * Module 4 UI — SciNote-inspired Session Board (Cards + Table views),
 * with quick "Start Live Session" (asks for name & enters live room) and "Plan a Session".
 */
public class SessionPanel extends JPanel {
    private final AppContext context;
    private final BiConsumer<String, String> liveRoomOpener;

    private String tabScope = "ACTIVE_PLANNED"; // ACTIVE_PLANNED | ARCHIVED | ALL
    private String selectedSessionId;

    private final JButton activeTabBtn = tabButton("ACTIVE & PLANNED", true);
    private final JButton archivedTabBtn = tabButton("COMPLETED", false);
    private final JButton allTabBtn = tabButton("ALL SESSIONS", false);

    private final JButton startLiveBtn = Theme.compactPrimaryButton("+ Start Live");
    private final JButton planSessionBtn = Theme.compactSecondaryButton("Plan Session");
    private final JButton enterLiveBtn = Theme.compactSuccessButton("Enter Live Room");
    private final JButton linkEqBtn = Theme.compactSecondaryButton("Link Equipment");
    private final JButton updateActBtn = Theme.compactSecondaryButton("Record Activities");
    private final JButton completeBtn = Theme.compactDangerButton("End Live Session");

    private final JPanel cardsContainer = new JPanel(new WrapLayout(FlowLayout.LEFT, 16, 16));
    private final JTextArea detailArea = new JTextArea(4, 40);

    public SessionPanel(AppContext context, BiConsumer<String, String> liveRoomOpener) {
        this.context = context;
        this.liveRoomOpener = liveRoomOpener;
        setLayout(new BorderLayout(0, 0));
        setBackground(Theme.BG_APP);
        buildUi();
        refreshData();
    }

    private void buildUi() {
        // Dark top header (Title + Scope Tabs) kept completely separate from toolbar
        JPanel titleRow = new JPanel(new BorderLayout(12, 0));
        titleRow.setBackground(Theme.BG_HEADER);
        titleRow.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER_COLOR),
                BorderFactory.createEmptyBorder(14, 22, 10, 22)));
        JLabel title = new JLabel("Laboratory Sessions");
        title.setFont(Theme.FONT_HERO);
        title.setForeground(Theme.TEXT_MAIN);
        titleRow.add(title, BorderLayout.WEST);

        JPanel tabBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 0));
        tabBar.setBackground(Theme.BG_HEADER);
        activeTabBtn.addActionListener(e -> setTabScope("ACTIVE_PLANNED"));
        archivedTabBtn.addActionListener(e -> setTabScope("ARCHIVED"));
        allTabBtn.addActionListener(e -> setTabScope("ALL"));
        tabBar.add(activeTabBtn);
        tabBar.add(archivedTabBtn);
        tabBar.add(allTabBtn);
        titleRow.add(tabBar, BorderLayout.EAST);
        add(titleRow, BorderLayout.NORTH);

        JPanel bodyWrap = new JPanel(new BorderLayout());
        bodyWrap.setBackground(Theme.BG_CANVAS);

        JPanel toolbar = new JPanel(new WrapLayout(FlowLayout.LEFT, 8, 6));
        toolbar.setBackground(Theme.BG_HEADER);
        toolbar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER_COLOR),
                BorderFactory.createEmptyBorder(6, 16, 8, 16)));

        startLiveBtn.addActionListener(e -> SessionDialogs.quickStartLiveSession(this, context, liveRoomOpener));
        planSessionBtn.addActionListener(e -> SessionDialogs.planSession(this, context));
        enterLiveBtn.addActionListener(e -> enterSelectedLiveRoom());
        linkEqBtn.addActionListener(e -> openLinkEquipmentDialog());
        updateActBtn.addActionListener(e -> openUpdateActivitiesDialog());
        completeBtn.addActionListener(e -> endSelectedLiveSession());

        toolbar.add(startLiveBtn);
        toolbar.add(planSessionBtn);
        toolbar.add(enterLiveBtn);
        toolbar.add(linkEqBtn);
        toolbar.add(updateActBtn);
        toolbar.add(completeBtn);
        bodyWrap.add(toolbar, BorderLayout.NORTH);
        bodyWrap.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                toolbar.revalidate();
                bodyWrap.revalidate();
            }
        });

        // Cards-only Canvas
        cardsContainer.setBackground(Theme.BG_CANVAS);
        cardsContainer.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        JScrollPane cardsScroll = Theme.pageScrollPane(cardsContainer);
        bodyWrap.add(cardsScroll, BorderLayout.CENTER);
        add(bodyWrap, BorderLayout.CENTER);

        // Bottom Collapsible Detail Inspector (collapsed by default)
        JPanel detailCard = new JPanel(new BorderLayout(6, 6));
        detailCard.setBackground(Theme.BG_HEADER);
        detailCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER_COLOR),
                BorderFactory.createEmptyBorder(8, 20, 10, 20)));

        Theme.styleTextArea(detailArea, false);
        JScrollPane detScroll = Theme.optimizeScrollPane(new JScrollPane(detailArea), false);
        detScroll.setBorder(new Theme.RoundedBorder(Theme.BORDER_COLOR, 1f, 12, new Insets(2, 2, 2, 2)));
        detScroll.setPreferredSize(new Dimension(400, 102));
        detScroll.setVisible(false);

        JButton toggleInspectorBtn = new JButton("+ Selected Session Inspector");
        toggleInspectorBtn.setFont(Theme.FONT_BOLD);
        toggleInspectorBtn.setForeground(Theme.TEXT_MAIN);
        toggleInspectorBtn.setBackground(Theme.BG_HEADER);
        toggleInspectorBtn.setHorizontalAlignment(SwingConstants.LEFT);
        toggleInspectorBtn.setFocusPainted(false);
        toggleInspectorBtn.setBorderPainted(false);
        toggleInspectorBtn.setContentAreaFilled(false);
        toggleInspectorBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        toggleInspectorBtn.addActionListener(e -> {
            boolean show = !detScroll.isVisible();
            detScroll.setVisible(show);
            toggleInspectorBtn.setText((show ? "- " : "+ ") + "Selected Session Inspector");
            detailCard.revalidate();
            detailCard.repaint();
            revalidate();
            repaint();
        });

        detailCard.add(toggleInspectorBtn, BorderLayout.NORTH);
        detailCard.add(detScroll, BorderLayout.CENTER);
        add(detailCard, BorderLayout.SOUTH);
    }

    private void setTabScope(String scope) {
        this.tabScope = scope;
        styleTabButton(activeTabBtn, "ACTIVE_PLANNED".equals(scope));
        styleTabButton(archivedTabBtn, "ARCHIVED".equals(scope));
        styleTabButton(allTabBtn, "ALL".equals(scope));
        refreshData();
    }

    public void refreshData() {
        User user = context.authService().getCurrentUser();
        boolean isTeacher = user instanceof Teacher;
        startLiveBtn.setVisible(isTeacher);
        planSessionBtn.setVisible(isTeacher);
        linkEqBtn.setVisible(isTeacher);
        updateActBtn.setVisible(isTeacher);
        completeBtn.setVisible(isTeacher);

        cardsContainer.removeAll();
        if (user == null) return;

        Map<String, String> labMap = context.authService().getAllLaboratories().stream()
                .collect(Collectors.toMap(Laboratory::getId, Laboratory::getCode));

        List<LabSession> sessions = context.sessionService().getSessionsForCurrentUser().stream()
                .filter(s -> switch (tabScope) {
                    case "ACTIVE_PLANNED" -> s.getStatus() == SessionStatus.ACTIVE || s.getStatus() == SessionStatus.PLANNED;
                    case "ARCHIVED" -> s.getStatus() == SessionStatus.COMPLETED || s.getStatus() == SessionStatus.CANCELLED;
                    default -> true;
                })
                .toList();

        if (sessions.isEmpty()) {
            JLabel empty = new JLabel("No sessions here yet. Start a live session or plan a session above.");
            empty.setFont(Theme.FONT_HEADING);
            empty.setForeground(Theme.TEXT_MAIN);
            empty.setBorder(BorderFactory.createEmptyBorder(30, 20, 30, 20));
            cardsContainer.add(empty);
        }

        for (LabSession s : sessions) {
            cardsContainer.add(buildSessionCard(s, labMap));
        }

        if (selectedSessionId == null && !sessions.isEmpty()) {
            selectedSessionId = sessions.get(0).getId();
        }
        showSelectedDetails();
        cardsContainer.revalidate();
        cardsContainer.repaint();
    }

    private JPanel buildSessionCard(LabSession s, Map<String, String> labMap) {
        boolean isSelected = s.getId().equals(selectedSessionId);
        Theme.RoundedPanel card = new Theme.RoundedPanel(14, Theme.BG_CARD, isSelected ? Theme.PRIMARY : Theme.BORDER_COLOR);
        card.setLayout(new BorderLayout(8, 8));
        card.setPreferredSize(new Dimension(310, 180));
        card.setBorder(BorderFactory.createEmptyBorder(14, 16, 12, 16));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                selectedSessionId = s.getId();
                refreshData();
                if (e.getClickCount() == 2 && (s.getStatus() == SessionStatus.ACTIVE || s.getStatus() == SessionStatus.PLANNED)) {
                    enterSelectedLiveRoom();
                }
            }
        });

        // Top: Blue title + soft tag pill
        JPanel topRow = new JPanel(new BorderLayout(8, 0));
        topRow.setOpaque(false);
        JLabel titleLbl = new JLabel(s.getExperimentTitle());
        titleLbl.setFont(Theme.FONT_HEADING);
        titleLbl.setForeground(Theme.LINK_BLUE);
        titleLbl.setToolTipText(s.getExperimentTitle());
        topRow.add(titleLbl, BorderLayout.CENTER);

        JLabel tag = Theme.statusPill(labMap.getOrDefault(s.getLaboratoryId(), s.getLaboratoryId()),
                Theme.PILL_BLUE_BG, Theme.PILL_BLUE_FG);
        topRow.add(tag, BorderLayout.EAST);
        card.add(topRow, BorderLayout.NORTH);

        // Center: Metadata + Semantic Status Pill
        JPanel mid = new JPanel(new GridLayout(3, 1, 2, 4));
        mid.setOpaque(false);
        JLabel subLbl = new JLabel(s.getId() + "  •  " + s.getSubjectCode() + " " + s.getSubjectName());
        subLbl.setFont(Theme.FONT_SMALL);
        subLbl.setForeground(Theme.TEXT_MUTED);
        JLabel dateLbl = new JLabel("Date: " + s.getSessionDate() + "  (" + s.getStartTime() + ")");
        dateLbl.setFont(Theme.FONT_BODY);
        dateLbl.setForeground(Theme.TEXT_MAIN);

        JPanel pillWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        pillWrap.setOpaque(false);
        String statusText = s.getStatus() == SessionStatus.ACTIVE ? "LIVE — In Progress" : s.getStatus().getDisplayName();
        pillWrap.add(Theme.statusPill(statusText, Theme.pillBgForStatus(statusText), Theme.pillFgForStatus(statusText)));

        mid.add(subLbl);
        mid.add(dateLbl);
        mid.add(pillWrap);
        card.add(mid, BorderLayout.CENTER);

        // Footer: Bottom count strip + Enter button
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER_COLOR),
                BorderFactory.createEmptyBorder(8, 0, 0, 0)));

        JLabel counts = new JLabel("Teachers: " + s.getParticipantTeacherIds().size()
                + "  •  Asst: " + s.getAssignedAssistantIds().size()
                + "  •  Eq: " + s.getLinkedRequestIds().size());
        counts.setFont(Theme.FONT_SMALL);
        counts.setForeground(Theme.TEXT_MUTED);
        footer.add(counts, BorderLayout.WEST);

        if (s.getStatus() == SessionStatus.ACTIVE || s.getStatus() == SessionStatus.PLANNED) {
            JButton openBtn = Theme.statusPillButton(s.getStatus() == SessionStatus.ACTIVE ? "Enter Room" : "Go Live");
            openBtn.addActionListener(e -> {
                selectedSessionId = s.getId();
                enterSelectedLiveRoom();
            });
            footer.add(openBtn, BorderLayout.EAST);
        }
        card.add(footer, BorderLayout.SOUTH);
        return card;
    }

    private LabSession getSelectedSession() {
        if (selectedSessionId == null) {
            Theme.showError(this, "Please select a laboratory session card or row first.");
            return null;
        }
        try {
            return context.sessionService().getSessionById(selectedSessionId);
        } catch (Exception ex) {
            Theme.showError(this, "Select a valid session first.");
            return null;
        }
    }

    private void showSelectedDetails() {
        if (selectedSessionId == null) {
            detailArea.setText("Select a session card or table row to inspect details.");
            syncActionButtons(null);
            return;
        }
        try {
            LabSession s = context.sessionService().getSessionById(selectedSessionId);
            syncActionButtons(s);
            List<EquipmentRequest> reqs = context.lendingService().getRequestsBySession(s.getId());
            Map<String, String> userMap = context.authService().getAllUsers().stream()
                    .collect(Collectors.toMap(User::getId, User::getFullName));

            StringBuilder sb = new StringBuilder();
            sb.append(s.getId()).append(" — ").append(s.getExperimentTitle())
                    .append(" (").append(s.getStatus()).append(")\n");
            sb.append("Teachers: ").append(s.getParticipantTeacherIds().stream()
                    .map(id -> userMap.getOrDefault(id, id)).collect(Collectors.joining(", ")));
            sb.append("   |   Lab Assistants: ").append(s.getAssignedAssistantIds().isEmpty() ? "None" :
                    s.getAssignedAssistantIds().stream().map(id -> userMap.getOrDefault(id, id)).collect(Collectors.joining(", "))).append("\n");
            sb.append("Activities: ").append(s.getActivitiesPerformed().isBlank() ? "(Not recorded yet)" : s.getActivitiesPerformed()).append("\n");
            sb.append("Equipment Linked (").append(reqs.size()).append("): ");
            if (reqs.isEmpty()) {
                sb.append("None");
            } else {
                for (EquipmentRequest r : reqs) {
                    String eqName = context.equipmentService().getEquipmentById(r.getEquipmentId()).getName();
                    sb.append(r.getId()).append(" [").append(eqName).append(" x").append(r.getRequestedQuantity())
                            .append(" - ").append(r.getStatus()).append("]  ");
                }
            }
            detailArea.setText(sb.toString());
        } catch (Exception ex) {
            detailArea.setText("");
            syncActionButtons(null);
        }
    }

    private void syncActionButtons(LabSession s) {
        boolean canEnter = s != null && (s.getStatus() == SessionStatus.ACTIVE || s.getStatus() == SessionStatus.PLANNED);
        enterLiveBtn.setEnabled(canEnter);
        linkEqBtn.setEnabled(canEnter);
        updateActBtn.setEnabled(s != null);
        completeBtn.setEnabled(canEnter);
    }

    private void enterSelectedLiveRoom() {
        LabSession s = getSelectedSession();
        if (s == null) return;
        if (s.getStatus() == SessionStatus.COMPLETED || s.getStatus() == SessionStatus.CANCELLED) {
            Theme.showError(this, "Completed or cancelled sessions cannot enter the Live Room.");
            return;
        }
        if (s.getStatus() == SessionStatus.PLANNED) {
            try {
                context.sessionService().startLiveSession(s.getId());
            } catch (Exception ex) {
                Theme.showError(this, ex);
                return;
            }
        }
        liveRoomOpener.accept("LIVE_ROOM", s.getId());
    }

    private void openLinkEquipmentDialog() {
        LabSession s = getSelectedSession();
        if (s == null) return;

        List<Equipment> labEq = context.equipmentService().searchAndFilter(null, null, s.getLaboratoryId(), null, null);
        if (labEq.isEmpty()) {
            Theme.showError(this, "No equipment found in the session's laboratory.");
            return;
        }
        JComboBox<Equipment> eqBox = new JComboBox<>(labEq.toArray(new Equipment[0]));
        Theme.styleComboBox(eqBox);
        JSpinner qtySpin = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));
        Theme.styleSpinner(qtySpin);
        JTextField notesF = new JTextField(18);
        Theme.styleTextField(notesF);

        Runnable syncMax = () -> {
            Equipment sel = (Equipment) eqBox.getSelectedItem();
            if (sel != null) {
                int maxAvail = Math.max(1, sel.getAvailableQuantity());
                SpinnerNumberModel sm = (SpinnerNumberModel) qtySpin.getModel();
                sm.setMaximum(maxAvail);
                if ((Integer) qtySpin.getValue() > maxAvail) {
                    qtySpin.setValue(maxAvail);
                }
            }
        };
        eqBox.addActionListener(e -> syncMax.run());
        syncMax.run();

        JPanel panel = new JPanel(new GridLayout(0, 2, 10, 8));
        panel.add(new JLabel("Session:")); panel.add(new JLabel(s.getId() + " (" + s.getExperimentTitle() + ")"));
        panel.add(new JLabel("Equipment:")); panel.add(eqBox);
        panel.add(new JLabel("Quantity:")); panel.add(qtySpin);
        panel.add(new JLabel("Request Notes:")); panel.add(notesF);

        int res = JOptionPane.showConfirmDialog(this, panel, "Request & Link Equipment to Session",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) return;

        try {
            Equipment eq = (Equipment) eqBox.getSelectedItem();
            EquipmentRequest req = context.lendingService().requestEquipment(
                    s.getId(), eq.getId(), (Integer) qtySpin.getValue(), notesF.getText());
            Theme.showInfo(this, "Equipment request " + req.getId() + " created and linked to " + s.getId() + ".");
        } catch (Exception ex) {
            Theme.showError(this, ex);
        }
    }

    private void endSelectedLiveSession() {
        LabSession s = getSelectedSession();
        if (s == null) return;
        try {
            context.sessionService().markSessionCompleted(s.getId(), s.getActivitiesPerformed());
            Theme.showInfo(this, "Session " + s.getId() + " ended.");
        } catch (Exception ex) {
            Theme.showError(this, ex);
        }
    }

    private void openUpdateActivitiesDialog() {
        LabSession s = getSelectedSession();
        if (s == null) return;

        JComboBox<SessionStatus> statusBox = new JComboBox<>(SessionStatus.values());
        Theme.styleComboBox(statusBox);
        statusBox.setSelectedItem(s.getStatus());
        if (s.getStatus() == SessionStatus.COMPLETED || s.getStatus() == SessionStatus.CANCELLED) {
            statusBox.setEnabled(false);
        }
        JTextArea actArea = new JTextArea(s.getActivitiesPerformed(), 4, 28);
        actArea.setLineWrap(true);
        actArea.setWrapStyleWord(true);
        Theme.styleTextArea(actArea, true);

        JPanel panel = new JPanel(new BorderLayout(8, 8));
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Session Status:"));
        top.add(statusBox);
        panel.add(top, BorderLayout.NORTH);
        panel.add(Theme.optimizeScrollPane(new JScrollPane(actArea), false), BorderLayout.CENTER);

        int res = JOptionPane.showConfirmDialog(this, panel,
                "Update Session Activities — " + s.getId(),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) return;

        try {
            context.sessionService().updateSessionActivitiesAndStatus(
                    s.getId(), (SessionStatus) statusBox.getSelectedItem(), actArea.getText());
            Theme.showInfo(this, "Session " + s.getId() + " updated.");
        } catch (Exception ex) {
            Theme.showError(this, ex);
        }
    }

    private static JButton tabButton(String text, boolean active) {
        JButton btn = new JButton(text);
        btn.setFont(Theme.FONT_SMALL_BOLD);
        btn.setBackground(Theme.BG_HEADER);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        styleTabButton(btn, active);
        return btn;
    }

    private static void styleTabButton(JButton btn, boolean active) {
        btn.setForeground(active ? Theme.TEXT_MAIN : Theme.TEXT_MUTED);
        btn.setBorder(active
                ? BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 3, 0, Theme.PRIMARY),
                        BorderFactory.createEmptyBorder(6, 4, 6, 4))
                : BorderFactory.createEmptyBorder(6, 4, 9, 4));
    }
}
