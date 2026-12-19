package com.campuslab.ui;

import com.campuslab.model.User;
import com.campuslab.repository.DataChangeListener;
import com.campuslab.service.AppContext;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Dark-Mode Main Application Frame inspired by modern SaaS tools (Linear / Vercel):
 * - Clean 3-zone top header bar with brand badge, lab scope pill, global search, and user profile menu
 * - Tonal-layered collapsible navigation rail with smooth cubic ease-out width animation,
 *   grouped section headers, rounded active pills, live status dot/badge, and Ctrl/Cmd+B shortcut
 * - CardLayout workspace
 */
public class MainFrame extends JFrame implements DataChangeListener {
    private static final int RAIL_EXPANDED_W = 216;
    private static final int RAIL_COLLAPSED_W = 68;

    private final AppContext context;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);

    private final Map<String, RailNavButton> navItems = new LinkedHashMap<>();
    private final List<JLabel> sectionHeaders = new ArrayList<>();
    private String activeCardKey = "HOME";
    private boolean sidebarCollapsed = false;
    private int currentRailWidth = RAIL_EXPANDED_W;
    private Timer railAnimTimer;

    private final JPanel rail = new JPanel();
    private final JPanel railHeaderRow = new JPanel(new BorderLayout());
    private final JLabel railHeaderTitle = new JLabel("WORKSPACE");
    private final JButton collapseToggleBtn = new JButton();

    private final JTextField globalSearchField = Theme.searchField(14, "Search equipment...");

    private final DashboardHomePanel homePanel;
    private final LiveSessionRoomPanel liveRoomPanel;
    private final SessionPanel sessionPanel;
    private final EquipmentPanel equipmentPanel;
    private final LendingPanel lendingPanel;
    private final SessionReportPanel reportPanel;
    private final AnalyticsPanel analyticsPanel;
    private final SqlConsolePanel sqlConsolePanel;
    private final ProfilePanel profilePanel;

    public MainFrame(AppContext context, User loggedInUser) {
        super("CampusLab — " + loggedInUser.getDashboardTitle());
        this.context = context;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1360, 860);
        setMinimumSize(new Dimension(1040, 680));
        setLocationRelativeTo(null);

        this.homePanel = new DashboardHomePanel(context, this::showCard, this::openLiveRoomForSession);
        this.liveRoomPanel = new LiveSessionRoomPanel(context, this::showCard);
        this.sessionPanel = new SessionPanel(context, this::openLiveRoomForSession);
        this.equipmentPanel = new EquipmentPanel(context);
        this.lendingPanel = new LendingPanel(context);
        this.reportPanel = new SessionReportPanel(context);
        this.analyticsPanel = new AnalyticsPanel(context);
        this.sqlConsolePanel = new SqlConsolePanel(context);
        this.profilePanel = new ProfilePanel(context, this::logout);

        context.dataStore().addChangeListener(this);
        buildUi();
        registerShortcuts();
        updateHeaderAndNavBadges();
        showCard("HOME");
    }

    private void registerShortcuts() {
        JRootPane rp = getRootPane();
        int mask = Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx();
        rp.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_B, mask), "toggleSidebar");
        rp.getActionMap().put("toggleSidebar", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                toggleSidebar();
            }
        });
    }

    private void buildUi() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BG_APP);

        // 1. Dark Mode 3-zone Top Header Bar (Logo Left, Search Center, Profile Top-Right)
        JPanel topBar = new JPanel(new GridBagLayout());
        topBar.setBackground(Theme.BG_HEADER);
        topBar.setPreferredSize(new Dimension(0, 58));
        topBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER_COLOR),
                BorderFactory.createEmptyBorder(8, 18, 8, 18)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;

        JButton brandBtn = new JButton("CampusLab", IconFactory.brandLogoIcon(30));
        brandBtn.setFont(new Font(Theme.UI_FONT_FAMILY, Font.BOLD, 17));
        brandBtn.setForeground(Theme.TEXT_MAIN);
        brandBtn.setIconTextGap(10);
        brandBtn.setContentAreaFilled(false);
        brandBtn.setBorderPainted(false);
        brandBtn.setFocusPainted(false);
        brandBtn.setOpaque(false);
        brandBtn.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 8));
        brandBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        brandBtn.setToolTipText("Go to Overview");
        brandBtn.addActionListener(e -> showCard("HOME"));

        JPanel leftZone = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        leftZone.setOpaque(false);
        leftZone.setPreferredSize(new Dimension(175, 38));
        leftZone.add(brandBtn);

        gbc.gridx = 0;
        gbc.weightx = 1.0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 0, 12);
        topBar.add(leftZone, gbc);

        globalSearchField.setMinimumSize(new Dimension(200, 36));
        globalSearchField.setPreferredSize(new Dimension(280, 36));
        globalSearchField.setMaximumSize(new Dimension(340, 36));
        globalSearchField.setToolTipText("Search equipment catalog (press Enter)");
        globalSearchField.addActionListener(e -> triggerGlobalEquipmentSearch());

        gbc.gridx = 1;
        gbc.weightx = 0.0;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.fill = GridBagConstraints.NONE;
        gbc.insets = new Insets(0, 8, 0, 8);
        topBar.add(globalSearchField, gbc);

        JButton profileTopBtn = Theme.compactSecondaryButton("My Profile");
        profileTopBtn.setIcon(IconFactory.vectorIcon(IconFactory.Kind.PROFILE, 15, Theme.TEXT_MAIN));
        profileTopBtn.setIconTextGap(8);
        profileTopBtn.setToolTipText("Open My Profile & Sign Out");
        profileTopBtn.addActionListener(e -> showCard("PROFILE"));

        JPanel rightZone = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 2));
        rightZone.setOpaque(false);
        rightZone.setPreferredSize(new Dimension(175, 38));
        rightZone.add(profileTopBtn);

        gbc.gridx = 2;
        gbc.weightx = 1.0;
        gbc.anchor = GridBagConstraints.EAST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 12, 0, 0);
        topBar.add(rightZone, gbc);

        root.add(topBar, BorderLayout.NORTH);

        // 2. Modern Collapsible Navigation Rail (Distinct deeper tonal surface, rounded pills, animated collapse)
        rail.setLayout(new BoxLayout(rail, BoxLayout.Y_AXIS));
        rail.setBackground(Theme.BG_RAIL);
        rail.setPreferredSize(new Dimension(RAIL_EXPANDED_W, 0));
        rail.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Theme.BORDER_COLOR));

        // Rail Header with integrated Collapse / Expand control
        railHeaderRow.setOpaque(false);
        railHeaderRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        railHeaderRow.setPreferredSize(new Dimension(RAIL_EXPANDED_W, 42));
        railHeaderRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        railHeaderRow.setBorder(BorderFactory.createEmptyBorder(10, 16, 4, 12));

        railHeaderTitle.setFont(new Font(Theme.UI_FONT_FAMILY, Font.BOLD, 11));
        railHeaderTitle.setForeground(Theme.TEXT_DIM);
        railHeaderRow.add(railHeaderTitle, BorderLayout.WEST);

        collapseToggleBtn.setBackground(Theme.BG_SUBTLE);
        collapseToggleBtn.setForeground(Theme.TEXT_SECONDARY);
        collapseToggleBtn.setFocusPainted(false);
        collapseToggleBtn.setOpaque(true);
        collapseToggleBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        collapseToggleBtn.setToolTipText("Collapse Sidebar (Ctrl+B)");
        collapseToggleBtn.setIcon(sidebarIcon(false, Theme.TEXT_SECONDARY));
        collapseToggleBtn.setPreferredSize(new Dimension(30, 28));
        collapseToggleBtn.setBorder(new Theme.RoundedBorder(Theme.BORDER_COLOR, 1f, 10, new Insets(0, 0, 0, 0)));
        collapseToggleBtn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                collapseToggleBtn.setBackground(Theme.BG_RAIL_HOVER);
                collapseToggleBtn.setBorder(new Theme.RoundedBorder(Theme.PRIMARY, 1f, 10, new Insets(0, 0, 0, 0)));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                collapseToggleBtn.setBackground(Theme.BG_SUBTLE);
                collapseToggleBtn.setBorder(new Theme.RoundedBorder(Theme.BORDER_COLOR, 1f, 10, new Insets(0, 0, 0, 0)));
            }
        });
        collapseToggleBtn.addActionListener(e -> toggleSidebar());
        railHeaderRow.add(collapseToggleBtn, BorderLayout.EAST);

        rail.add(railHeaderRow);
        rail.add(Box.createVerticalStrut(2));

        addRailButton("HOME", IconFactory.Kind.OVERVIEW, "Overview");
        addRailButton("SESSIONS", IconFactory.Kind.SESSIONS, "Sessions");
        addRailButton("LIVE_ROOM", IconFactory.Kind.LIVE_ROOM, "Live Room");

        addSectionHeader("OPERATIONS");
        addRailButton("EQUIPMENT", IconFactory.Kind.INVENTORY, "Inventory");
        addRailButton("LENDING", IconFactory.Kind.LENDING, "Lending");
        addRailButton("REPORTS", IconFactory.Kind.REPORTS, "Reports");

        addSectionHeader("INSIGHTS");
        addRailButton("ANALYTICS", IconFactory.Kind.ANALYTICS, "Analytics");
        addRailButton("SQL", IconFactory.Kind.SQL, "SQL Console");

        rail.add(Box.createVerticalGlue());
        rail.add(Box.createVerticalStrut(10));

        root.add(rail, BorderLayout.WEST);

        // 3. Content Panels
        contentPanel.setBackground(Theme.BG_APP);
        contentPanel.add(homePanel, "HOME");
        contentPanel.add(liveRoomPanel, "LIVE_ROOM");
        contentPanel.add(sessionPanel, "SESSIONS");
        contentPanel.add(equipmentPanel, "EQUIPMENT");
        contentPanel.add(lendingPanel, "LENDING");
        contentPanel.add(reportPanel, "REPORTS");
        contentPanel.add(analyticsPanel, "ANALYTICS");
        contentPanel.add(sqlConsolePanel, "SQL");
        contentPanel.add(profilePanel, "PROFILE");
        root.add(contentPanel, BorderLayout.CENTER);

        setContentPane(root);
    }

    private void addSectionHeader(String title) {
        JLabel lbl = new JLabel(title);
        lbl.setFont(new Font(Theme.UI_FONT_FAMILY, Font.BOLD, 10));
        lbl.setForeground(Theme.TEXT_DIM);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        lbl.setBorder(BorderFactory.createEmptyBorder(14, 18, 5, 12));
        lbl.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        sectionHeaders.add(lbl);
        rail.add(lbl);
    }

    private void addRailButton(String cardKey, IconFactory.Kind iconKind, String label) {
        RailNavButton btn = new RailNavButton(cardKey, iconKind, label);
        btn.addActionListener(e -> showCard(cardKey));
        navItems.put(cardKey, btn);
        rail.add(btn);
        rail.add(Box.createVerticalStrut(2));
    }

    private void toggleSidebar() {
        sidebarCollapsed = !sidebarCollapsed;
        final int startW = currentRailWidth;
        final int targetW = sidebarCollapsed ? RAIL_COLLAPSED_W : RAIL_EXPANDED_W;

        collapseToggleBtn.setIcon(sidebarIcon(sidebarCollapsed, Theme.TEXT_MAIN));
        collapseToggleBtn.setToolTipText(sidebarCollapsed ? "Expand Sidebar (Ctrl+B)" : "Collapse Sidebar (Ctrl+B)");

        // Update header row & section headers cleanly
        railHeaderTitle.setVisible(!sidebarCollapsed);
        if (sidebarCollapsed) {
            railHeaderRow.remove(collapseToggleBtn);
            railHeaderRow.setBorder(BorderFactory.createEmptyBorder(10, 19, 4, 19));
            railHeaderRow.add(collapseToggleBtn, BorderLayout.CENTER);
        } else {
            railHeaderRow.remove(collapseToggleBtn);
            railHeaderRow.setBorder(BorderFactory.createEmptyBorder(10, 16, 4, 12));
            railHeaderRow.add(railHeaderTitle, BorderLayout.WEST);
            railHeaderRow.add(collapseToggleBtn, BorderLayout.EAST);
        }
        for (JLabel sh : sectionHeaders) {
            sh.setVisible(!sidebarCollapsed);
        }
        updateHeaderAndNavBadges();

        if (railAnimTimer != null && railAnimTimer.isRunning()) {
            railAnimTimer.stop();
        }
        final long startNs = System.nanoTime();
        final double durationMs = 210.0;

        railAnimTimer = new Timer(12, e -> {
            double t = Math.min(1.0, (System.nanoTime() - startNs) / 1_000_000.0 / durationMs);
            double ease = 1.0 - Math.pow(1.0 - t, 3.0);
            currentRailWidth = (int) Math.round(startW + (targetW - startW) * ease);
            rail.setPreferredSize(new Dimension(currentRailWidth, 0));
            rail.revalidate();
            getContentPane().revalidate();
            rail.repaint();
            if (t >= 1.0) {
                currentRailWidth = targetW;
                ((Timer) e.getSource()).stop();
            }
        });
        railAnimTimer.start();
    }

    private void showCard(String key) {
        this.activeCardKey = key;
        cardLayout.show(contentPanel, key);
        contentPanel.revalidate();
        contentPanel.repaint();
        int liveCount = context.sessionService().getActiveLiveSessionsForCurrentUser().size();

        for (Map.Entry<String, RailNavButton> e : navItems.entrySet()) {
            boolean active = e.getKey().equals(key);
            int badge = "LIVE_ROOM".equals(e.getKey()) ? liveCount : 0;
            e.getValue().setNavState(active, sidebarCollapsed, badge);
        }
    }

    private void openLiveRoomForSession(String cardKey, String sessionId) {
        liveRoomPanel.openSession(sessionId);
        showCard(cardKey);
    }

    private void triggerGlobalEquipmentSearch() {
        equipmentPanel.applyQuickSearch(globalSearchField.getText());
        showCard("EQUIPMENT");
    }

    private void updateHeaderAndNavBadges() {
        User u = context.authService().getCurrentUser();
        if (u == null) return;
        showCard(activeCardKey);
    }

    private void logout() {
        context.dataStore().removeChangeListener(this);
        context.authService().logout();
        dispose();
        new LoginFrame(context).setVisible(true);
    }

    @Override
    public void onDataChanged(String eventSource) {
        SwingUtilities.invokeLater(() -> {
            updateHeaderAndNavBadges();
            homePanel.refreshData();
            liveRoomPanel.refreshData();
            sessionPanel.refreshData();
            equipmentPanel.refreshData();
            lendingPanel.refreshData();
            reportPanel.refreshData();
            analyticsPanel.refreshData();
            sqlConsolePanel.refreshData();
            profilePanel.refreshData();
        });
    }

    /**
     * Sidebar panel toggle icon (Linear/Vercel style split-sidebar glyph).
     */
    private static Icon sidebarIcon(boolean collapsed, Color color) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.translate(x, y);
                g2.setColor(color);
                g2.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(new RoundRectangle2D.Float(1.5f, 2f, 13f, 12f, 3f, 3f));
                g2.drawLine(6, 2, 6, 14);
                if (collapsed) {
                    g2.drawLine(9, 6, 11, 8);
                    g2.drawLine(11, 8, 9, 10);
                } else {
                    g2.drawLine(11, 6, 9, 8);
                    g2.drawLine(9, 8, 11, 10);
                }
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return 16;
            }

            @Override
            public int getIconHeight() {
                return 16;
            }
        };
    }

    /**
     * Custom-painted SaaS Navigation Rail button with rounded pill active state,
     * left 3px accent indicator, smooth hover highlight, and live counter badge/dot.
     */
    private static class RailNavButton extends JButton {
        private final IconFactory.Kind iconKind;
        private final String label;
        private boolean active;
        private boolean collapsed;
        private int liveBadgeCount;
        private boolean hovered;

        RailNavButton(String key, IconFactory.Kind iconKind, String label) {
            super(label);
            this.iconKind = iconKind;
            this.label = label;
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
            setPreferredSize(new Dimension(RAIL_EXPANDED_W, 40));
            setAlignmentX(Component.LEFT_ALIGNMENT);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setToolTipText(label);
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        void setNavState(boolean active, boolean collapsed, int liveBadgeCount) {
            this.active = active;
            this.collapsed = collapsed;
            this.liveBadgeCount = liveBadgeCount;
            setToolTipText(liveBadgeCount > 0 ? label + " (" + liveBadgeCount + " active)" : label);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            Theme.enableTextAA(g2);
            int w = getWidth();
            int h = getHeight();

            int px = 8;
            int py = 2;
            int pw = Math.max(24, w - 16);
            int ph = Math.max(20, h - 4);

            if (active) {
                g2.setColor(new Color(Theme.PRIMARY.getRed(), Theme.PRIMARY.getGreen(), Theme.PRIMARY.getBlue(), 42));
                g2.fill(new RoundRectangle2D.Double(px, py, pw, ph, 8, 8));
                g2.setColor(new Color(Theme.PRIMARY.getRed(), Theme.PRIMARY.getGreen(), Theme.PRIMARY.getBlue(), 105));
                g2.setStroke(new BasicStroke(1f));
                g2.draw(new RoundRectangle2D.Double(px, py, pw, ph, 8, 8));

                // Left 3px accent bar
                g2.setColor(Theme.PRIMARY);
                g2.fill(new RoundRectangle2D.Double(px + 1, py + 7, 3, ph - 14, 3, 3));
            } else if (hovered) {
                g2.setColor(new Color(255, 255, 255, 14));
                g2.fill(new RoundRectangle2D.Double(px, py, pw, ph, 8, 8));
            }

            Color iconCol = active ? Theme.LINK_BLUE : (hovered ? Theme.TEXT_MAIN : Theme.TEXT_MUTED);
            if (liveBadgeCount > 0) {
                iconCol = Theme.LIVE_TEAL;
            }
            Icon ic = IconFactory.vectorIcon(iconKind, 18, iconCol);

            if (collapsed) {
                int ix = (w - ic.getIconWidth()) / 2;
                int iy = (h - ic.getIconHeight()) / 2;
                ic.paintIcon(this, g2, ix, iy);
                if (liveBadgeCount > 0) {
                    g2.setColor(Theme.BG_RAIL);
                    g2.fill(new Ellipse2D.Double(ix + 13, iy - 2, 9, 9));
                    g2.setColor(Theme.LIVE_TEAL);
                    g2.fill(new Ellipse2D.Double(ix + 14.5, iy - 0.5, 6, 6));
                }
            } else {
                int ix = px + 12;
                int iy = (h - ic.getIconHeight()) / 2;
                ic.paintIcon(this, g2, ix, iy);

                g2.setFont(active ? Theme.FONT_BOLD : Theme.FONT_BODY);
                g2.setColor(active ? Color.WHITE : (hovered ? Theme.TEXT_MAIN : Theme.TEXT_SECONDARY));
                FontMetrics fm = g2.getFontMetrics();
                int ty = (h - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString(label, ix + ic.getIconWidth() + 12, ty);

                if (liveBadgeCount > 0) {
                    String badgeTxt = String.valueOf(liveBadgeCount);
                    g2.setFont(Theme.FONT_SMALL_BOLD);
                    FontMetrics bfm = g2.getFontMetrics();
                    int bw = Math.max(20, bfm.stringWidth(badgeTxt) + 12);
                    int bh = 18;
                    int bx = w - px - bw - 8;
                    int by = (h - bh) / 2;
                    g2.setColor(Theme.PILL_TEAL_BG);
                    g2.fill(new RoundRectangle2D.Double(bx, by, bw, bh, 9, 9));
                    g2.setColor(Theme.PILL_TEAL_FG);
                    g2.drawString(badgeTxt, bx + (bw - bfm.stringWidth(badgeTxt)) / 2,
                            by + (bh - bfm.getHeight()) / 2 + bfm.getAscent());
                }
            }
            g2.dispose();
        }
    }
}
