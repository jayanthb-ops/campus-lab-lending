package com.campuslab.ui;

import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.border.Border;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.plaf.basic.BasicSplitPaneDivider;
import javax.swing.plaf.basic.BasicSplitPaneUI;
import javax.swing.plaf.basic.BasicTabbedPaneUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableColumn;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

/**
 * Unified "Carbon & Crimson" (Meridian High-Contrast) Dark Color Scheme.
 * Features a 4-tier carbon surface hierarchy for crisp elevation contrast, custom dark ScrollBar/SplitPane/TabbedPane UIs,
 * anti-aliased LCD typography without fractional-metric clipping, rounded status pills, and tactile buttons.
 */
public final class Theme {
    // 1. 4-Tier Carbon Surface Hierarchy
    public static final Color BG_APP = new Color(13, 16, 21);          // #0D1015 - Base App & Canvas
    public static final Color BG_CANVAS = new Color(13, 16, 21);       // #0D1015 - Workspace Canvas
    public static final Color BG_HEADER = new Color(17, 20, 27);       // #11141B - Top Header & Chrome
    public static final Color BG_RAIL = new Color(17, 20, 27);         // #11141B - Left Navigation Rail
    public static final Color BG_RAIL_HOVER = new Color(30, 35, 46);   // #1E232E - Rail Hover
    public static final Color BG_RAIL_ACTIVE = new Color(76, 18, 27);  // #4C121B - Rail Active Item (Deep Crimson)
    public static final Color BG_CARD = new Color(22, 26, 34);         // #161A22 - Elevated Card Surface
    public static final Color BG_SUBTLE = new Color(30, 35, 46);       // #1E232E - Inset / Table Header / Controls
    public static final Color BG_INPUT = new Color(10, 13, 18);        // #0A0D12 - Recessed Text Inputs
    public static final Color BG_ROW_ALT = new Color(26, 31, 41);      // #1A1F29 - Alternating Table Row
    public static final Color BG_ROW_HOVER = new Color(34, 40, 54);    // #222836 - Table Row Hover
    public static final Color BG_ROW_SEL = new Color(76, 18, 27);      // #4C121B - Table Selection Row

    // 2. Hero Gradient & Borders
    public static final Color HERO_START = new Color(13, 16, 21);      // #0D1015
    public static final Color HERO_END = new Color(76, 18, 27);        // #4C121B
    public static final Color BORDER_COLOR = new Color(42, 49, 64);    // #2A3140 - Hairline Card Border
    public static final Color TABLE_GRID = new Color(36, 43, 56);      // #242B38 - Subtle Table Gridline
    public static final Color INPUT_BORDER = new Color(56, 66, 86);    // #384256 - Interactive Control Border

    // 3. Brand & Semantic Accents (Meridian Crimson & Emerald)
    public static final Color PRIMARY = new Color(230, 25, 42);        // #E6192A - Crimson
    public static final Color PRIMARY_DARK = new Color(184, 0, 14);    // #B8000E - Deep Crimson
    public static final Color LINK_BLUE = new Color(147, 197, 253);    // #93C5FD - Crisp Ice-Blue IDs/Info
    public static final Color LIVE_TEAL = new Color(52, 211, 153);     // #34D399 - Emerald Live Accent
    public static final Color LIVE_TEAL_DARK = new Color(5, 150, 105); // #059669 - Emerald Button Base
    public static final Color LIVE_BG = new Color(6, 78, 59);          // #064E3B
    public static final Color SUCCESS = new Color(52, 211, 153);       // #34D399
    public static final Color SUCCESS_DARK = new Color(16, 185, 129);  // #10B981
    public static final Color WARNING = new Color(251, 191, 36);       // #FBBF24
    public static final Color DANGER = new Color(251, 113, 133);       // #FB7185
    public static final Color DANGER_DARK = new Color(185, 28, 28);    // #B91C1C
    public static final Color CHART_VIOLET = new Color(196, 181, 253); // #C4B5FD
    public static final Color CHART_SKY = new Color(56, 189, 248);     // #38BDF8
    public static final Color SLATE_PILL = new Color(100, 116, 139);   // #64748B

    // 4. Semantic Dark-Mode Pill Tints
    public static final Color PILL_GREEN_BG = new Color(6, 78, 59);
    public static final Color PILL_GREEN_FG = new Color(110, 231, 183);
    public static final Color PILL_TEAL_BG = new Color(6, 95, 70);
    public static final Color PILL_TEAL_FG = new Color(110, 231, 183);
    public static final Color PILL_AMBER_BG = new Color(120, 53, 15);
    public static final Color PILL_AMBER_FG = new Color(252, 211, 77);
    public static final Color PILL_BLUE_BG = new Color(30, 58, 95);
    public static final Color PILL_BLUE_FG = new Color(147, 197, 253);
    public static final Color PILL_RED_BG = new Color(102, 20, 32);
    public static final Color PILL_RED_FG = new Color(253, 164, 175);
    public static final Color PILL_SLATE_BG = new Color(30, 35, 46);
    public static final Color PILL_SLATE_FG = new Color(203, 213, 225);

    // 5. Typography Colors
    public static final Color TEXT_MAIN = new Color(241, 245, 249);    // #F1F5F9
    public static final Color TEXT_SECONDARY = new Color(203, 213, 225);// #CBD5E1
    public static final Color TEXT_MUTED = new Color(148, 163, 184);   // #94A3B8
    public static final Color TEXT_DIM = new Color(100, 116, 139);     // #64748B

    public static final String UI_FONT_FAMILY = resolveUiFontFamily();
    public static final Font FONT_HERO = new Font(UI_FONT_FAMILY, Font.BOLD, 20);
    public static final Font FONT_TITLE = new Font(UI_FONT_FAMILY, Font.BOLD, 16);
    public static final Font FONT_HEADING = new Font(UI_FONT_FAMILY, Font.BOLD, 14);
    public static final Font FONT_BODY = new Font(UI_FONT_FAMILY, Font.PLAIN, 13);
    public static final Font FONT_BOLD = new Font(UI_FONT_FAMILY, Font.BOLD, 13);
    public static final Font FONT_SMALL = new Font(UI_FONT_FAMILY, Font.PLAIN, 11);
    public static final Font FONT_SMALL_BOLD = new Font(UI_FONT_FAMILY, Font.BOLD, 11);

    private Theme() {
    }

    private static String resolveUiFontFamily() {
        String[] families = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
        for (String preferred : new String[]{"Noto Sans", "Inter", "Liberation Sans", "DejaVu Sans"}) {
            for (String f : families) {
                if (f.equalsIgnoreCase(preferred)) {
                    return f;
                }
            }
        }
        return "SansSerif";
    }

    /**
     * Enables smooth anti-aliasing and LCD text rendering while preserving integer FontMetrics
     * so Swing JLabels never clip their final character.
     */
    public static void enableTextAA(Graphics g) {
        if (g instanceof Graphics2D g2) {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);
        }
    }

    public static void applyLookAndFeel() {
        System.setProperty("awt.useSystemAAFontSettings", "lcd");
        System.setProperty("swing.aatext", "true");
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        UIManager.put("awt.font.desktophints",
                Toolkit.getDefaultToolkit().getDesktopProperty("awt.font.desktophints"));

        UIManager.put("Panel.background", BG_APP);
        UIManager.put("OptionPane.background", BG_CARD);
        UIManager.put("OptionPane.messageForeground", TEXT_MAIN);
        UIManager.put("Dialog.background", BG_CARD);
        UIManager.put("Label.font", FONT_BODY);
        UIManager.put("Label.foreground", TEXT_MAIN);
        UIManager.put("Button.font", FONT_BOLD);
        UIManager.put("Button.background", BG_SUBTLE);
        UIManager.put("Button.foreground", TEXT_MAIN);
        UIManager.put("TextField.font", FONT_BODY);
        UIManager.put("TextField.background", BG_INPUT);
        UIManager.put("TextField.foreground", TEXT_MAIN);
        UIManager.put("TextField.caretForeground", TEXT_MAIN);
        UIManager.put("PasswordField.font", FONT_BODY);
        UIManager.put("PasswordField.background", BG_INPUT);
        UIManager.put("PasswordField.foreground", TEXT_MAIN);
        UIManager.put("PasswordField.caretForeground", TEXT_MAIN);
        UIManager.put("TextArea.font", FONT_BODY);
        UIManager.put("TextArea.background", BG_INPUT);
        UIManager.put("TextArea.foreground", TEXT_MAIN);
        UIManager.put("TextArea.caretForeground", TEXT_MAIN);
        UIManager.put("ComboBox.font", FONT_BODY);
        UIManager.put("ComboBox.background", BG_SUBTLE);
        UIManager.put("ComboBox.foreground", TEXT_MAIN);
        UIManager.put("ComboBox.selectionBackground", PILL_BLUE_BG);
        UIManager.put("ComboBox.selectionForeground", PILL_BLUE_FG);
        UIManager.put("ComboBox.buttonBackground", BG_SUBTLE);
        UIManager.put("ComboBox.buttonShadow", BORDER_COLOR);
        UIManager.put("ComboBox.buttonDarkShadow", BORDER_COLOR);
        UIManager.put("ComboBox.buttonHighlight", INPUT_BORDER);
        UIManager.put("Spinner.background", BG_INPUT);
        UIManager.put("Spinner.foreground", TEXT_MAIN);
        UIManager.put("List.background", BG_CARD);
        UIManager.put("List.foreground", TEXT_MAIN);
        UIManager.put("List.selectionBackground", BG_ROW_SEL);
        UIManager.put("List.selectionForeground", TEXT_MAIN);
        UIManager.put("Table.font", FONT_BODY);
        UIManager.put("Table.background", BG_CARD);
        UIManager.put("Table.foreground", TEXT_MAIN);
        UIManager.put("TableHeader.font", FONT_SMALL_BOLD);
        UIManager.put("TableHeader.background", BG_SUBTLE);
        UIManager.put("TableHeader.foreground", TEXT_MUTED);
        UIManager.put("TabbedPane.font", FONT_BOLD);
        UIManager.put("TabbedPane.background", BG_SUBTLE);
        UIManager.put("TabbedPane.foreground", TEXT_MAIN);
        UIManager.put("TabbedPane.selected", BG_CARD);
        UIManager.put("TabbedPane.contentAreaColor", BG_APP);
        UIManager.put("TabbedPane.contentBorderInsets", new Insets(2, 2, 2, 2));
        UIManager.put("ScrollPane.background", BG_CARD);
        UIManager.put("ScrollPane.border", BorderFactory.createLineBorder(BORDER_COLOR, 1));
        UIManager.put("ScrollBarUI", DarkScrollBarUI.class.getName());
        UIManager.put("ScrollBar.width", 10);
        UIManager.put("Viewport.background", BG_CARD);
        UIManager.put("CheckBox.background", BG_CARD);
        UIManager.put("CheckBox.foreground", TEXT_MAIN);
        UIManager.put("TitledBorder.titleColor", TEXT_MUTED);
    }

    /**
     * Vertical-scrolling container that always matches the viewport width, preventing unintended horizontal scrollbars.
     */
    public static class ScrollablePanel extends JPanel implements Scrollable {
        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 64;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }

    /**
     * Sleek dark-mode scrollbar UI replacing Metal's bright silver bars and square arrow buttons.
     */
    public static class DarkScrollBarUI extends BasicScrollBarUI {
        public static ComponentUI createUI(JComponent c) {
            return new DarkScrollBarUI();
        }

        @Override
        protected void configureScrollBarColors() {
            this.trackColor = BG_HEADER;
            this.thumbColor = INPUT_BORDER;
            this.thumbDarkShadowColor = BG_HEADER;
            this.thumbHighlightColor = INPUT_BORDER;
            this.thumbLightShadowColor = BG_HEADER;
        }

        @Override
        protected JButton createDecreaseButton(int orientation) {
            return zeroButton();
        }

        @Override
        protected JButton createIncreaseButton(int orientation) {
            return zeroButton();
        }

        private static JButton zeroButton() {
            JButton b = new JButton();
            b.setPreferredSize(new Dimension(0, 0));
            b.setMinimumSize(new Dimension(0, 0));
            b.setMaximumSize(new Dimension(0, 0));
            return b;
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
            g.setColor(BG_HEADER);
            g.fillRect(r.x, r.y, r.width, r.height);
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            if (r.isEmpty() || !scrollbar.isEnabled()) return;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(isDragging || isThumbRollover() ? PRIMARY : INPUT_BORDER);
            int pad = 2;
            g2.fill(new RoundRectangle2D.Double(
                    r.x + pad, r.y + pad,
                    Math.max(4, r.width - pad * 2),
                    Math.max(4, r.height - pad * 2), 6, 6));
            g2.dispose();
        }
    }

    /**
     * Anti-aliased rounded border with optional inner padding insets.
     */
    public static class RoundedBorder extends AbstractBorder {
        private final Color color;
        private final float thickness;
        private final int radius;
        private final Insets insets;

        public RoundedBorder(Color color, float thickness, int radius, Insets padding) {
            this.color = color;
            this.thickness = thickness;
            this.radius = radius;
            int t = Math.max(1, Math.round(thickness));
            this.insets = new Insets(padding.top + t, padding.left + t, padding.bottom + t, padding.right + t);
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return (Insets) insets.clone();
        }

        @Override
        public Insets getBorderInsets(Component c, Insets target) {
            target.top = insets.top;
            target.left = insets.left;
            target.bottom = insets.bottom;
            target.right = insets.right;
            return target;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(thickness));
            float off = thickness / 2f;
            g2.draw(new RoundRectangle2D.Float(
                    x + off, y + off,
                    Math.max(1f, width - thickness),
                    Math.max(1f, height - thickness),
                    radius, radius));
            g2.dispose();
        }
    }

    /**
     * Anti-aliased rounded container card with subtle 1px dark border.
     */
    public static class RoundedPanel extends JPanel {
        private final int radius;
        private Color borderColor;

        public RoundedPanel(int radius, Color bg, Color borderColor) {
            this.radius = radius;
            this.borderColor = borderColor;
            setBackground(bg);
            setOpaque(false);
        }

        public void setBorderColor(Color borderColor) {
            this.borderColor = borderColor;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            enableTextAA(g2);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            int w = getWidth();
            int h = getHeight();
            Shape round = new RoundRectangle2D.Double(0.5, 0.5, Math.max(1, w - 1.0), Math.max(1, h - 1.0), radius, radius);
            g2.setColor(getBackground());
            g2.fill(round);
            if (borderColor != null) {
                g2.setColor(borderColor);
                g2.setStroke(new BasicStroke(1.1f));
                g2.draw(round);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Tactile dark-mode rounded button with subtle vertical gradient, hover border glow, and clear disabled state.
     */
    public static class RoundedButton extends JButton {
        private Color normalBg;
        private Color hoverBg;
        private Color normalFg;
        private Color outlineColor;
        private final int radius;
        private boolean hovered = false;

        public RoundedButton(String text, Color normalBg, Color hoverBg, Color normalFg, Color outlineColor, int radius) {
            super(text);
            this.normalBg = normalBg;
            this.hoverBg = hoverBg;
            this.normalFg = normalFg;
            this.outlineColor = outlineColor;
            this.radius = radius;
            setFont(FONT_BOLD);
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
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

        public void setPalette(Color normalBg, Color hoverBg, Color normalFg, Color outlineColor) {
            this.normalBg = normalBg;
            this.hoverBg = hoverBg;
            this.normalFg = normalFg;
            this.outlineColor = outlineColor;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            enableTextAA(g2);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            int w = getWidth();
            int h = getHeight();
            boolean pressed = getModel().isPressed();

            Color topColor;
            Color botColor;
            Color fg;
            Color border = outlineColor;

            if (!isEnabled()) {
                topColor = BG_SUBTLE;
                botColor = BG_HEADER;
                fg = TEXT_DIM;
                border = BORDER_COLOR;
            } else if (pressed) {
                topColor = darken(hoverBg, 0.88f);
                botColor = darken(hoverBg, 0.80f);
                fg = normalFg;
                border = outlineColor != null ? PRIMARY : null;
            } else if (hovered) {
                topColor = lighten(hoverBg, 1.08f);
                botColor = hoverBg;
                fg = normalFg;
                border = outlineColor != null ? PRIMARY : null;
            } else {
                topColor = lighten(normalBg, 1.06f);
                botColor = normalBg;
                fg = normalFg;
            }

            Shape shape = new RoundRectangle2D.Double(0.5, pressed ? 1.5 : 0.5, Math.max(1, w - 1.5), Math.max(1, h - 2.0), radius, radius);
            g2.setPaint(new GradientPaint(0, 0, topColor, 0, h, botColor));
            g2.fill(shape);

            if (border != null) {
                g2.setColor(border);
                g2.setStroke(new BasicStroke(1.1f));
                g2.draw(shape);
            } else if (isEnabled()) {
                g2.setColor(new Color(255, 255, 255, 34));
                g2.draw(new RoundRectangle2D.Double(1.5, pressed ? 2.5 : 1.5, Math.max(1, w - 3.5), Math.max(1, h - 4.0), Math.max(2, radius - 1), Math.max(2, radius - 1)));
            }
            g2.dispose();
            setForeground(fg);
            super.paintComponent(g);
        }

        private static Color lighten(Color c, float factor) {
            return new Color(
                    Math.min(255, Math.round(c.getRed() * factor)),
                    Math.min(255, Math.round(c.getGreen() * factor)),
                    Math.min(255, Math.round(c.getBlue() * factor)));
        }

        private static Color darken(Color c, float factor) {
            return new Color(
                    Math.max(0, Math.round(c.getRed() * factor)),
                    Math.max(0, Math.round(c.getGreen() * factor)),
                    Math.max(0, Math.round(c.getBlue() * factor)));
        }
    }

    public static RoundedPanel roundedCard(int paddingV, int paddingH) {
        RoundedPanel p = new RoundedPanel(16, BG_CARD, BORDER_COLOR);
        p.setLayout(new BorderLayout(8, 10));
        p.setBorder(BorderFactory.createEmptyBorder(paddingV, paddingH, paddingV, paddingH));
        return p;
    }

    public static Border cardBorder() {
        return new RoundedBorder(BORDER_COLOR, 1f, 14, new Insets(14, 16, 14, 16));
    }

    public static Border floatingCardBorder() {
        return cardBorder();
    }

    public static Border titledCardBorder(String title) {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        new RoundedBorder(BORDER_COLOR, 1f, 14, new Insets(2, 2, 2, 2)), title),
                BorderFactory.createEmptyBorder(10, 12, 10, 12));
    }

    public static void styleTextField(JTextField field) {
        styleTextField(field, null);
    }

    public static void styleTextField(JTextField field, String placeholder) {
        field.setBackground(BG_INPUT);
        field.setForeground(TEXT_MAIN);
        field.setCaretColor(TEXT_MAIN);
        field.setFont(FONT_BODY);
        Border normal = new RoundedBorder(INPUT_BORDER, 1f, 12, new Insets(5, 11, 5, 11));
        Border focused = new RoundedBorder(PRIMARY, 1.8f, 12, new Insets(4, 10, 4, 10));
        field.setBorder(normal);
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                field.setBorder(focused);
            }

            @Override
            public void focusLost(FocusEvent e) {
                field.setBorder(normal);
            }
        });
        if (placeholder != null && !placeholder.isBlank()) {
            field.putClientProperty("JTextField.placeholderText", placeholder);
        }
    }

    public static JTextField searchField(int cols, String placeholder) {
        JTextField tf = new JTextField(cols) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D bg = (Graphics2D) g.create();
                enableTextAA(bg);
                bg.setColor(getBackground());
                bg.fill(new RoundRectangle2D.Double(0.5, 0.5, Math.max(1, getWidth() - 1), Math.max(1, getHeight() - 1), 12, 12));
                bg.dispose();
                super.paintComponent(g);
                if (getText().isEmpty() && !isFocusOwner() && placeholder != null) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    enableTextAA(g2);
                    g2.setColor(TEXT_DIM);
                    g2.setFont(getFont());
                    Insets ins = getInsets();
                    FontMetrics fm = g2.getFontMetrics();
                    int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                    g2.drawString(placeholder, ins.left, y);
                    g2.dispose();
                }
            }
        };
        tf.setOpaque(false);
        styleTextField(tf, placeholder);
        return tf;
    }

    public static void styleTextArea(JTextArea area, boolean editable) {
        area.setEditable(editable);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(FONT_BODY);
        area.setBackground(editable ? BG_INPUT : BG_SUBTLE);
        area.setForeground(TEXT_MAIN);
        area.setCaretColor(TEXT_MAIN);
        area.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
    }

    public static <T> void styleComboBox(JComboBox<T> box) {
        box.setBackground(BG_SUBTLE);
        box.setForeground(TEXT_MAIN);
        box.setFont(FONT_BODY);
        box.setBorder(new RoundedBorder(INPUT_BORDER, 1f, 12, new Insets(1, 4, 1, 2)));
        box.setRenderer(styledComboRenderer(null));
        box.setUI(new BasicComboBoxUI() {
            @Override
            protected javax.swing.plaf.basic.ComboPopup createPopup() {
                javax.swing.plaf.basic.BasicComboPopup popup = new javax.swing.plaf.basic.BasicComboPopup(comboBox) {
                    @Override
                    protected void configurePopup() {
                        super.configurePopup();
                        setBorder(new RoundedBorder(INPUT_BORDER, 1f, 12, new Insets(2, 2, 2, 2)));
                        setBackground(BG_CARD);
                    }

                    @Override
                    protected void configureList() {
                        super.configureList();
                        list.setBackground(BG_CARD);
                        list.setForeground(TEXT_MAIN);
                        list.setSelectionBackground(BG_ROW_SEL);
                        list.setSelectionForeground(Color.WHITE);
                        list.setFont(FONT_BODY);
                        list.setFixedCellHeight(32);
                    }
                };
                return popup;
            }

            @Override
            protected JButton createArrowButton() {
                JButton btn = new JButton() {
                    @Override
                    protected void paintComponent(Graphics g) {
                        super.paintComponent(g);
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        g2.setColor(TEXT_MUTED);
                        g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                        int cx = getWidth() / 2;
                        int cy = getHeight() / 2;
                        java.awt.geom.Path2D chev = new java.awt.geom.Path2D.Float();
                        chev.moveTo(cx - 4, cy - 2);
                        chev.lineTo(cx, cy + 3);
                        chev.lineTo(cx + 4, cy - 2);
                        g2.draw(chev);
                        g2.dispose();
                    }
                };
                btn.setPreferredSize(new Dimension(24, 24));
                btn.setBackground(BG_SUBTLE);
                btn.setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, BORDER_COLOR));
                btn.setFocusPainted(false);
                btn.setContentAreaFilled(true);
                return btn;
            }
        });
    }

    /**
     * Dark-mode padded ListCellRenderer for JComboBox items (both closed display & open popup list).
     */
    public static DefaultListCellRenderer styledComboRenderer(java.util.function.Function<Object, String> formatter) {
        return new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                JLabel lbl = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (formatter != null && value != null) {
                    String txt = formatter.apply(value);
                    if (txt != null) lbl.setText(txt);
                }
                lbl.setFont(FONT_BODY);
                if (index == -1) {
                    lbl.setBackground(BG_SUBTLE);
                    lbl.setForeground(TEXT_MAIN);
                    lbl.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 4));
                } else {
                    lbl.setBackground(isSelected ? BG_ROW_SEL : BG_CARD);
                    lbl.setForeground(isSelected ? Color.WHITE : TEXT_MAIN);
                    lbl.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
                }
                return lbl;
            }
        };
    }

    public static void styleSpinner(JSpinner spinner) {
        spinner.setBorder(new RoundedBorder(INPUT_BORDER, 1f, 12, new Insets(1, 2, 1, 2)));
        spinner.setBackground(BG_INPUT);
        if (spinner.getEditor() instanceof JSpinner.DefaultEditor de) {
            JFormattedTextField tf = de.getTextField();
            tf.setBackground(BG_INPUT);
            tf.setForeground(TEXT_MAIN);
            tf.setCaretColor(TEXT_MAIN);
            tf.setFont(FONT_BODY);
            tf.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
            if (tf.getFormatter() instanceof javax.swing.text.DefaultFormatter fmt) {
                fmt.setAllowsInvalid(false);
                fmt.setCommitsOnValidEdit(true);
            }
        }
        for (Component c : spinner.getComponents()) {
            if (c instanceof JButton b) {
                b.setBackground(BG_SUBTLE);
                b.setForeground(TEXT_MAIN);
                b.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
                b.setFocusPainted(false);
            }
        }
    }

    public static void styleSplitPane(JSplitPane splitPane) {
        splitPane.setBorder(null);
        splitPane.setOpaque(false);
        splitPane.setDividerSize(10);
        splitPane.setUI(new BasicSplitPaneUI() {
            @Override
            public BasicSplitPaneDivider createDefaultDivider() {
                return new BasicSplitPaneDivider(this) {
                    @Override
                    public void paint(Graphics g) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setColor(BG_CANVAS);
                        g2.fillRect(0, 0, getWidth(), getHeight());
                        g2.setColor(INPUT_BORDER);
                        if (splitPane.getOrientation() == JSplitPane.HORIZONTAL_SPLIT) {
                            int x = getWidth() / 2 - 1;
                            int y = Math.max(24, getHeight() / 2 - 22);
                            g2.fill(new RoundRectangle2D.Double(x, y, 3, 44, 3, 3));
                        } else {
                            int y = getHeight() / 2 - 1;
                            int x = Math.max(24, getWidth() / 2 - 22);
                            g2.fill(new RoundRectangle2D.Double(x, y, 44, 3, 3, 3));
                        }
                        g2.dispose();
                    }
                };
            }
        });
    }

    public static void styleTabbedPane(JTabbedPane tabs) {
        tabs.setFont(FONT_BOLD);
        tabs.setBackground(BG_HEADER);
        tabs.setForeground(TEXT_MAIN);
        tabs.setOpaque(false);
        tabs.setUI(new BasicTabbedPaneUI() {
            @Override
            protected void installDefaults() {
                super.installDefaults();
                tabAreaInsets = new Insets(4, 2, 6, 2);
                contentBorderInsets = new Insets(1, 0, 0, 0);
                tabInsets = new Insets(7, 14, 7, 14);
                selectedTabPadInsets = new Insets(0, 0, 0, 0);
            }

            @Override
            protected void paintTabBackground(Graphics g, int tabPlacement, int tabIndex,
                                              int x, int y, int w, int h, boolean isSelected) {
                Graphics2D g2 = (Graphics2D) g.create();
                enableTextAA(g2);
                g2.setColor(isSelected ? BG_CARD : BG_HEADER);
                g2.fill(new RoundRectangle2D.Double(x + 2, y + 2, w - 4, h - 2, 8, 8));
                g2.dispose();
            }

            @Override
            protected void paintTabBorder(Graphics g, int tabPlacement, int tabIndex,
                                          int x, int y, int w, int h, boolean isSelected) {
                Graphics2D g2 = (Graphics2D) g.create();
                enableTextAA(g2);
                if (isSelected) {
                    g2.setColor(PRIMARY);
                    g2.fillRect(x + 6, y + h - 3, w - 12, 3);
                } else {
                    g2.setColor(BORDER_COLOR);
                    g2.draw(new RoundRectangle2D.Double(x + 2, y + 2, w - 4, h - 2, 8, 8));
                }
                g2.dispose();
            }

            @Override
            protected void paintContentBorder(Graphics g, int tabPlacement, int selectedIndex) {
                g.setColor(BORDER_COLOR);
                int y = calculateTabAreaHeight(tabPlacement, runCount, maxTabHeight);
                g.drawLine(0, y, tabPane.getWidth(), y);
            }

            @Override
            protected void paintFocusIndicator(Graphics g, int tabPlacement, Rectangle[] rects,
                                               int tabIndex, Rectangle iconRect, Rectangle textRect, boolean isSelected) {
            }

            @Override
            protected void paintText(Graphics g, int tabPlacement, Font font, FontMetrics metrics,
                                     int tabIndex, String title, Rectangle textRect, boolean isSelected) {
                Graphics2D g2 = (Graphics2D) g.create();
                enableTextAA(g2);
                g2.setFont(font);
                g2.setColor(isSelected ? TEXT_MAIN : TEXT_MUTED);
                g2.drawString(title, textRect.x, textRect.y + metrics.getAscent());
                g2.dispose();
            }
        });
    }

    public static JPanel fieldPair(String labelText, JComponent control) {
        JPanel pair = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        pair.setOpaque(false);
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(FONT_SMALL_BOLD);
        lbl.setForeground(TEXT_MUTED);
        pair.add(lbl);
        pair.add(control);
        return pair;
    }

    public static JButton primaryButton(String text) {
        RoundedButton b = new RoundedButton(text, PRIMARY_DARK, PRIMARY, Color.WHITE, null, 12);
        b.setBorder(BorderFactory.createEmptyBorder(7, 15, 7, 15));
        return b;
    }

    public static JButton successButton(String text) {
        RoundedButton b = new RoundedButton(text, LIVE_TEAL_DARK, LIVE_TEAL, Color.WHITE, null, 12);
        b.setBorder(BorderFactory.createEmptyBorder(7, 15, 7, 15));
        return b;
    }

    public static JButton secondaryButton(String text) {
        RoundedButton b = new RoundedButton(text, BG_SUBTLE, new Color(42, 50, 66), TEXT_MAIN, INPUT_BORDER, 12);
        b.setBorder(BorderFactory.createEmptyBorder(7, 15, 7, 15));
        return b;
    }

    public static JButton dangerButton(String text) {
        RoundedButton b = new RoundedButton(text, DANGER_DARK, DANGER, Color.WHITE, null, 12);
        b.setBorder(BorderFactory.createEmptyBorder(7, 15, 7, 15));
        return b;
    }

    public static JButton compactPrimaryButton(String text) {
        RoundedButton b = new RoundedButton(text, PRIMARY_DARK, PRIMARY, Color.WHITE, null, 10);
        b.setFont(new Font(UI_FONT_FAMILY, Font.BOLD, 12));
        b.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        return b;
    }

    public static JButton compactSecondaryButton(String text) {
        RoundedButton b = new RoundedButton(text, BG_SUBTLE, new Color(42, 50, 66), TEXT_MAIN, INPUT_BORDER, 10);
        b.setFont(new Font(UI_FONT_FAMILY, Font.BOLD, 12));
        b.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        return b;
    }

    public static JButton compactSuccessButton(String text) {
        RoundedButton b = new RoundedButton(text, LIVE_TEAL_DARK, LIVE_TEAL, Color.WHITE, null, 10);
        b.setFont(new Font(UI_FONT_FAMILY, Font.BOLD, 12));
        b.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        return b;
    }

    public static JButton compactDangerButton(String text) {
        RoundedButton b = new RoundedButton(text, DANGER_DARK, DANGER, Color.WHITE, null, 10);
        b.setFont(new Font(UI_FONT_FAMILY, Font.BOLD, 12));
        b.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        return b;
    }

    public static void setButtonActive(RoundedButton btn, boolean active) {
        if (active) {
            btn.setPalette(PRIMARY_DARK, PRIMARY, Color.WHITE, null);
        } else {
            btn.setPalette(BG_SUBTLE, new Color(42, 50, 66), TEXT_MAIN, INPUT_BORDER);
        }
    }

    public static JButton statusPillButton(String text) {
        JButton btn = new RoundedButton(text, PILL_BLUE_BG, PRIMARY_DARK, PILL_BLUE_FG, PRIMARY, 12);
        btn.setFont(FONT_SMALL_BOLD);
        btn.setBorder(BorderFactory.createEmptyBorder(5, 12, 5, 12));
        return btn;
    }

    public static JLabel statusPill(String text, Color bgColor, Color fgColor) {
        JLabel pill = new JLabel(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                enableTextAA(g2);
                g2.setColor(getBackground());
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 12, 12));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        pill.setOpaque(false);
        pill.setBackground(bgColor);
        pill.setForeground(fgColor);
        pill.setFont(FONT_SMALL_BOLD);
        pill.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        return pill;
    }

    public static JLabel statusPill(String text, Color solidBg) {
        return statusPill(text, solidBg, Color.WHITE);
    }

    public static Color pillBgForStatus(String text) {
        if (text == null) return PILL_SLATE_BG;
        String u = text.toUpperCase();
        if (u.contains("LIVE") || u.contains("ACTIVE") || u.contains("IN PROGRESS")) return PILL_TEAL_BG;
        if (u.contains("COMPLETED") || u.contains("APPROVED") || u.contains("VERIFIED")
                || u.contains("AVAILABLE") || u.contains("EXCELLENT") || u.contains("GOOD")) return PILL_GREEN_BG;
        if (u.contains("DAMAGED") || u.contains("MISSING") || u.contains("REJECTED")
                || u.contains("MAINTENANCE") || u.contains("RETIRED") || u.contains("CORRECTIONS")) return PILL_RED_BG;
        if (u.contains("PENDING") || u.contains("SUBMITTED") || u.contains("RETURNED")
                || u.contains("CHECKED OUT") || u.contains("PARTIALLY") || u.contains("FAIR")) return PILL_AMBER_BG;
        return PILL_SLATE_BG;
    }

    public static Color pillFgForStatus(String text) {
        if (text == null) return PILL_SLATE_FG;
        String u = text.toUpperCase();
        if (u.contains("LIVE") || u.contains("ACTIVE") || u.contains("IN PROGRESS")) return PILL_TEAL_FG;
        if (u.contains("COMPLETED") || u.contains("APPROVED") || u.contains("VERIFIED")
                || u.contains("AVAILABLE") || u.contains("EXCELLENT") || u.contains("GOOD")) return PILL_GREEN_FG;
        if (u.contains("DAMAGED") || u.contains("MISSING") || u.contains("REJECTED")
                || u.contains("MAINTENANCE") || u.contains("RETIRED") || u.contains("CORRECTIONS")) return PILL_RED_FG;
        if (u.contains("PENDING") || u.contains("SUBMITTED") || u.contains("RETURNED")
                || u.contains("CHECKED OUT") || u.contains("PARTIALLY") || u.contains("FAIR")) return PILL_AMBER_FG;
        return PILL_SLATE_FG;
    }

    public static Color colorForStatus(String text) {
        return pillFgForStatus(text);
    }

    /**
     * Refined Dark-Mode Table Styling:
     * - Elevated dark header with uppercase labels, subtle column dividers, and crisp bottom accent rule
     * - Generous 44px row height, 14px horizontal cell padding, subtle alternating rows & live row hover highlight
     * - Clean hairline gridlines so columns and rows are clearly defined without visual clutter
     */
    public static void styleTable(JTable table) {
        table.setRowHeight(44);
        table.setBackground(BG_CARD);
        table.setForeground(TEXT_MAIN);
        table.setFillsViewportHeight(true);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(true);
        table.setIntercellSpacing(new Dimension(1, 1));
        table.setGridColor(TABLE_GRID);
        table.setSelectionBackground(BG_ROW_SEL);
        table.setSelectionForeground(Color.WHITE);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setPreferredSize(new Dimension(0, 42));

        if (!Boolean.TRUE.equals(table.getClientProperty("autoFitListenerAdded"))) {
            table.putClientProperty("autoFitListenerAdded", Boolean.TRUE);
            table.getModel().addTableModelListener(e -> fitColumnsToContent(table));
        }

        // Live row hover tracking (idempotent listener registration)
        if (!Boolean.TRUE.equals(table.getClientProperty("hoverListenerAdded"))) {
            table.putClientProperty("hoverListenerAdded", Boolean.TRUE);
            table.putClientProperty("hoveredRow", -1);
            MouseAdapter hoverTracker = new MouseAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    int r = table.rowAtPoint(e.getPoint());
                    Object prev = table.getClientProperty("hoveredRow");
                    if (!Integer.valueOf(r).equals(prev)) {
                        table.putClientProperty("hoveredRow", r);
                        table.repaint();
                    }
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    table.putClientProperty("hoveredRow", -1);
                    table.repaint();
                }
            };
            table.addMouseMotionListener(hoverTracker);
            table.addMouseListener(hoverTracker);
        }

        table.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int r, int c) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, val, sel, foc, r, c);
                lbl.setBackground(BG_SUBTLE);
                lbl.setForeground(TEXT_SECONDARY);
                lbl.setFont(FONT_SMALL_BOLD);
                lbl.setText(val == null ? "" : val.toString().toUpperCase());
                lbl.setHorizontalAlignment(SwingConstants.LEFT);
                lbl.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 2, c < t.getColumnCount() - 1 ? 1 : 0, INPUT_BORDER),
                        BorderFactory.createEmptyBorder(0, 14, 0, 14)));
                return lbl;
            }
        });

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int r, int c) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, val, sel, foc, r, c);
                lbl.setBackground(rowBackground(t, r, sel));
                lbl.setForeground(sel ? Color.WHITE : TEXT_MAIN);
                lbl.setFont(FONT_BODY);
                lbl.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));
                if (val != null) {
                    lbl.setToolTipText(val.toString());
                }
                return lbl;
            }
        });
    }

    /**
     * Wraps a styled JTable in a crisply framed, scroll-optimized dark JScrollPane.
     */
    public static JScrollPane wrapTableScrollPane(JTable table) {
        JScrollPane sp = new JScrollPane(table,
                ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        sp.getViewport().setBackground(BG_CARD);
        sp.setBackground(BG_CARD);
        sp.setBorder(new RoundedBorder(BORDER_COLOR, 1f, 14, new Insets(2, 2, 2, 2)));
        fitColumnsToContent(table);
        optimizeScrollPane(sp, true);
        return sp;
    }

    /**
     * Disables Swing's default wheel-to-horizontal fallback so vertical scrolling NEVER moves tables sideways;
     * Shift+Wheel scrolls sideways, and vertical wheel scrolls vertically or bubbles to enclosing pageScrollPane.
     */
    public static JScrollPane optimizeScrollPane(JScrollPane sp, boolean bubbleToAncestor) {
        sp.getViewport().setScrollMode(JViewport.BLIT_SCROLL_MODE);
        sp.setWheelScrollingEnabled(false);
        sp.getVerticalScrollBar().setUnitIncrement(bubbleToAncestor ? 20 : 28);
        sp.getVerticalScrollBar().setBlockIncrement(140);
        sp.getHorizontalScrollBar().setUnitIncrement(24);
        sp.getHorizontalScrollBar().setBlockIncrement(140);
        if (!Boolean.TRUE.equals(sp.getClientProperty("wheelBubbleInstalled"))) {
            sp.putClientProperty("wheelBubbleInstalled", Boolean.TRUE);
            sp.addMouseWheelListener(e -> {
                double precise = e.getPreciseWheelRotation();
                int rot = e.getWheelRotation();
                if (rot == 0 && precise != 0.0) {
                    rot = precise > 0 ? 1 : -1;
                }
                if (rot == 0) return;
                double mag = precise != 0.0 ? precise : rot;
                if (e.isShiftDown()) {
                    JScrollBar hsb = sp.getHorizontalScrollBar();
                    if (hsb != null && hsb.isVisible()
                            && (hsb.getMaximum() - hsb.getVisibleAmount() > hsb.getMinimum())) {
                        int delta = (int) Math.round(mag * hsb.getUnitIncrement() * 2.0);
                        if (delta == 0) delta = rot * hsb.getUnitIncrement();
                        hsb.setValue(Math.max(hsb.getMinimum(),
                                Math.min(hsb.getMaximum() - hsb.getVisibleAmount(), hsb.getValue() + delta)));
                    }
                    e.consume();
                    return;
                }
                JScrollBar vsb = sp.getVerticalScrollBar();
                boolean canScrollV = vsb != null && vsb.isVisible()
                        && (vsb.getMaximum() - vsb.getVisibleAmount() > vsb.getMinimum());
                boolean canMoveInDir = canScrollV && ((rot < 0 && vsb.getValue() > vsb.getMinimum())
                        || (rot > 0 && vsb.getValue() + vsb.getVisibleAmount() < vsb.getMaximum()));
                if (canMoveInDir) {
                    int delta = (int) Math.round(mag * vsb.getUnitIncrement() * 2.0);
                    if (delta == 0) delta = rot * vsb.getUnitIncrement();
                    vsb.setValue(Math.max(vsb.getMinimum(),
                            Math.min(vsb.getMaximum() - vsb.getVisibleAmount(), vsb.getValue() + delta)));
                    e.consume();
                    return;
                }
                if (bubbleToAncestor) {
                    Container p = SwingUtilities.getAncestorOfClass(JScrollPane.class, sp.getParent());
                    if (p instanceof JScrollPane parentSp) {
                        parentSp.dispatchEvent(SwingUtilities.convertMouseEvent(sp, e, parentSp));
                    }
                }
                e.consume();
            });
        }
        return sp;
    }

    public static JScrollPane pageScrollPane(JComponent content) {
        JScrollPane sp = new JScrollPane(content);
        sp.setBorder(null);
        sp.setBackground(BG_CANVAS);
        sp.getViewport().setBackground(BG_CANVAS);
        sp.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        return optimizeScrollPane(sp, false);
    }

    public static Color rowBackground(JTable table, int row, boolean selected) {
        if (selected) return BG_ROW_SEL;
        Object hov = table.getClientProperty("hoveredRow");
        if (hov instanceof Integer hr && hr == row) {
            return BG_ROW_HOVER;
        }
        return row % 2 == 0 ? BG_CARD : BG_ROW_ALT;
    }

    /**
     * Crisp monospace/accent renderer for entity IDs (e.g. EQ-ELK-0001, SES-0005).
     */
    public static DefaultTableCellRenderer idCellRenderer() {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int r, int c) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, val, sel, foc, r, c);
                lbl.setBackground(rowBackground(t, r, sel));
                lbl.setForeground(sel ? Color.WHITE : LINK_BLUE);
                lbl.setFont(new Font(Font.MONOSPACED, Font.BOLD, 12));
                lbl.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                if (val != null) lbl.setToolTipText(val.toString());
                return lbl;
            }
        };
    }

    /**
     * Renders stock availability (e.g. "5 / 6" + mini progress bar + damaged hint) inside Inventory tables.
     */
    public static DefaultTableCellRenderer stockCellRenderer() {
        return new DefaultTableCellRenderer() {
            private int avail;
            private int total;
            private int damaged;
            private String fallback = "";
            private boolean selected;
            private Color rowBg = BG_CARD;

            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                this.selected = isSelected;
                this.rowBg = rowBackground(table, row, isSelected);
                this.avail = 0;
                this.total = 0;
                this.damaged = 0;
                this.fallback = "";
                if (value instanceof StockCell sc) {
                    this.avail = sc.available();
                    this.total = sc.total();
                    this.damaged = sc.damaged();
                    setToolTipText(avail + " available of " + total + " total"
                            + (damaged > 0 ? " (" + damaged + " damaged)" : ""));
                } else {
                    this.fallback = value == null ? "" : value.toString();
                    setToolTipText(fallback);
                }
                setOpaque(true);
                return this;
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                enableTextAA(g2);
                int w = getWidth();
                int h = getHeight();
                g2.setColor(rowBg);
                g2.fillRect(0, 0, w, h);

                int padX = 14;
                if (!fallback.isEmpty()) {
                    g2.setFont(FONT_BOLD);
                    g2.setColor(selected ? Color.WHITE : TEXT_MAIN);
                    FontMetrics fm = g2.getFontMetrics();
                    g2.drawString(fallback, padX, (h - fm.getHeight()) / 2 + fm.getAscent());
                    g2.dispose();
                    return;
                }

                double ratio = total > 0 ? Math.min(1.0, Math.max(0.0, (double) avail / total)) : 0.0;
                Color barColor = ratio >= 0.5 ? LIVE_TEAL : (ratio > 0 ? WARNING : DANGER);

                g2.setFont(FONT_BOLD);
                FontMetrics fm = g2.getFontMetrics();
                String qtyTxt = avail + " / " + total;
                g2.setColor(selected ? Color.WHITE : (avail > 0 ? TEXT_MAIN : PILL_RED_FG));
                int topY = (h - 26) / 2;
                g2.drawString(qtyTxt, padX, topY + fm.getAscent());

                if (damaged > 0) {
                    g2.setFont(FONT_SMALL);
                    g2.setColor(selected ? PILL_AMBER_FG : DANGER);
                    String dmgStr = damaged + " dmg";
                    int dw = g2.getFontMetrics().stringWidth(dmgStr);
                    g2.drawString(dmgStr, Math.max(padX + fm.stringWidth(qtyTxt) + 6, w - padX - dw), topY + fm.getAscent());
                }

                int barY = topY + fm.getHeight() + 4;
                int barW = Math.max(36, w - padX * 2);
                g2.setColor(BG_INPUT);
                g2.fill(new RoundRectangle2D.Double(padX, barY, barW, 5, 4, 4));
                if (ratio > 0) {
                    int fillW = Math.max(6, (int) Math.round(barW * ratio));
                    g2.setColor(barColor);
                    g2.fill(new RoundRectangle2D.Double(padX, barY, fillW, 5, 4, 4));
                }
                g2.dispose();
            }
        };
    }

    public record StockCell(int available, int total, int damaged) {
        @Override
        public String toString() {
            return available + " / " + total + (damaged > 0 ? " (" + damaged + " dmg)" : "");
        }
    }

    /**
     * Value object for 2-line primary/secondary table cells (e.g., Component Name + Category/Manufacturer/Specs).
     */
    public record TwoLineCell(String primary, String secondary) {
        @Override
        public String toString() {
            return primary + (secondary != null && !secondary.isBlank() ? " — " + secondary : "");
        }
    }

    /**
     * Renders a TwoLineCell with a bold primary title and muted secondary metadata line.
     */
    public static DefaultTableCellRenderer twoLineCellRenderer() {
        return new DefaultTableCellRenderer() {
            private String primary = "";
            private String secondary = "";
            private boolean selected;
            private Color rowBg = BG_CARD;

            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                if (value instanceof TwoLineCell cell) {
                    this.primary = cell.primary() != null ? cell.primary() : "";
                    this.secondary = cell.secondary() != null ? cell.secondary() : "";
                } else {
                    this.primary = value == null ? "" : value.toString();
                    this.secondary = "";
                }
                this.selected = isSelected;
                this.rowBg = rowBackground(table, row, isSelected);
                setToolTipText(secondary.isBlank() ? primary : primary + "  •  " + secondary);
                setOpaque(true);
                return this;
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                enableTextAA(g2);
                int w = getWidth();
                int h = getHeight();
                g2.setColor(rowBg);
                g2.fillRect(0, 0, w, h);

                int padX = 14;
                int maxW = Math.max(40, w - padX * 2);

                g2.setFont(FONT_BOLD);
                FontMetrics fm1 = g2.getFontMetrics();
                String line1 = ellipsize(primary, fm1, maxW);

                if (secondary.isBlank()) {
                    g2.setColor(selected ? Color.WHITE : TEXT_MAIN);
                    int y = (h - fm1.getHeight()) / 2 + fm1.getAscent();
                    g2.drawString(line1, padX, y);
                } else {
                    g2.setFont(FONT_SMALL);
                    FontMetrics fm2 = g2.getFontMetrics();
                    String line2 = ellipsize(secondary, fm2, maxW);

                    int totalH = fm1.getHeight() + 3 + fm2.getHeight();
                    int topY = (h - totalH) / 2;

                    g2.setFont(FONT_BOLD);
                    g2.setColor(selected ? Color.WHITE : TEXT_MAIN);
                    g2.drawString(line1, padX, topY + fm1.getAscent());

                    g2.setFont(FONT_SMALL);
                    g2.setColor(selected ? TEXT_SECONDARY : TEXT_MUTED);
                    g2.drawString(line2, padX, topY + fm1.getHeight() + 3 + fm2.getAscent());
                }
                g2.dispose();
            }

            private static String ellipsize(String text, FontMetrics fm, int maxW) {
                if (fm.stringWidth(text) <= maxW) return text;
                String s = text;
                while (s.length() > 3 && fm.stringWidth(s + "..") > maxW) {
                    s = s.substring(0, s.length() - 1);
                }
                return s + "..";
            }
        };
    }

    /**
     * Paints a crisp rounded status pill inside a dark table cell without overflowing or tinting the entire cell square.
     */
    public static DefaultTableCellRenderer statusCellRenderer() {
        return new DefaultTableCellRenderer() {
            private Color pillBg;
            private Color pillFg;
            private String pillText = "";
            private Color rowBg = BG_CARD;

            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                this.pillText = value == null ? "" : value.toString();
                this.pillBg = pillBgForStatus(pillText);
                this.pillFg = pillFgForStatus(pillText);
                this.rowBg = rowBackground(table, row, isSelected);
                setToolTipText(pillText);
                setOpaque(true);
                setBackground(this.rowBg);
                return this;
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                enableTextAA(g2);
                int w = getWidth();
                int h = getHeight();
                g2.setColor(rowBg);
                g2.fillRect(0, 0, w, h);

                g2.setFont(FONT_SMALL_BOLD);
                FontMetrics fm = g2.getFontMetrics();
                String text = pillText;
                int maxTextW = Math.max(24, w - 30);
                if (fm.stringWidth(text) > maxTextW) {
                    while (text.length() > 4 && fm.stringWidth(text + "..") > maxTextW) {
                        text = text.substring(0, text.length() - 1);
                    }
                    text = text + "..";
                }
                int pillW = Math.min(w - 14, fm.stringWidth(text) + 18);
                int pillH = 24;
                int px = 12;
                int py = (h - pillH) / 2;

                g2.setColor(pillBg);
                g2.fill(new RoundRectangle2D.Double(px, py, pillW, pillH, 12, 12));

                g2.setColor(pillFg);
                int textY = py + ((pillH - fm.getHeight()) / 2) + fm.getAscent();
                g2.drawString(text, px + 9, textY);
                g2.dispose();
            }
        };
    }

    /**
     * Sets explicit preferred and minimum column widths so table columns never crush down to 2-3 letters.
     */
    public static void configureColumnWidths(JTable table, int... widths) {
        table.putClientProperty("baseColumnWidths", widths);
        for (int i = 0; i < widths.length && i < table.getColumnModel().getColumnCount(); i++) {
            TableColumn col = table.getColumnModel().getColumn(i);
            col.setPreferredWidth(widths[i]);
            col.setMinWidth(Math.min(widths[i], 60));
        }
        fitColumnsToContent(table);
    }

    /**
     * Expands each column width to fit header text plus full cell names/specs so sideways scrolling reveals everything cleanly.
     */
    public static void fitColumnsToContent(JTable table) {
        int colCount = Math.min(table.getColumnModel().getColumnCount(), table.getModel().getColumnCount());
        if (colCount == 0) return;

        int[] baseWidths = table.getClientProperty("baseColumnWidths") instanceof int[] bw ? bw : null;
        FontMetrics headerFm = table.getFontMetrics(FONT_SMALL_BOLD);
        FontMetrics bodyFm = table.getFontMetrics(FONT_BODY);
        FontMetrics boldFm = table.getFontMetrics(FONT_BOLD);
        FontMetrics smallFm = table.getFontMetrics(FONT_SMALL);
        FontMetrics monoFm = table.getFontMetrics(new Font(Font.MONOSPACED, Font.BOLD, 12));
        boolean changed = false;

        for (int c = 0; c < colCount; c++) {
            TableColumn col = table.getColumnModel().getColumn(c);
            int base = (baseWidths != null && c < baseWidths.length) ? baseWidths[c] : 90;
            String hdr = col.getHeaderValue() != null ? col.getHeaderValue().toString().toUpperCase() : "";
            int targetW = Math.max(base, headerFm.stringWidth(hdr) + 38);

            int rowCount = table.getRowCount();
            for (int r = 0; r < rowCount; r++) {
                Object val = table.getValueAt(r, c);
                if (val == null) continue;
                int cellW;
                if (val instanceof TwoLineCell cell) {
                    int pW = boldFm.stringWidth(cell.primary() != null ? cell.primary() : "");
                    int sW = smallFm.stringWidth(cell.secondary() != null ? cell.secondary() : "");
                    cellW = Math.max(pW, sW) + 42;
                } else if (val instanceof StockCell) {
                    cellW = Math.max(124, bodyFm.stringWidth(val.toString()) + 40);
                } else {
                    String s = val.toString();
                    cellW = Math.max(bodyFm.stringWidth(s), monoFm.stringWidth(s)) + 42;
                }
                targetW = Math.max(targetW, cellW);
            }
            targetW = Math.min(targetW, 820);
            int minW = Math.min(targetW, 60);
            if (col.getPreferredWidth() != targetW || col.getMinWidth() != minW) {
                col.setPreferredWidth(targetW);
                col.setMinWidth(minW);
                changed = true;
            }
        }
        if (changed && table.getParent() != null) {
            table.revalidate();
        }
    }

    public static void lockColumnMinWidth(JTable table, int colIdx, int minWidth) {
        if (colIdx >= 0 && colIdx < table.getColumnModel().getColumnCount()) {
            table.getColumnModel().getColumn(colIdx).setMinWidth(minWidth);
        }
    }

    public static String initialsOf(String fullName) {
        if (fullName == null || fullName.isBlank()) return "U";
        String[] parts = fullName.replaceAll("^(Dr\\.|Prof\\.|Mr\\.|Ms\\.|Mrs\\.)\\s*", "").trim().split("\\s+");
        if (parts.length == 1) return parts[0].substring(0, 1).toUpperCase();
        return (parts[0].substring(0, 1) + parts[parts.length - 1].substring(0, 1)).toUpperCase();
    }

    public static void showError(Component parent, Throwable ex) {
        String msg = ex != null && ex.getMessage() != null && !ex.getMessage().isBlank()
                ? ex.getMessage()
                : "An unexpected error occurred.";
        showStyledPopup(parent, "Action Needed", msg, false);
    }

    public static void showError(Component parent, String msg) {
        showStyledPopup(parent, "Notice", msg, false);
    }

    public static void showInfo(Component parent, String msg) {
        showStyledPopup(parent, "Done", msg, true);
    }

    private static void showStyledPopup(Component parent, String title, String message, boolean success) {
        if (GraphicsEnvironment.isHeadless()) {
            System.out.println("[" + title + "] " + message);
            return;
        }
        Window owner = parent instanceof Window w ? w : (parent != null ? SwingUtilities.getWindowAncestor(parent) : null);
        JDialog dialog = new JDialog(owner, title, Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setUndecorated(true);
        dialog.setBackground(new Color(0, 0, 0, 0));

        RoundedPanel card = new RoundedPanel(18, BG_CARD, success ? LIVE_TEAL_DARK : DANGER_DARK);
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(BorderFactory.createEmptyBorder(18, 22, 16, 22));

        JPanel head = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        head.setOpaque(false);
        JLabel badge = statusPill(success ? "SUCCESS" : "NOTICE",
                success ? PILL_TEAL_BG : PILL_RED_BG,
                success ? PILL_TEAL_FG : PILL_RED_FG);
        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(FONT_TITLE);
        titleLbl.setForeground(TEXT_MAIN);
        head.add(badge);
        head.add(titleLbl);
        card.add(head, BorderLayout.NORTH);

        JTextArea msgArea = new JTextArea(message == null ? "" : message);
        msgArea.setEditable(false);
        msgArea.setFocusable(false);
        msgArea.setOpaque(false);
        msgArea.setLineWrap(true);
        msgArea.setWrapStyleWord(true);
        msgArea.setFont(FONT_BODY);
        msgArea.setForeground(TEXT_SECONDARY);
        msgArea.setSize(new Dimension(360, Short.MAX_VALUE));
        int prefH = Math.max(44, Math.min(220, msgArea.getPreferredSize().height + 8));
        msgArea.setPreferredSize(new Dimension(360, prefH));
        card.add(msgArea, BorderLayout.CENTER);

        JPanel foot = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        foot.setOpaque(false);
        JButton okBtn = success ? successButton("OK") : primaryButton("OK");
        okBtn.addActionListener(e -> dialog.dispose());
        foot.add(okBtn);
        card.add(foot, BorderLayout.SOUTH);

        dialog.setContentPane(card);
        dialog.getRootPane().setDefaultButton(okBtn);
        dialog.getRootPane().registerKeyboardAction(e -> dialog.dispose(),
                KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        dialog.pack();
        dialog.setLocationRelativeTo(owner);
        dialog.setVisible(true);
    }
}
