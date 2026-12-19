package com.campuslab.ui;

import com.campuslab.model.Role;
import com.campuslab.model.User;
import com.campuslab.service.AppContext;

import javax.swing.*;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.awt.image.ConvolveOp;
import java.awt.image.Kernel;

/**
 * Atmospheric full-bleed Sign-In screen inspired by the Banking Analytics portal:
 * - Scenic mountain-lake dusk backdrop with soft directional overlay
 * - Top transparent brand bar and clean floating editorial headline on the left
 * - Translucent frosted-glass sign-in card on the right with top accent stripe,
 *   role selector, inline password visibility toggle, and compact demo quick-fill box
 */
public class LoginFrame extends JFrame {
    private final AppContext context;
    private Role selectedRole = Role.TEACHER;
    private String selectedDemoUsername = "rajeshwari";

    private final JButton teacherToggle = new JButton("Teacher");
    private final JButton facultyToggle = new JButton("Lab Faculty");
    private final JTextField usernameField = placeholderTextField("Enter your username");
    private final JPasswordField passwordField = placeholderPasswordField("Enter your password");
    private final JButton showPwdBtn = new JButton();

    private final JLabel idLabel = new JLabel("Teacher Username");
    private final JLabel demoTitleLabel = new JLabel("Demo Teacher Account");
    private final JLabel demoCredsLabel = new JLabel("rajeshwari / pass123  (Dr. Rajeshwari Nair)");

    private BufferedImage cachedScene;
    private BufferedImage cachedBlurred;
    private int cachedW = -1;
    private int cachedH = -1;

    public LoginFrame(AppContext context) {
        super("CampusLab — Sign In");
        this.context = context;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1040, 660);
        setMinimumSize(new Dimension(880, 580));
        setLocationRelativeTo(null);
        buildUi();
    }

    private void buildUi() {
        JPanel root = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                ensureBackdrop(getWidth(), getHeight());
                if (cachedScene != null) {
                    g.drawImage(cachedScene, 0, 0, null);
                }
            }
        };
        root.setBackground(new Color(12, 23, 42));

        // 1. Transparent Top Brand Header
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        topBar.setOpaque(false);
        topBar.setBorder(BorderFactory.createEmptyBorder(22, 34, 8, 34));

        JLabel logoBadge = new JLabel(IconFactory.brandLogoIcon(40));
        logoBadge.setPreferredSize(new Dimension(40, 40));
        topBar.add(logoBadge);

        JPanel brandText = new JPanel(new GridLayout(2, 1, 0, 1));
        brandText.setOpaque(false);
        brandText.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 14));
        JLabel brandTitle = new JLabel("CampusLab");
        brandTitle.setFont(new Font(Theme.UI_FONT_FAMILY, Font.BOLD, 18));
        brandTitle.setForeground(Color.WHITE);
        JLabel brandSub = new JLabel("Physics & Chemistry Lab Operations & Equipment Lending");
        brandSub.setFont(Theme.FONT_SMALL);
        brandSub.setForeground(new Color(226, 232, 240, 225));
        brandSub.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));
        brandText.add(brandTitle);
        brandText.add(brandSub);
        topBar.add(brandText);

        root.add(topBar, BorderLayout.NORTH);

        // 2. Centered 2-Column Main Stage (Floating Hero Text + Frosted Glass Card)
        JPanel mainStage = new JPanel(new GridBagLayout());
        mainStage.setOpaque(false);
        mainStage.setBorder(BorderFactory.createEmptyBorder(10, 44, 34, 44));

        GridBagConstraints mg = new GridBagConstraints();
        mg.gridy = 0;

        // Left: Uncluttered Editorial Headline
        JPanel heroIntro = new JPanel();
        heroIntro.setLayout(new BoxLayout(heroIntro, BoxLayout.Y_AXIS));
        heroIntro.setOpaque(false);

        JLabel headline = new JLabel("<html><body style='width:340px;'>Physics &amp; Chemistry.<br>Built for Precision &amp; Discovery.</body></html>");
        headline.setFont(new Font(Theme.UI_FONT_FAMILY, Font.BOLD, 31));
        headline.setForeground(Color.WHITE);
        headline.setAlignmentX(Component.LEFT_ALIGNMENT);
        heroIntro.add(headline);
        heroIntro.add(Box.createVerticalStrut(14));

        JLabel introDesc = new JLabel(
                "<html><body style='width:350px; line-height:1.45;'>"
                        + "Sign in to manage Physics &amp; Chemistry laboratories—whether running practical experiments, "
                        + "hosting live colloquium presentations, lending instruments, or locking reports."
                        + "</body></html>");
        introDesc.setFont(new Font(Theme.UI_FONT_FAMILY, Font.PLAIN, 14));
        introDesc.setForeground(new Color(241, 245, 249, 230));
        introDesc.setAlignmentX(Component.LEFT_ALIGNMENT);
        heroIntro.add(introDesc);

        mg.gridx = 0;
        mg.weightx = 1.0;
        mg.weighty = 1.0;
        mg.fill = GridBagConstraints.HORIZONTAL;
        mg.anchor = GridBagConstraints.CENTER;
        mg.insets = new Insets(0, 0, 0, 36);
        mainStage.add(heroIntro, mg);

        // Right: Translucent Frosted Glass Auth Card
        JPanel glassCard = buildGlassAuthCard(root);
        mg.gridx = 1;
        mg.weightx = 0;
        mg.weighty = 0;
        mg.fill = GridBagConstraints.NONE;
        mg.anchor = GridBagConstraints.CENTER;
        mg.insets = new Insets(0, 0, 0, 0);
        mainStage.add(glassCard, mg);

        root.add(mainStage, BorderLayout.CENTER);
        setContentPane(root);
    }

    private JPanel buildGlassAuthCard(JPanel backdropOwner) {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                Theme.enableTextAA(g2);
                int w = getWidth();
                int h = getHeight();
                Shape cardShape = new RoundRectangle2D.Double(0, 0, w, h, 14, 14);
                g2.setClip(cardShape);

                // Sample and draw blurred backdrop behind card bounds for frosted glass realism
                Point p = SwingUtilities.convertPoint(this, 0, 0, backdropOwner);
                ensureBackdrop(backdropOwner.getWidth(), backdropOwner.getHeight());
                if (cachedBlurred != null && backdropOwner.getWidth() > 0 && backdropOwner.getHeight() > 0) {
                    g2.drawImage(cachedBlurred, -p.x, -p.y, null);
                }

                // Translucent Carbon frosted glass tint
                g2.setPaint(new GradientPaint(0, 0, new Color(22, 26, 34, 206),
                        w, h, new Color(13, 16, 21, 224)));
                g2.fillRect(0, 0, w, h);

                // Top 4px Crimson accent bar (matches Meridian Banking Analytics)
                g2.setPaint(new GradientPaint(0, 0, Theme.PRIMARY, w, 0, Theme.PRIMARY_DARK));
                g2.fillRect(0, 0, w, 4);

                // Subtle glass edge highlight
                g2.setClip(null);
                g2.setColor(new Color(148, 163, 184, 95));
                g2.setStroke(new BasicStroke(1f));
                g2.draw(new RoundRectangle2D.Double(0.5, 0.5, w - 1, h - 1, 14, 14));
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(26, 28, 24, 28));
        card.setPreferredSize(new Dimension(420, 445));
        card.setMinimumSize(new Dimension(380, 420));

        JLabel title = new JLabel("Sign In to CampusLab");
        title.setFont(new Font(Theme.UI_FONT_FAMILY, Font.BOLD, 21));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(title);
        card.add(Box.createVerticalStrut(4));

        JLabel sub = new JLabel("Select your portal role and enter your credentials.");
        sub.setFont(Theme.FONT_BODY);
        sub.setForeground(Theme.TEXT_SECONDARY);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(sub);
        card.add(Box.createVerticalStrut(18));

        // 2-Button Role Selector Grid (matches banking-analytics role-selector-grid)
        JPanel roleGrid = new JPanel(new GridLayout(1, 2, 10, 0));
        roleGrid.setOpaque(false);
        roleGrid.setAlignmentX(Component.LEFT_ALIGNMENT);
        roleGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        roleGrid.setPreferredSize(new Dimension(364, 40));
        setupRoleToggle(teacherToggle, Role.TEACHER);
        setupRoleToggle(facultyToggle, Role.LAB_FACULTY);
        roleGrid.add(teacherToggle);
        roleGrid.add(facultyToggle);
        card.add(roleGrid);
        card.add(Box.createVerticalStrut(18));

        idLabel.setFont(Theme.FONT_SMALL_BOLD);
        idLabel.setForeground(Theme.TEXT_SECONDARY);
        idLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 12));
        idLabel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
        idLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(idLabel);
        card.add(Box.createVerticalStrut(6));

        styleGlassInput(usernameField);
        usernameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        usernameField.setPreferredSize(new Dimension(364, 38));
        usernameField.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(usernameField);
        card.add(Box.createVerticalStrut(14));

        JLabel pwdLabel = new JLabel("Password");
        pwdLabel.setFont(Theme.FONT_SMALL_BOLD);
        pwdLabel.setForeground(Theme.TEXT_SECONDARY);
        pwdLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(pwdLabel);
        card.add(Box.createVerticalStrut(6));

        // Password container with inline eye toggle inside right edge
        JPanel pwdBox = new JPanel(new BorderLayout(4, 0));
        pwdBox.setBackground(new Color(9, 15, 28, 210));
        pwdBox.setBorder(BorderFactory.createLineBorder(new Color(71, 95, 138), 1));
        pwdBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        pwdBox.setPreferredSize(new Dimension(364, 38));
        pwdBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        passwordField.setOpaque(false);
        passwordField.setForeground(Color.WHITE);
        passwordField.setCaretColor(Color.WHITE);
        passwordField.setFont(Theme.FONT_BODY);
        passwordField.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 4));
        passwordField.addActionListener(e -> attemptLogin());
        passwordField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                pwdBox.setBorder(BorderFactory.createLineBorder(Theme.PRIMARY, 2));
            }

            @Override
            public void focusLost(FocusEvent e) {
                pwdBox.setBorder(BorderFactory.createLineBorder(new Color(71, 95, 138), 1));
            }
        });

        char defaultEcho = passwordField.getEchoChar();
        showPwdBtn.setIcon(eyeIcon(false, Theme.TEXT_MUTED));
        showPwdBtn.setOpaque(false);
        showPwdBtn.setContentAreaFilled(false);
        showPwdBtn.setBorderPainted(false);
        showPwdBtn.setFocusPainted(false);
        showPwdBtn.setPreferredSize(new Dimension(36, 36));
        showPwdBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        showPwdBtn.setToolTipText("Show / Hide Password");
        showPwdBtn.addActionListener(e -> {
            boolean showing = passwordField.getEchoChar() == 0;
            passwordField.setEchoChar(showing ? defaultEcho : (char) 0);
            showPwdBtn.setIcon(eyeIcon(!showing, !showing ? Theme.LINK_BLUE : Theme.TEXT_MUTED));
        });
        pwdBox.add(passwordField, BorderLayout.CENTER);
        pwdBox.add(showPwdBtn, BorderLayout.EAST);
        card.add(pwdBox);
        card.add(Box.createVerticalStrut(18));

        JButton loginBtn = Theme.primaryButton("Sign In to Workspace");
        loginBtn.setFont(new Font(Theme.UI_FONT_FAMILY, Font.BOLD, 14));
        loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        loginBtn.setPreferredSize(new Dimension(364, 42));
        loginBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginBtn.addActionListener(e -> attemptLogin());
        card.add(loginBtn);
        card.add(Box.createVerticalStrut(16));

        // Compact Demo Helper Box (mirrors banking-analytics .demo-helper-box)
        Theme.RoundedPanel demoBox = new Theme.RoundedPanel(8, new Color(15, 25, 44, 190), new Color(64, 86, 124));
        demoBox.setLayout(new BorderLayout(8, 0));
        demoBox.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 10));
        demoBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        demoBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));

        JPanel demoText = new JPanel(new GridLayout(2, 1, 0, 2));
        demoText.setOpaque(false);
        demoTitleLabel.setFont(Theme.FONT_SMALL_BOLD);
        demoTitleLabel.setForeground(Color.WHITE);
        demoCredsLabel.setFont(Theme.FONT_SMALL);
        demoCredsLabel.setForeground(Theme.TEXT_MUTED);
        demoText.add(demoTitleLabel);
        demoText.add(demoCredsLabel);
        demoBox.add(demoText, BorderLayout.CENTER);

        JPanel demoBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        demoBtns.setOpaque(false);
        JButton fillDemoBtn = Theme.secondaryButton("Fill Demo");
        fillDemoBtn.setFont(Theme.FONT_SMALL_BOLD);
        fillDemoBtn.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        fillDemoBtn.addActionListener(e -> fillCurrentDemo());

        JButton switchDemoBtn = Theme.secondaryButton("Accounts");
        switchDemoBtn.setFont(Theme.FONT_SMALL_BOLD);
        switchDemoBtn.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        switchDemoBtn.setToolTipText("Choose any demo account");
        switchDemoBtn.addActionListener(e -> showDemoAccountMenu(switchDemoBtn));

        demoBtns.add(fillDemoBtn);
        demoBtns.add(switchDemoBtn);
        demoBox.add(demoBtns, BorderLayout.EAST);
        card.add(demoBox);

        updateRoleUI();
        return card;
    }

    private void showDemoAccountMenu(Component anchor) {
        JPopupMenu menu = new JPopupMenu();
        menu.setBackground(Theme.BG_CARD);
        menu.setBorder(BorderFactory.createLineBorder(Theme.INPUT_BORDER));
        addDemoMenuItem(menu, "Dr. Rajeshwari Nair (Teacher • Physics)", Role.TEACHER, "rajeshwari");
        addDemoMenuItem(menu, "Prof. Karthik Subramanian (Teacher • Chemistry)", Role.TEACHER, "karthik");
        addDemoMenuItem(menu, "Dr. Ananya Deshmukh (Teacher • Chemistry)", Role.TEACHER, "ananya");
        addDemoMenuItem(menu, "Dr. Rohan Kulkarni (Teacher • Physics)", Role.TEACHER, "rohan");
        menu.addSeparator();
        addDemoMenuItem(menu, "Mr. Vikram Kulkarni (Lab Faculty • PHY-1 to PHY-5)", Role.LAB_FACULTY, "vikram");
        addDemoMenuItem(menu, "Ms. Deepika Menon (Lab Faculty • CHM-1 to CHM-5)", Role.LAB_FACULTY, "deepika");
        addDemoMenuItem(menu, "Mr. Siddharth Rao (Lab Asst • PHY-1 to PHY-3)", Role.LAB_FACULTY, "siddharth");
        menu.show(anchor, 0, anchor.getHeight() + 4);
    }

    private void addDemoMenuItem(JPopupMenu menu, String label, Role role, String username) {
        JMenuItem item = new JMenuItem(label);
        item.setBackground(Theme.BG_CARD);
        item.setForeground(Theme.TEXT_MAIN);
        item.setFont(Theme.FONT_SMALL);
        item.addActionListener(e -> {
            selectedRole = role;
            selectedDemoUsername = username;
            updateRoleUI();
            fillCurrentDemo();
        });
        menu.add(item);
    }

    private void fillCurrentDemo() {
        usernameField.setText(selectedDemoUsername);
        passwordField.setText("pass123");
    }

    private void styleGlassInput(JTextField field) {
        field.setBackground(new Color(9, 15, 28, 220));
        field.setForeground(Color.WHITE);
        field.setCaretColor(Color.WHITE);
        field.setFont(Theme.FONT_BODY);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(71, 95, 138), 1),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)));
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(Theme.PRIMARY, 2),
                        BorderFactory.createEmptyBorder(5, 11, 5, 11)));
            }

            @Override
            public void focusLost(FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(71, 95, 138), 1),
                        BorderFactory.createEmptyBorder(6, 12, 6, 12)));
            }
        });
    }

    private void setupRoleToggle(JButton btn, Role role) {
        btn.setFont(Theme.FONT_BOLD);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> {
            selectedRole = role;
            selectedDemoUsername = (role == Role.TEACHER) ? "rajeshwari" : "vikram";
            updateRoleUI();
        });
    }

    private void updateRoleUI() {
        applyRoleButtonStyle(teacherToggle, selectedRole == Role.TEACHER);
        applyRoleButtonStyle(facultyToggle, selectedRole == Role.LAB_FACULTY);
        if (selectedRole == Role.TEACHER) {
            idLabel.setText("Teacher Username");
            demoTitleLabel.setText("Demo Teacher Account");
            if (!"rajeshwari".equals(selectedDemoUsername)
                    && !"karthik".equals(selectedDemoUsername)
                    && !"ananya".equals(selectedDemoUsername)
                    && !"rohan".equals(selectedDemoUsername)) {
                selectedDemoUsername = "rajeshwari";
            }
            demoCredsLabel.setText(selectedDemoUsername + " / pass123");
        } else {
            idLabel.setText("Lab Faculty / Assistant Username");
            demoTitleLabel.setText("Demo Lab Faculty Account");
            if (!"vikram".equals(selectedDemoUsername) && !"deepika".equals(selectedDemoUsername) && !"siddharth".equals(selectedDemoUsername)) {
                selectedDemoUsername = "vikram";
            }
            demoCredsLabel.setText(selectedDemoUsername + " / pass123");
        }
    }

    private void applyRoleButtonStyle(JButton btn, boolean active) {
        btn.setBackground(active ? Theme.PRIMARY_DARK : new Color(30, 35, 46, 200));
        btn.setForeground(active ? Color.WHITE : Theme.TEXT_SECONDARY);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(active ? Theme.PRIMARY : Theme.INPUT_BORDER, 1),
                BorderFactory.createEmptyBorder(7, 12, 7, 12)));
    }

    private void ensureBackdrop(int w, int h) {
        if (w <= 0 || h <= 0) return;
        if (cachedScene != null && cachedW == w && cachedH == h) return;
        cachedW = w;
        cachedH = h;

        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        Theme.enableTextAA(g2);

        // Sky dusk gradient (alpine twilight indigo -> misty slate blue)
        g2.setPaint(new GradientPaint(0, 0, new Color(18, 34, 62), 0, h * 0.56f, new Color(64, 96, 134)));
        g2.fillRect(0, 0, w, (int) (h * 0.58));

        // Soft horizon glow
        g2.setPaint(new RadialGradientPaint(w * 0.62f, h * 0.44f, w * 0.55f,
                new float[]{0f, 1f}, new Color[]{new Color(115, 165, 214, 95), new Color(18, 34, 62, 0)}));
        g2.fillRect(0, 0, w, h);

        int horizon = (int) (h * 0.56);

        // Distant mountain range
        Path2D farMtn = new Path2D.Double();
        farMtn.moveTo(0, horizon);
        farMtn.lineTo(w * 0.08, horizon - h * 0.14);
        farMtn.lineTo(w * 0.18, horizon - h * 0.08);
        farMtn.lineTo(w * 0.30, horizon - h * 0.22);
        farMtn.lineTo(w * 0.43, horizon - h * 0.11);
        farMtn.lineTo(w * 0.56, horizon - h * 0.25);
        farMtn.lineTo(w * 0.70, horizon - h * 0.13);
        farMtn.lineTo(w * 0.84, horizon - h * 0.21);
        farMtn.lineTo(w * 0.94, horizon - h * 0.12);
        farMtn.lineTo(w, horizon - h * 0.16);
        farMtn.lineTo(w, horizon);
        farMtn.closePath();
        g2.setPaint(new GradientPaint(0, horizon - h * 0.26f, new Color(46, 68, 102), 0, horizon, new Color(28, 46, 74)));
        g2.fill(farMtn);

        // Foreground darker ridge
        Path2D nearMtn = new Path2D.Double();
        nearMtn.moveTo(0, horizon);
        nearMtn.lineTo(w * 0.14, horizon - h * 0.10);
        nearMtn.lineTo(w * 0.27, horizon - h * 0.04);
        nearMtn.lineTo(w * 0.45, horizon - h * 0.13);
        nearMtn.lineTo(w * 0.62, horizon - h * 0.05);
        nearMtn.lineTo(w * 0.78, horizon - h * 0.11);
        nearMtn.lineTo(w, horizon - h * 0.04);
        nearMtn.lineTo(w, horizon);
        nearMtn.closePath();
        g2.setColor(new Color(20, 34, 58));
        g2.fill(nearMtn);

        // Calm lake water surface
        g2.setPaint(new GradientPaint(0, horizon, new Color(24, 44, 74), 0, h, new Color(9, 17, 32)));
        g2.fillRect(0, horizon, w, h - horizon);

        // Mirrored faint mountain reflection on the water
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.26f));
        g2.translate(0, horizon * 2);
        g2.scale(1.0, -0.68);
        g2.setColor(new Color(14, 24, 44));
        g2.fill(farMtn);
        g2.setTransform(new java.awt.geom.AffineTransform());
        g2.setComposite(AlphaComposite.SrcOver);

        // Subtle mist & water shimmer streaks
        g2.setPaint(new GradientPaint(0, horizon - 26, new Color(160, 195, 232, 0),
                0, horizon + 6, new Color(160, 195, 232, 42)));
        g2.fillRect(0, horizon - 26, w, 34);

        g2.setColor(new Color(180, 210, 245, 22));
        for (int i = 0; i < 16; i++) {
            int ry = horizon + 14 + i * ((h - horizon) / 17);
            int rw = 120 + (i * 37) % 240;
            int rx = (i * 173) % Math.max(1, w - rw);
            g2.fillRoundRect(rx, ry, rw, 2, 2, 2);
        }

        // Directional dark gradient overlay (matches .auth-screen::before for left-side text contrast)
        g2.setPaint(new GradientPaint(0, 0, new Color(8, 16, 30, 155), w * 0.78f, h, new Color(12, 24, 46, 45)));
        g2.fillRect(0, 0, w, h);
        g2.dispose();

        cachedScene = img;
        cachedBlurred = blurImage(img);
    }

    private static BufferedImage blurImage(BufferedImage src) {
        int scale = 4;
        int sw = Math.max(1, src.getWidth() / scale);
        int sh = Math.max(1, src.getHeight() / scale);
        BufferedImage small = new BufferedImage(sw, sh, BufferedImage.TYPE_INT_ARGB);
        Graphics2D gs = small.createGraphics();
        gs.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        gs.drawImage(src, 0, 0, sw, sh, null);
        gs.dispose();

        float v = 1f / 9f;
        Kernel k = new Kernel(3, 3, new float[]{v, v, v, v, v, v, v, v, v});
        ConvolveOp op = new ConvolveOp(k, ConvolveOp.EDGE_NO_OP, null);
        BufferedImage blurredSmall = op.filter(small, null);

        BufferedImage out = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D go = out.createGraphics();
        go.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        go.drawImage(blurredSmall, 0, 0, src.getWidth(), src.getHeight(), null);
        go.dispose();
        return out;
    }

    private static Icon eyeIcon(boolean open, Color color) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.translate(x, y);
                g2.setColor(color);
                g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                Path2D eye = new Path2D.Double();
                eye.moveTo(2, 8);
                eye.quadTo(9, 2, 16, 8);
                eye.quadTo(9, 14, 2, 8);
                g2.draw(eye);
                g2.fill(new Ellipse2D.Double(7, 6, 4, 4));
                if (open) {
                    g2.drawLine(3, 13, 15, 3);
                }
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return 18;
            }

            @Override
            public int getIconHeight() {
                return 16;
            }
        };
    }

    private static JTextField placeholderTextField(String placeholder) {
        return new JTextField(20) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty() && !isFocusOwner() && placeholder != null) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    Theme.enableTextAA(g2);
                    g2.setColor(Theme.TEXT_DIM);
                    g2.setFont(getFont());
                    Insets ins = getInsets();
                    FontMetrics fm = g2.getFontMetrics();
                    g2.drawString(placeholder, ins.left, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
                    g2.dispose();
                }
            }
        };
    }

    private static JPasswordField placeholderPasswordField(String placeholder) {
        return new JPasswordField(20) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getPassword().length == 0 && !isFocusOwner() && placeholder != null) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    Theme.enableTextAA(g2);
                    g2.setColor(Theme.TEXT_DIM);
                    g2.setFont(getFont());
                    Insets ins = getInsets();
                    FontMetrics fm = g2.getFontMetrics();
                    g2.drawString(placeholder, ins.left, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
                    g2.dispose();
                }
            }
        };
    }

    private void attemptLogin() {
        try {
            String username = usernameField.getText();
            String password = new String(passwordField.getPassword());
            User user = context.authService().login(username, password, selectedRole);
            dispose();
            MainFrame mainFrame = new MainFrame(context, user);
            mainFrame.setVisible(true);
        } catch (Exception ex) {
            Theme.showError(this, ex);
        }
    }
}
