package com.campuslab.ui;

import com.campuslab.model.*;
import com.campuslab.service.AppContext;

import javax.swing.*;
import javax.swing.Timer;
import java.awt.*;
import java.awt.event.HierarchyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Arc2D;
import java.awt.geom.RoundRectangle2D;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Vertically stacked, account-scoped, richly animated Graphics2D analytics charts:
 * - Scoped strictly to the logged-in Teacher or Lab Faculty account (never leaks other users' data)
 * - Stacked cleanly one below another with live Refresh trigger and updated timestamp
 * - 60fps staggered cubic ease-out entrance, animated numeric count-ups, smooth hover expansion,
 *   and subtle animated sheen on pipeline bars
 */
public class InteractiveChartsPanel extends Theme.RoundedPanel {
    private static final DateTimeFormatter TS_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final AppContext context;

    private final JLabel titleLabel = new JLabel("My Overview Analytics");
    private final JLabel scopeStatusLabel = new JLabel("Hover bars or slices to inspect");
    private final JButton refreshBtn = Theme.compactSecondaryButton("Refresh");

    private final BarChartCanvas sessionsCanvas = new BarChartCanvas("My Sessions by Lab & Status", false);
    private final DonutChartCanvas equipmentCanvas = new DonutChartCanvas("My Labs Equipment Health");
    private final BarChartCanvas pipelineCanvas = new BarChartCanvas("My Lending & Report Pipeline", true);

    public InteractiveChartsPanel(AppContext context) {
        super(14, Theme.BG_CARD, Theme.BORDER_COLOR);
        this.context = context;
        setLayout(new BorderLayout(0, 14));
        setBorder(BorderFactory.createEmptyBorder(16, 18, 18, 18));
        buildUi();
        refreshCharts();
    }

    private void buildUi() {
        JPanel header = new JPanel(new BorderLayout(10, 0));
        header.setOpaque(false);

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setOpaque(false);
        JLabel iconLbl = new JLabel(IconFactory.vectorIcon(IconFactory.Kind.CHART_BAR, 18, Theme.LINK_BLUE));
        titleLabel.setFont(Theme.FONT_HEADING);
        titleLabel.setForeground(Theme.TEXT_MAIN);
        left.add(iconLbl);
        left.add(titleLabel);
        header.add(left, BorderLayout.CENTER);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);
        scopeStatusLabel.setFont(Theme.FONT_SMALL);
        scopeStatusLabel.setForeground(Theme.TEXT_MUTED);
        refreshBtn.setIcon(IconFactory.vectorIcon(IconFactory.Kind.REFRESH, 14, Theme.TEXT_MAIN));
        refreshBtn.setIconTextGap(6);
        refreshBtn.setToolTipText("Refresh charts & replay animations");
        refreshBtn.addActionListener(e -> refreshCharts());
        right.add(scopeStatusLabel);
        right.add(refreshBtn);
        header.add(right, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // Stack all 3 graphs cleanly one below another
        JPanel stack = new JPanel();
        stack.setLayout(new BoxLayout(stack, BoxLayout.Y_AXIS));
        stack.setOpaque(false);

        sessionsCanvas.setAlignmentX(Component.LEFT_ALIGNMENT);
        sessionsCanvas.setPreferredSize(new Dimension(600, 210));
        sessionsCanvas.setMinimumSize(new Dimension(320, 195));
        sessionsCanvas.setMaximumSize(new Dimension(Integer.MAX_VALUE, 225));

        equipmentCanvas.setAlignmentX(Component.LEFT_ALIGNMENT);
        equipmentCanvas.setPreferredSize(new Dimension(600, 215));
        equipmentCanvas.setMinimumSize(new Dimension(320, 200));
        equipmentCanvas.setMaximumSize(new Dimension(Integer.MAX_VALUE, 230));

        pipelineCanvas.setAlignmentX(Component.LEFT_ALIGNMENT);
        pipelineCanvas.setPreferredSize(new Dimension(600, 195));
        pipelineCanvas.setMinimumSize(new Dimension(320, 180));
        pipelineCanvas.setMaximumSize(new Dimension(Integer.MAX_VALUE, 210));

        stack.add(sessionsCanvas);
        stack.add(Box.createVerticalStrut(14));
        stack.add(equipmentCanvas);
        stack.add(Box.createVerticalStrut(14));
        stack.add(pipelineCanvas);

        add(stack, BorderLayout.CENTER);
    }

    public void refreshCharts() {
        User current = context.authService().getCurrentUser();
        if (current == null) {
            sessionsCanvas.setData(List.of());
            equipmentCanvas.setData(List.of());
            pipelineCanvas.setData(List.of());
            return;
        }

        Map<String, String> labCodeMap = context.authService().getAllLaboratories().stream()
                .collect(Collectors.toMap(Laboratory::getId, Laboratory::getCode, (a, b) -> a));
        Map<String, String> userMap = context.authService().getAllUsers().stream()
                .collect(Collectors.toMap(User::getId, User::getFullName, (a, b) -> a));

        List<LabSession> mySessions = context.sessionService().getSessionsForCurrentUser();
        List<EquipmentRequest> myRequests = context.lendingService().getRequestsForCurrentUser();
        List<SessionReport> myReports = context.reportService().getReportsForCurrentUser();

        scopeStatusLabel.setText("Scoped to " + current.getFullName() + "  •  Updated " + LocalTime.now().format(TS_FMT));

        // 1. Account-Scoped Bar Graph
        List<ChartDatum> barData = new ArrayList<>();
        Color[] palette = {Theme.PRIMARY, Theme.LIVE_TEAL, Theme.CHART_VIOLET, Theme.WARNING};
        Map<String, Integer> byLab = new LinkedHashMap<>();
        for (LabSession s : mySessions) {
            String code = labCodeMap.getOrDefault(s.getLaboratoryId(), s.getLaboratoryId());
            byLab.merge(code, 1, Integer::sum);
        }
        int idx = 0;
        for (Map.Entry<String, Integer> e : byLab.entrySet()) {
            barData.add(new ChartDatum(e.getKey(), e.getValue(), palette[idx % palette.length]));
            idx++;
        }

        if (current instanceof Teacher) {
            titleLabel.setText("My Overview Analytics");
            sessionsCanvas.setTitle("My Sessions by Lab & Status");
            equipmentCanvas.setTitle("My Labs Equipment Health");
            pipelineCanvas.setTitle("My Lending & Report Pipeline");

            int liveCnt = (int) mySessions.stream().filter(s -> s.getStatus() == SessionStatus.ACTIVE).count();
            int planCnt = (int) mySessions.stream().filter(s -> s.getStatus() == SessionStatus.PLANNED).count();
            int compCnt = (int) mySessions.stream().filter(s -> s.getStatus() == SessionStatus.COMPLETED).count();
            barData.add(new ChartDatum("Live", liveCnt, Theme.LIVE_TEAL));
            barData.add(new ChartDatum("Planned", planCnt, Theme.CHART_SKY));
            barData.add(new ChartDatum("Completed", compCnt, Theme.CHART_VIOLET));
        } else if (current instanceof LabFaculty faculty) {
            titleLabel.setText("Assigned Labs Analytics");
            sessionsCanvas.setTitle("Assigned Labs — Sessions & Teachers");
            equipmentCanvas.setTitle("Assigned Labs — Equipment Health");
            pipelineCanvas.setTitle("Assigned Labs — Lending & Report Pipeline");

            Map<String, Integer> byTeacher = new LinkedHashMap<>();
            for (LabSession s : mySessions) {
                String full = userMap.getOrDefault(s.getTeacherId(), s.getTeacherId());
                String[] parts = full.split("\\s+");
                String last = parts[parts.length - 1];
                byTeacher.merge(last, 1, Integer::sum);
            }
            for (Map.Entry<String, Integer> e : byTeacher.entrySet()) {
                barData.add(new ChartDatum(e.getKey(), e.getValue(), Theme.CHART_SKY));
            }
            if (barData.isEmpty()) {
                for (String labId : faculty.getAssignedLabIds()) {
                    barData.add(new ChartDatum(labCodeMap.getOrDefault(labId, labId), 0, Theme.PRIMARY));
                }
            }
        }
        sessionsCanvas.setData(barData);

        // 2. Account-Scoped Equipment Health Donut
        Set<String> scopedLabIds = new LinkedHashSet<>();
        if (current instanceof LabFaculty faculty) {
            scopedLabIds.addAll(faculty.getAssignedLabIds());
        } else {
            for (LabSession s : mySessions) {
                scopedLabIds.add(s.getLaboratoryId());
            }
        }
        List<Equipment> scopedEquipment = context.equipmentService().getAllEquipment().stream()
                .filter(eq -> scopedLabIds.isEmpty() || scopedLabIds.contains(eq.getLaboratoryId()))
                .toList();

        int avail = 0;
        int inUse = 0;
        int maint = 0;
        int damaged = 0;
        for (Equipment eq : scopedEquipment) {
            avail += eq.getAvailableQuantity();
            damaged += eq.getDamagedQuantity();
            int used = Math.max(0, eq.getTotalQuantity() - eq.getAvailableQuantity() - eq.getDamagedQuantity());
            if (eq.getStatus() == EquipmentStatus.UNDER_MAINTENANCE) {
                maint += eq.getTotalQuantity();
            } else {
                inUse += used;
            }
        }
        equipmentCanvas.setData(List.of(
                new ChartDatum("Available", avail, Theme.SUCCESS_DARK),
                new ChartDatum("In Use", inUse, Theme.PRIMARY),
                new ChartDatum("Maintenance", maint, Theme.WARNING),
                new ChartDatum("Damaged", damaged, Theme.DANGER)
        ));

        // 3. Account-Scoped Lending & Reports Pipeline
        long reqPending = myRequests.stream().filter(r -> r.getStatus() == RequestStatus.PENDING).count();
        long reqOut = myRequests.stream().filter(r -> r.getStatus() == RequestStatus.CHECKED_OUT).count();
        long reqVerified = myRequests.stream().filter(r -> r.getStatus() == RequestStatus.VERIFIED).count();
        long repSubmitted = myReports.stream().filter(r -> r.getStatus() == ReportStatus.SUBMITTED).count();
        long repLocked = myReports.stream().filter(SessionReport::isLocked).count();

        pipelineCanvas.setData(List.of(
                new ChartDatum("Requests Pending", (int) reqPending, Theme.WARNING),
                new ChartDatum("Checked Out", (int) reqOut, Theme.PRIMARY),
                new ChartDatum("Returns Verified", (int) reqVerified, Theme.LIVE_TEAL),
                new ChartDatum("Reports in Review", (int) repSubmitted, Theme.CHART_VIOLET),
                new ChartDatum("Reports Locked", (int) repLocked, Theme.SUCCESS_DARK)
        ));
    }

    private record ChartDatum(String label, int value, Color color) {
    }

    private static float easeOutCubic(float t) {
        float c = Math.max(0f, Math.min(1f, t));
        float inv = 1f - c;
        return 1f - inv * inv * inv;
    }

    private static float easeOutBack(float t) {
        float c = Math.max(0f, Math.min(1f, t));
        float c1 = 1.15f;
        float c3 = c1 + 1f;
        float x = c - 1f;
        return Math.min(1.06f, 1f + c3 * x * x * x + c1 * x * x);
    }

    /**
     * Animated bar chart canvas with staggered ease-out entrance, count-up numbers,
     * sheen sweep on horizontal bars, and smooth hover elevation.
     */
    private static class BarChartCanvas extends JPanel {
        private String chartTitle;
        private final boolean horizontal;
        private List<ChartDatum> data = List.of();
        private final List<Rectangle> barBounds = new ArrayList<>();
        private int hoveredIndex = -1;

        private float introProgress = 1f;
        private long introStartNs = 0L;
        private float sheenPhase = 0f;
        private float[] hoverLevels = new float[0];
        private final Timer animTimer;

        BarChartCanvas(String chartTitle, boolean horizontal) {
            this.chartTitle = chartTitle;
            this.horizontal = horizontal;
            setOpaque(false);

            this.animTimer = new Timer(16, e -> tickAnimation());

            addHierarchyListener(e -> {
                if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0) {
                    if (isShowing()) {
                        restartIntro();
                    } else {
                        animTimer.stop();
                    }
                }
            });

            addMouseMotionListener(new MouseAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    int found = -1;
                    for (int i = 0; i < barBounds.size(); i++) {
                        if (barBounds.get(i).contains(e.getPoint())) {
                            found = i;
                            break;
                        }
                    }
                    if (found != hoveredIndex) {
                        hoveredIndex = found;
                        ensureAnimRunning();
                    }
                }
            });
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseExited(MouseEvent e) {
                    if (hoveredIndex != -1) {
                        hoveredIndex = -1;
                        ensureAnimRunning();
                    }
                }
            });
        }

        void setTitle(String chartTitle) {
            this.chartTitle = chartTitle;
        }

        void setData(List<ChartDatum> data) {
            this.data = data != null ? data : List.of();
            this.hoverLevels = new float[this.data.size()];
            if (isShowing()) {
                restartIntro();
            } else {
                introProgress = 1f;
                repaint();
            }
        }

        private void restartIntro() {
            introStartNs = System.nanoTime();
            introProgress = 0.01f;
            sheenPhase = 0f;
            ensureAnimRunning();
        }

        private void ensureAnimRunning() {
            if (!animTimer.isRunning()) {
                animTimer.start();
            }
        }

        private void tickAnimation() {
            boolean needMore = false;
            if (introProgress < 1f) {
                double elapsedMs = (System.nanoTime() - introStartNs) / 1_000_000.0;
                introProgress = (float) Math.min(1.0, elapsedMs / 760.0);
                if (introProgress < 1f) needMore = true;
            }
            if (sheenPhase < 1.25f) {
                sheenPhase += 0.024f;
                needMore = true;
            }
            for (int i = 0; i < hoverLevels.length; i++) {
                float target = (i == hoveredIndex) ? 1f : 0f;
                float diff = target - hoverLevels[i];
                if (Math.abs(diff) > 0.02f) {
                    hoverLevels[i] += diff * 0.25f;
                    needMore = true;
                } else {
                    hoverLevels[i] = target;
                }
            }
            repaint();
            if (!needMore) {
                animTimer.stop();
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            Theme.enableTextAA(g2);
            int w = getWidth();
            int h = getHeight();

            g2.setColor(Theme.BG_SUBTLE);
            g2.fill(new RoundRectangle2D.Double(0, 0, w - 1, h - 1, 12, 12));
            g2.setColor(new Color(Theme.BORDER_COLOR.getRed(), Theme.BORDER_COLOR.getGreen(), Theme.BORDER_COLOR.getBlue(), 190));
            g2.draw(new RoundRectangle2D.Double(0.5, 0.5, w - 2, h - 2, 12, 12));

            g2.setFont(Theme.FONT_SMALL_BOLD);
            g2.setColor(Theme.TEXT_SECONDARY);
            g2.drawString(chartTitle.toUpperCase(), 16, 23);

            barBounds.clear();
            if (data.isEmpty()) {
                g2.setColor(Theme.TEXT_MUTED);
                g2.drawString("No activity recorded for this account yet", 16, h / 2);
                g2.dispose();
                return;
            }

            float globalProg = isShowing() ? introProgress : 1f;
            int maxVal = Math.max(1, data.stream().mapToInt(ChartDatum::value).max().orElse(1));
            int totalSum = data.stream().mapToInt(ChartDatum::value).sum();

            if (horizontal) {
                paintHorizontalBars(g2, w, h, maxVal, globalProg);
            } else {
                paintVerticalBars(g2, w, h, maxVal, globalProg);
            }

            if (hoveredIndex >= 0 && hoveredIndex < data.size()) {
                ChartDatum hd = data.get(hoveredIndex);
                int pct = totalSum > 0 ? Math.round((hd.value * 100f) / totalSum) : 0;
                String tip = hd.label + ": " + hd.value + " (" + pct + "%)";
                g2.setFont(Theme.FONT_SMALL_BOLD);
                int tw = g2.getFontMetrics().stringWidth(tip) + 20;
                int tx = Math.max(12, w - tw - 14);
                g2.setColor(Theme.BG_HEADER);
                g2.fill(new RoundRectangle2D.Double(tx, 8, tw, 22, 11, 11));
                g2.setColor(hd.color);
                g2.draw(new RoundRectangle2D.Double(tx, 8, tw, 22, 11, 11));
                g2.setColor(Color.WHITE);
                g2.drawString(tip, tx + 10, 23);
            } else {
                String badge = data.size() + " metrics  •  Sum: " + totalSum;
                g2.setFont(Theme.FONT_SMALL);
                int tw = g2.getFontMetrics().stringWidth(badge);
                g2.setColor(Theme.TEXT_DIM);
                g2.drawString(badge, Math.max(16, w - tw - 16), 23);
            }
            g2.dispose();
        }

        private void paintHorizontalBars(Graphics2D g2, int w, int h, int maxVal, float globalProg) {
            int n = data.size();
            int padL = 148;
            int padR = 54;
            int padT = 38;
            int padB = 12;
            int availH = Math.max(60, h - padT - padB);
            int rowH = Math.max(22, availH / Math.max(1, n));
            int barH = Math.min(15, Math.max(9, rowH - 11));
            int trackW = Math.max(80, w - padL - padR);

            for (int i = 0; i < n; i++) {
                ChartDatum d = data.get(i);
                float stagger = Math.min(0.38f, i * 0.065f);
                float rawLocal = (globalProg - stagger) / Math.max(0.2f, 1f - stagger);
                float localT = easeOutCubic(rawLocal);
                float hov = i < hoverLevels.length ? hoverLevels[i] : 0f;

                int ry = padT + i * rowH;
                int by = ry + (rowH - barH) / 2;
                barBounds.add(new Rectangle(12, ry, w - 24, rowH));

                if (hov > 0.02f) {
                    g2.setColor(new Color(255, 255, 255, Math.round(16 * hov)));
                    g2.fill(new RoundRectangle2D.Double(10, ry + 1, w - 20, rowH - 2, 8, 8));
                }

                g2.setFont(hov > 0.4f ? Theme.FONT_SMALL_BOLD : Theme.FONT_SMALL);
                g2.setColor(hov > 0.4f ? Theme.TEXT_MAIN : Theme.TEXT_SECONDARY);
                g2.drawString(d.label, 16, by + barH - 2);

                g2.setColor(Theme.BG_INPUT);
                g2.fill(new RoundRectangle2D.Double(padL, by, trackW, barH, barH, barH));

                int targetW = d.value <= 0 ? 0 : Math.max(barH, Math.round((d.value / (float) maxVal) * trackW));
                int drawW = Math.round(targetW * localT);
                if (drawW > 0) {
                    Color c1 = d.color;
                    Color c2 = hov > 0.1f ? d.color.brighter() : new Color(
                            Math.min(255, c1.getRed() + 30),
                            Math.min(255, c1.getGreen() + 30),
                            Math.min(255, c1.getBlue() + 30));
                    g2.setPaint(new GradientPaint(padL, by, c1, padL + drawW, by, c2));
                    g2.fill(new RoundRectangle2D.Double(padL, by, drawW, barH, barH, barH));

                    if (isShowing() && sheenPhase < 1.2f && drawW > 24) {
                        int sx = padL + Math.round((drawW - 20) * Math.max(0f, Math.min(1f, sheenPhase)));
                        g2.setColor(new Color(255, 255, 255, 55));
                        g2.fill(new RoundRectangle2D.Double(sx, by + 1, 18, barH - 2, barH, barH));
                    }
                }

                int displayVal = isShowing() && globalProg < 0.99f ? Math.round(d.value * localT) : d.value;
                g2.setFont(Theme.FONT_SMALL_BOLD);
                g2.setColor(hov > 0.4f ? Color.WHITE : Theme.TEXT_MAIN);
                g2.drawString(String.valueOf(displayVal), padL + trackW + 14, by + barH - 2);
            }
        }

        private void paintVerticalBars(Graphics2D g2, int w, int h, int maxVal, float globalProg) {
            int padL = 42;
            int padR = 22;
            int padT = 40;
            int padB = 34;
            int chartW = Math.max(80, w - padL - padR);
            int chartH = Math.max(40, h - padT - padB);

            g2.setColor(new Color(Theme.BORDER_COLOR.getRed(), Theme.BORDER_COLOR.getGreen(), Theme.BORDER_COLOR.getBlue(), 145));
            g2.setStroke(new BasicStroke(1f));
            for (int step = 0; step <= 2; step++) {
                int gy = padT + (chartH * step) / 2;
                g2.drawLine(padL, gy, w - padR, gy);
                int tickVal = Math.round(maxVal * (1f - step / 2f));
                g2.setFont(Theme.FONT_SMALL);
                g2.setColor(Theme.TEXT_DIM);
                String tStr = String.valueOf(tickVal);
                int tw = g2.getFontMetrics().stringWidth(tStr);
                g2.drawString(tStr, padL - tw - 10, gy + 4);
                g2.setColor(new Color(Theme.BORDER_COLOR.getRed(), Theme.BORDER_COLOR.getGreen(), Theme.BORDER_COLOR.getBlue(), 145));
            }

            int n = data.size();
            int slotW = chartW / Math.max(1, n);
            int barW = Math.min(54, Math.max(18, slotW - 22));

            for (int i = 0; i < n; i++) {
                ChartDatum d = data.get(i);
                float stagger = Math.min(0.42f, i * 0.06f);
                float rawLocal = (globalProg - stagger) / Math.max(0.2f, 1f - stagger);
                float localT = easeOutBack(rawLocal);
                float hov = i < hoverLevels.length ? hoverLevels[i] : 0f;

                int targetH = Math.max(4, Math.round((d.value / (float) maxVal) * (chartH - 10)));
                int barH = Math.max(3, Math.round(targetH * localT + hov * 4f));
                int x = padL + i * slotW + (slotW - barW) / 2;
                int y = padT + chartH - barH;
                barBounds.add(new Rectangle(x - 6, padT, barW + 12, chartH + 22));

                if (hov > 0.05f) {
                    g2.setColor(new Color(d.color.getRed(), d.color.getGreen(), d.color.getBlue(), Math.round(52 * hov)));
                    g2.fill(new RoundRectangle2D.Double(x - 4, y - 4, barW + 8, barH + 4, 10, 10));
                }

                Color topCol = hov > 0.2f ? d.color.brighter() : d.color;
                Color botCol = new Color(
                        Math.max(0, Math.round(d.color.getRed() * 0.68f)),
                        Math.max(0, Math.round(d.color.getGreen() * 0.68f)),
                        Math.max(0, Math.round(d.color.getBlue() * 0.68f)));
                g2.setPaint(new GradientPaint(x, y, topCol, x, y + barH, botCol));
                g2.fill(new RoundRectangle2D.Double(x, y, barW, barH, 8, 8));

                g2.setColor(new Color(255, 255, 255, 45));
                g2.fill(new RoundRectangle2D.Double(x + 2, y + 1, Math.max(2, barW - 4), Math.min(4, barH), 4, 4));

                if (hov > 0.1f) {
                    g2.setColor(new Color(255, 255, 255, Math.round(210 * hov)));
                    g2.setStroke(new BasicStroke(1.4f));
                    g2.draw(new RoundRectangle2D.Double(x, y, barW, barH, 8, 8));
                }

                int displayVal = isShowing() && globalProg < 0.99f
                        ? Math.round(d.value * easeOutCubic(rawLocal))
                        : d.value;
                g2.setFont(Theme.FONT_SMALL_BOLD);
                g2.setColor(Theme.TEXT_MAIN);
                String valStr = String.valueOf(displayVal);
                int vw = g2.getFontMetrics().stringWidth(valStr);
                g2.drawString(valStr, x + (barW - vw) / 2, y - 5);

                g2.setFont(Theme.FONT_SMALL);
                g2.setColor(hov > 0.3f ? Theme.TEXT_MAIN : Theme.TEXT_MUTED);
                String lbl = d.label.length() > 14 ? d.label.substring(0, 13) + ".." : d.label;
                int lw = g2.getFontMetrics().stringWidth(lbl);
                g2.drawString(lbl, x + (barW - lw) / 2, padT + chartH + 18);
            }
        }
    }

    /**
     * Animated Donut Chart canvas with sweep-in entrance, count-up center readout,
     * radial hover expansion, and horizontal progress bars in the legend.
     */
    private static class DonutChartCanvas extends JPanel {
        private String chartTitle;
        private List<ChartDatum> data = List.of();
        private final Map<Integer, double[]> arcAngles = new LinkedHashMap<>();
        private int hoveredIndex = -1;
        private int cx, cy, outerR, innerR;

        private float introProgress = 1f;
        private long introStartNs = 0L;
        private float[] hoverLevels = new float[0];
        private final Timer animTimer;

        DonutChartCanvas(String chartTitle) {
            this.chartTitle = chartTitle;
            setOpaque(false);
            this.animTimer = new Timer(16, e -> tickAnimation());

            addHierarchyListener(e -> {
                if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0) {
                    if (isShowing()) {
                        restartIntro();
                    } else {
                        animTimer.stop();
                    }
                }
            });

            addMouseMotionListener(new MouseAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    int found = hitTest(e.getX(), e.getY());
                    if (found != hoveredIndex) {
                        hoveredIndex = found;
                        ensureAnimRunning();
                    }
                }
            });
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseExited(MouseEvent e) {
                    if (hoveredIndex != -1) {
                        hoveredIndex = -1;
                        ensureAnimRunning();
                    }
                }
            });
        }

        void setTitle(String chartTitle) {
            this.chartTitle = chartTitle;
        }

        void setData(List<ChartDatum> data) {
            this.data = data != null ? data : List.of();
            this.hoverLevels = new float[this.data.size()];
            if (isShowing()) {
                restartIntro();
            } else {
                introProgress = 1f;
                repaint();
            }
        }

        private void restartIntro() {
            introStartNs = System.nanoTime();
            introProgress = 0.01f;
            ensureAnimRunning();
        }

        private void ensureAnimRunning() {
            if (!animTimer.isRunning()) {
                animTimer.start();
            }
        }

        private void tickAnimation() {
            boolean needMore = false;
            if (introProgress < 1f) {
                double elapsedMs = (System.nanoTime() - introStartNs) / 1_000_000.0;
                introProgress = (float) Math.min(1.0, elapsedMs / 820.0);
                if (introProgress < 1f) needMore = true;
            }
            for (int i = 0; i < hoverLevels.length; i++) {
                float target = (i == hoveredIndex) ? 1f : 0f;
                float diff = target - hoverLevels[i];
                if (Math.abs(diff) > 0.02f) {
                    hoverLevels[i] += diff * 0.25f;
                    needMore = true;
                } else {
                    hoverLevels[i] = target;
                }
            }
            repaint();
            if (!needMore) {
                animTimer.stop();
            }
        }

        private int hitTest(int mx, int my) {
            double dx = mx - cx;
            double dy = -(my - cy);
            double dist = Math.hypot(dx, dy);
            if (dist < innerR || dist > outerR + 10) return -1;
            double angle = Math.toDegrees(Math.atan2(dy, dx));
            if (angle < 0) angle += 360.0;
            for (Map.Entry<Integer, double[]> e : arcAngles.entrySet()) {
                double start = e.getValue()[0];
                double extent = e.getValue()[1];
                double rel = (angle - start + 360.0) % 360.0;
                if (rel <= extent) return e.getKey();
            }
            return -1;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            Theme.enableTextAA(g2);
            int w = getWidth();
            int h = getHeight();

            g2.setColor(Theme.BG_SUBTLE);
            g2.fill(new RoundRectangle2D.Double(0, 0, w - 1, h - 1, 12, 12));
            g2.setColor(new Color(Theme.BORDER_COLOR.getRed(), Theme.BORDER_COLOR.getGreen(), Theme.BORDER_COLOR.getBlue(), 190));
            g2.draw(new RoundRectangle2D.Double(0.5, 0.5, w - 2, h - 2, 12, 12));

            g2.setFont(Theme.FONT_SMALL_BOLD);
            g2.setColor(Theme.TEXT_SECONDARY);
            g2.drawString(chartTitle.toUpperCase(), 16, 23);

            int total = data.stream().mapToInt(ChartDatum::value).sum();
            int legendReserve = Math.max(240, Math.min(360, w / 2));
            int availLeft = Math.max(110, w - legendReserve - 36);
            int diameter = Math.min(Math.max(96, h - 54), availLeft);
            outerR = diameter / 2;
            innerR = (int) (outerR * 0.60);
            cx = 28 + outerR;
            cy = 24 + (h - 24) / 2;

            float sweepScale = easeOutCubic(isShowing() ? introProgress : 1f);
            arcAngles.clear();
            if (total == 0) {
                g2.setColor(Theme.BORDER_COLOR);
                g2.setStroke(new BasicStroke(14f));
                g2.drawOval(cx - outerR + 7, cy - outerR + 7, diameter - 14, diameter - 14);
            } else {
                double angle = 90.0;
                for (int i = 0; i < data.size(); i++) {
                    ChartDatum d = data.get(i);
                    if (d.value <= 0) continue;
                    double fullExtent = (d.value / (double) total) * 360.0;
                    double extent = fullExtent * sweepScale;
                    double gap = fullExtent > 6 ? Math.min(2.2, extent * 0.15) : 0.0;
                    double normStart = ((angle - extent) % 360.0 + 360.0) % 360.0;
                    arcAngles.put(i, new double[]{normStart, extent});

                    float hov = i < hoverLevels.length ? hoverLevels[i] : 0f;
                    double rMod = hov * 6.0;
                    g2.setColor(hov > 0.25f ? d.color.brighter() : d.color);
                    g2.fill(new Arc2D.Double(
                            cx - outerR - rMod, cy - outerR - rMod,
                            (outerR + rMod) * 2.0, (outerR + rMod) * 2.0,
                            normStart + gap * 0.5, Math.max(0.5, extent - gap), Arc2D.PIE));
                    angle -= extent;
                }
                g2.setColor(Theme.BG_SUBTLE);
                g2.fillOval(cx - innerR, cy - innerR, innerR * 2, innerR * 2);
            }

            int shownTotal = isShowing() && introProgress < 0.99f ? Math.round(total * sweepScale) : total;
            String centerNum = hoveredIndex >= 0 ? String.valueOf(data.get(hoveredIndex).value) : String.valueOf(shownTotal);
            String centerSub = hoveredIndex >= 0 ? data.get(hoveredIndex).label : "Total Units";
            g2.setFont(Theme.FONT_TITLE);
            g2.setColor(Theme.TEXT_MAIN);
            int nw = g2.getFontMetrics().stringWidth(centerNum);
            g2.drawString(centerNum, cx - nw / 2, cy + 4);
            g2.setFont(Theme.FONT_SMALL);
            g2.setColor(Theme.TEXT_MUTED);
            int sw = g2.getFontMetrics().stringWidth(centerSub);
            g2.drawString(centerSub, cx - sw / 2, cy + 18);

            int lx = Math.max(cx + outerR + 32, w - legendReserve);
            int barColW = Math.max(80, w - lx - 22);
            int ly = Math.max(48, cy - (data.size() * 34) / 2 + 12);
            for (int i = 0; i < data.size(); i++) {
                ChartDatum d = data.get(i);
                float hov = i < hoverLevels.length ? hoverLevels[i] : 0f;
                int pct = total > 0 ? Math.round((d.value * 100f) / total) : 0;

                g2.setColor(d.color);
                g2.fill(new RoundRectangle2D.Double(lx, ly - 10, 10, 10, 3, 3));
                g2.setFont(hov > 0.3f ? Theme.FONT_SMALL_BOLD : Theme.FONT_SMALL);
                g2.setColor(hov > 0.3f ? Color.WHITE : Theme.TEXT_SECONDARY);
                g2.drawString(d.label, lx + 16, ly - 1);

                String rightStat = d.value + " (" + pct + "%)";
                g2.setFont(Theme.FONT_SMALL_BOLD);
                g2.setColor(hov > 0.3f ? Color.WHITE : Theme.TEXT_MAIN);
                int rw = g2.getFontMetrics().stringWidth(rightStat);
                g2.drawString(rightStat, lx + barColW - rw, ly - 1);

                int trackY = ly + 5;
                g2.setColor(Theme.BG_INPUT);
                g2.fill(new RoundRectangle2D.Double(lx, trackY, barColW, 5, 4, 4));
                if (d.value > 0 && total > 0) {
                    int fillW = Math.max(6, Math.round((d.value / (float) total) * barColW * sweepScale));
                    g2.setColor(hov > 0.25f ? d.color.brighter() : d.color);
                    g2.fill(new RoundRectangle2D.Double(lx, trackY, fillW, 5, 4, 4));
                }
                ly += 34;
            }
            g2.dispose();
        }
    }
}
