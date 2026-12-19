package com.campuslab.ui;

import com.campuslab.model.LabFaculty;
import com.campuslab.model.User;
import com.campuslab.service.AppContext;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.function.Consumer;

/**
 * Built-in User Guide, Live Session Navigation Walkthrough, and Constraint Reference.
 */
public class HelpPanel extends JPanel {
    private final AppContext context;
    private final Consumer<String> navigator;

    private final JLabel accountScopePill = Theme.statusPill("Account Guide", Theme.PILL_BLUE_BG, Theme.PILL_BLUE_FG);

    public HelpPanel(AppContext context, Consumer<String> navigator) {
        this.context = context;
        this.navigator = navigator;
        setLayout(new BorderLayout());
        setBackground(Theme.BG_APP);
        buildUi();
        refreshData();
    }

    private void buildUi() {
        // Header strip
        JPanel header = new JPanel(new BorderLayout(12, 8));
        header.setBackground(Theme.BG_HEADER);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER_COLOR),
                new EmptyBorder(14, 22, 14, 22)));

        JPanel titleCol = new JPanel();
        titleCol.setLayout(new BoxLayout(titleCol, BoxLayout.Y_AXIS));
        titleCol.setOpaque(false);

        JPanel titleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        titleRow.setOpaque(false);
        titleRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel iconLbl = new JLabel(IconFactory.vectorIcon(IconFactory.Kind.HELP, 18, Theme.PRIMARY));
        JLabel title = new JLabel("Help & Live Session Guide");
        title.setFont(Theme.FONT_HERO);
        title.setForeground(Theme.TEXT_MAIN);
        titleRow.add(iconLbl);
        titleRow.add(title);
        titleRow.add(accountScopePill);

        JLabel sub = new JLabel("Walkthrough for Live Sessions, account-scoped charts, and constraints.");
        sub.setFont(Theme.FONT_BODY);
        sub.setForeground(Theme.TEXT_SECONDARY);
        sub.setBorder(new EmptyBorder(4, 0, 0, 0));
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        titleCol.add(titleRow);
        titleCol.add(sub);
        header.add(titleCol, BorderLayout.CENTER);

        JPanel quickNav = new JPanel(new WrapLayout(FlowLayout.RIGHT, 6, 4));
        quickNav.setOpaque(false);
        JButton openLiveBtn = Theme.compactSuccessButton("Live Room");
        openLiveBtn.addActionListener(e -> navigator.accept("LIVE_ROOM"));
        JButton goSessionsBtn = Theme.compactPrimaryButton("Sessions");
        goSessionsBtn.addActionListener(e -> navigator.accept("SESSIONS"));
        JButton goInvBtn = Theme.compactSecondaryButton("Inventory");
        goInvBtn.addActionListener(e -> navigator.accept("EQUIPMENT"));
        quickNav.add(openLiveBtn);
        quickNav.add(goSessionsBtn);
        quickNav.add(goInvBtn);
        header.add(quickNav, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);

        // Scrollable Guide Body
        Theme.ScrollablePanel canvas = new Theme.ScrollablePanel();
        canvas.setLayout(new BoxLayout(canvas, BoxLayout.Y_AXIS));
        canvas.setBackground(Theme.BG_CANVAS);
        canvas.setBorder(new EmptyBorder(18, 22, 24, 22));

        // Section 1: Step-by-step Live Sessions
        canvas.add(sectionTitle("1. How to Navigate & Run Live Sessions",
                "Follow these 6 steps to launch a classroom/lab counter session, lend equipment, and finalize reports."));
        canvas.add(Box.createVerticalStrut(10));

        JPanel stepsGrid = new JPanel(new GridLayout(0, 2, 12, 12));
        stepsGrid.setOpaque(false);
        stepsGrid.setAlignmentX(Component.LEFT_ALIGNMENT);

        stepsGrid.add(stepCard("STEP 1", "Start or Enter a Session", Theme.PRIMARY,
                "Open Sessions in the sidebar to see sessions scoped to your account. "
                        + "Teachers click '+ Start Live Session' to go live immediately, or double-click a Planned/Active card (or click 'Enter / Go Live')."));
        stepsGrid.add(stepCard("STEP 2", "Join / Switch Active Rooms", Theme.LIVE_TEAL,
                "Click Live Room (shows your active room count). Use the top 'Session' dropdown to switch active rooms, or click '+ Start Live Session' / 'Plan a Session' when empty."));
        stepsGrid.add(stepCard("STEP 3", "Add Co-Teachers & Assistants", Theme.LINK_BLUE,
                "Inside Live Room, participating teachers and assigned lab faculty click '+ Add Teacher / Assistant' to add colleagues to the room, or 'Remove Selected' to update roster."));
        stepsGrid.add(stepCard("STEP 4", "Issue Equipment at Counter", Theme.LIVE_TEAL,
                "In the left 'Laboratory Equipment Catalog' table, select an item to inspect stock & sub-parts. Set Qty (auto-capped at Available) and click '+ Issue Selected (1-Click)'."));
        stepsGrid.add(stepCard("STEP 5", "Record Return & Verify", Theme.WARNING,
                "Select an issued row in the right 'Live Counter Tray'. Teacher or Lab Faculty clicks 'Record Return', then Lab Faculty clicks 'Verify & Inspect' to record Condition & Damage."));
        stepsGrid.add(stepCard("STEP 6", "Complete & Export Report", Theme.PRIMARY,
                "Click 'End Session & Generate Report', log activities performed, and open Reports. Follow the 3-step flow (Draft -> Submitted -> Approved & Locked) and export PDF or CSV."));

        canvas.add(stepsGrid);
        canvas.add(Box.createVerticalStrut(18));

        // Section 2: Role Permissions & Account Scoping
        canvas.add(sectionTitle("2. Role Permissions & Account Scoping",
                "Every Overview chart, session card, and report is filtered to the signed-in account."));
        canvas.add(Box.createVerticalStrut(10));

        JPanel rolesRow = new JPanel(new GridLayout(1, 2, 12, 0));
        rolesRow.setOpaque(false);
        rolesRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        rolesRow.add(infoCard("Teacher Scope & Actions", Theme.LINK_BLUE,
                new String[]{
                        "Overview graphs show only your sessions by lab, equipment in your session labs, and your lending requests.",
                        "Create, plan, start, update activities, and complete sessions where you lead or co-teach.",
                        "Issue equipment in Live Room, submit lending requests, and log equipment returns.",
                        "Submit post-session draft reports for Lab Faculty inspection and approval."
                }));
        rolesRow.add(infoCard("Lab Faculty Scope & Actions", Theme.LIVE_TEAL,
                new String[]{
                        "Overview graphs show only your assigned labs (e.g., PHY-101, CHM-201), their sessions, and inventory.",
                        "Approve/reject pending requests, record checkouts, and verify returned condition/damage.",
                        "Manage apparatus, reassign stock between assigned labs (when idle), and toggle maintenance.",
                        "Approve & permanently lock submitted session reports and export Consolidated PDF/CSV."
                }));

        canvas.add(rolesRow);
        canvas.add(Box.createVerticalStrut(18));

        // Section 3: Table & Input Guardrails
        canvas.add(sectionTitle("3. Table & Data-Entry Constraints",
                "Built-in validation prevents invalid stock counts, conflicting statuses, or accidental edits."));
        canvas.add(Box.createVerticalStrut(10));

        JPanel guardRow = new JPanel(new GridLayout(1, 2, 12, 0));
        guardRow.setOpaque(false);
        guardRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        guardRow.add(infoCard("Inventory & Lending Validation", Theme.WARNING,
                new String[]{
                        "Numeric Spinners block letters/negative numbers and dynamically cap Quantity to current Available stock.",
                        "State-Synced Table Buttons auto-disable when no row is selected or the row's status cannot execute that action.",
                        "Equipment cannot be reassigned to another lab while Pending, Approved, Checked Out, or Unverified requests exist.",
                        "Condition cannot be marked Excellent while damaged units (> 0) remain in stock."
                }));
        guardRow.add(infoCard("Sessions, Reports & PDF Exports", Theme.PRIMARY,
                new String[]{
                        "Completed or cancelled sessions cannot re-enter the Live Room or revert back to Planned/Active.",
                        "Verified damaged counts automatically deduct from Good stock and update Available units across every view.",
                        "Approved reports lock permanently against edits to preserve audit integrity.",
                        "Use 'Inventory PDF' on Overview or 'Export Consolidated PDF' on Analytics for instant printable documents."
                }));

        canvas.add(guardRow);
        canvas.add(Box.createVerticalStrut(18));

        // Section 4: Shortcuts & Tips
        Theme.RoundedPanel shortcutCard = new Theme.RoundedPanel(12, Theme.BG_CARD, Theme.BORDER_COLOR);
        shortcutCard.setLayout(new BorderLayout(12, 8));
        shortcutCard.setBorder(new EmptyBorder(14, 16, 14, 16));
        shortcutCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel scTitle = new JLabel("Keyboard Shortcuts & Quick Tips");
        scTitle.setFont(Theme.FONT_HEADING);
        scTitle.setForeground(Theme.TEXT_MAIN);
        shortcutCard.add(scTitle, BorderLayout.NORTH);

        JPanel chips = new JPanel(new WrapLayout(FlowLayout.LEFT, 10, 6));
        chips.setOpaque(false);
        chips.add(shortcutChip("F1", "Open Help & Guide"));
        chips.add(shortcutChip("Ctrl + B", "Collapse / Expand Sidebar"));
        chips.add(shortcutChip("Enter (Search Bar)", "Jump to Matching Equipment"));
        chips.add(shortcutChip("Double-Click Session", "Enter Active / Planned Live Room"));
        chips.add(shortcutChip("Overview -> Refresh", "Re-sync Account Charts & Timestamp"));
        shortcutCard.add(chips, BorderLayout.CENTER);

        canvas.add(shortcutCard);

        add(Theme.pageScrollPane(canvas), BorderLayout.CENTER);
    }

    public void refreshData() {
        User current = context.authService().getCurrentUser();
        if (current == null) return;
        String role = current instanceof LabFaculty ? "Lab Faculty Scope" : "Teacher Scope";
        accountScopePill.setText(current.getFullName() + " • " + role);
    }

    private JPanel sectionTitle(String heading, String desc) {
        JPanel box = new JPanel();
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.setOpaque(false);
        box.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel h = new JLabel(heading);
        h.setFont(Theme.FONT_TITLE);
        h.setForeground(Theme.TEXT_MAIN);
        h.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel d = new JLabel(desc);
        d.setFont(Theme.FONT_SMALL);
        d.setForeground(Theme.TEXT_MUTED);
        d.setBorder(new EmptyBorder(2, 0, 0, 0));
        d.setAlignmentX(Component.LEFT_ALIGNMENT);

        box.add(h);
        box.add(d);
        return box;
    }

    private JPanel stepCard(String stepBadge, String title, Color accent, String bodyText) {
        Theme.RoundedPanel card = new Theme.RoundedPanel(12, Theme.BG_CARD, Theme.BORDER_COLOR);
        card.setLayout(new BorderLayout(8, 8));
        card.setBorder(new EmptyBorder(14, 16, 14, 16));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        top.setOpaque(false);
        Color badgeBg = new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 38);
        JLabel badge = Theme.statusPill(stepBadge, badgeBg, accent);
        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(Theme.FONT_BOLD);
        titleLbl.setForeground(Theme.TEXT_MAIN);
        top.add(badge);
        top.add(titleLbl);
        card.add(top, BorderLayout.NORTH);

        JTextArea area = new JTextArea(bodyText, 4, 24);
        area.setFont(Theme.FONT_BODY);
        area.setForeground(Theme.TEXT_SECONDARY);
        area.setOpaque(false);
        area.setEditable(false);
        area.setFocusable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(null);
        card.add(area, BorderLayout.CENTER);
        return card;
    }

    private JPanel infoCard(String title, Color accent, String[] bullets) {
        Theme.RoundedPanel card = new Theme.RoundedPanel(12, Theme.BG_CARD, Theme.BORDER_COLOR);
        card.setLayout(new BorderLayout(8, 10));
        card.setBorder(new EmptyBorder(14, 16, 14, 16));

        JPanel head = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        head.setOpaque(false);
        JPanel dot = new Theme.RoundedPanel(8, accent, accent);
        dot.setPreferredSize(new Dimension(8, 16));
        JLabel t = new JLabel(title);
        t.setFont(Theme.FONT_HEADING);
        t.setForeground(Theme.TEXT_MAIN);
        head.add(dot);
        head.add(t);
        card.add(head, BorderLayout.NORTH);

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < bullets.length; i++) {
            sb.append("• ").append(bullets[i]);
            if (i + 1 < bullets.length) sb.append("\n\n");
        }
        JTextArea area = new JTextArea(sb.toString(), 9, 24);
        area.setFont(Theme.FONT_BODY);
        area.setForeground(Theme.TEXT_SECONDARY);
        area.setOpaque(false);
        area.setEditable(false);
        area.setFocusable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(null);
        card.add(area, BorderLayout.CENTER);
        return card;
    }

    private JPanel shortcutChip(String key, String action) {
        Theme.RoundedPanel chip = new Theme.RoundedPanel(8, Theme.BG_SUBTLE, Theme.BORDER_COLOR);
        chip.setLayout(new FlowLayout(FlowLayout.LEFT, 8, 5));
        JLabel k = new JLabel(key);
        k.setFont(new Font(Font.MONOSPACED, Font.BOLD, 11));
        k.setForeground(Theme.PRIMARY);
        JLabel a = new JLabel(action);
        a.setFont(Theme.FONT_SMALL);
        a.setForeground(Theme.TEXT_MAIN);
        chip.add(k);
        chip.add(a);
        return chip;
    }
}
