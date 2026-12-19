package com.campuslab.ui;

import com.campuslab.model.*;
import com.campuslab.service.AppContext;

import javax.swing.*;
import java.awt.*;
import java.util.stream.Collectors;

/**
 * Dedicated Profile Page for the currently logged-in Teacher or Lab Faculty user.
 */
public class ProfilePanel extends JPanel {
    private final AppContext context;
    private final Runnable onLogout;

    private final JLabel avatarLabel = new JLabel("U", SwingConstants.CENTER) {
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            Theme.enableTextAA(g2);
            g2.setPaint(new GradientPaint(0, 0, Theme.LIVE_TEAL, getWidth(), getHeight(), Theme.PRIMARY));
            g2.fill(new java.awt.geom.RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 18, 18));
            g2.dispose();
            super.paintComponent(g);
        }
    };
    private final JLabel displayNameLabel = new JLabel();
    private final JLabel roleBadgeLabel = new JLabel();
    private final JLabel usernameLabel = new JLabel();
    private final JLabel scopeLabel = new JLabel();
    private final JTextArea personalSummaryArea = new JTextArea(6, 28);

    private final JTextField nameField = new JTextField(22);
    private final JTextField emailField = new JTextField(22);
    private final JTextField deptField = new JTextField(22);
    private final JTextField phoneField = new JTextField(22);
    private final JTextField extraField = new JTextField(22);
    private final JLabel extraLabel = new JLabel("Subjects / Designation:");
    private final JPasswordField newPasswordField = new JPasswordField(22);

    public ProfilePanel(AppContext context) {
        this(context, null);
    }

    public ProfilePanel(AppContext context, Runnable onLogout) {
        this.context = context;
        this.onLogout = onLogout;
        setLayout(new BorderLayout(0, 0));
        setBackground(Theme.BG_APP);
        buildUi();
        refreshData();
    }

    private void buildUi() {
        JPanel headerBar = new JPanel(new BorderLayout());
        headerBar.setBackground(Theme.BG_HEADER);
        headerBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER_COLOR),
                BorderFactory.createEmptyBorder(14, 22, 12, 22)));
        JLabel title = new JLabel("My Profile");
        title.setFont(Theme.FONT_HERO);
        title.setForeground(Theme.TEXT_MAIN);
        headerBar.add(title, BorderLayout.WEST);

        if (onLogout != null) {
            JButton signOutBtn = Theme.compactDangerButton("Sign Out");
            signOutBtn.addActionListener(e -> onLogout.run());
            headerBar.add(signOutBtn, BorderLayout.EAST);
        }
        add(headerBar, BorderLayout.NORTH);

        Theme.ScrollablePanel canvas = new Theme.ScrollablePanel();
        canvas.setLayout(new BorderLayout());
        canvas.setBackground(Theme.BG_CANVAS);
        canvas.setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));

        JPanel split = new JPanel(new GridLayout(1, 2, 18, 0));
        split.setOpaque(false);

        // Left: Identity & Role Summary Card
        Theme.RoundedPanel identityCard = new Theme.RoundedPanel(14, Theme.BG_CARD, Theme.BORDER_COLOR);
        identityCard.setLayout(new BorderLayout(14, 14));
        identityCard.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JPanel hero = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 8));
        hero.setOpaque(false);

        avatarLabel.setPreferredSize(new Dimension(64, 64));
        avatarLabel.setOpaque(false);
        avatarLabel.setForeground(Color.WHITE);
        avatarLabel.setFont(new Font(Theme.UI_FONT_FAMILY, Font.BOLD, 22));
        hero.add(avatarLabel);

        JPanel heroText = new JPanel(new GridLayout(3, 1, 2, 4));
        heroText.setOpaque(false);
        displayNameLabel.setFont(Theme.FONT_HERO);
        displayNameLabel.setForeground(Theme.TEXT_MAIN);
        roleBadgeLabel.setFont(Theme.FONT_BOLD);
        roleBadgeLabel.setForeground(Theme.LINK_BLUE);
        usernameLabel.setFont(Theme.FONT_SMALL);
        usernameLabel.setForeground(Theme.TEXT_MUTED);
        heroText.add(displayNameLabel);
        heroText.add(roleBadgeLabel);
        heroText.add(usernameLabel);
        hero.add(heroText);

        identityCard.add(hero, BorderLayout.NORTH);

        JPanel midInfo = new JPanel(new BorderLayout(8, 8));
        midInfo.setOpaque(false);
        scopeLabel.setFont(Theme.FONT_BOLD);
        scopeLabel.setForeground(Theme.TEXT_MAIN);
        midInfo.add(scopeLabel, BorderLayout.NORTH);

        Theme.styleTextArea(personalSummaryArea, false);
        JScrollPane sumScroll = Theme.optimizeScrollPane(new JScrollPane(personalSummaryArea), false);
        sumScroll.setBorder(new Theme.RoundedBorder(Theme.BORDER_COLOR, 1f, 12, new Insets(2, 2, 2, 2)));
        midInfo.add(sumScroll, BorderLayout.CENTER);
        identityCard.add(midInfo, BorderLayout.CENTER);

        split.add(identityCard);

        // Right: Edit Profile Form Card
        Theme.RoundedPanel editCard = new Theme.RoundedPanel(14, Theme.BG_CARD, Theme.BORDER_COLOR);
        editCard.setLayout(new BorderLayout(12, 12));
        editCard.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JLabel formTitle = new JLabel("Edit Profile & Password");
        formTitle.setFont(Theme.FONT_HEADING);
        formTitle.setForeground(Theme.TEXT_MAIN);
        editCard.add(formTitle, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 6, 7, 6);

        Theme.styleTextField(nameField);
        Theme.styleTextField(emailField);
        Theme.styleTextField(deptField);
        Theme.styleTextField(phoneField);
        Theme.styleTextField(extraField);
        Theme.styleTextField(newPasswordField, "Leave blank to keep current");

        addRow(form, gbc, 0, new JLabel("Full Name:"), nameField);
        addRow(form, gbc, 1, new JLabel("Email Address:"), emailField);
        addRow(form, gbc, 2, new JLabel("Department:"), deptField);
        addRow(form, gbc, 3, new JLabel("Phone Number:"), phoneField);
        addRow(form, gbc, 4, extraLabel, extraField);
        addRow(form, gbc, 5, new JLabel("New Password (optional):"), newPasswordField);

        JButton saveBtn = Theme.compactPrimaryButton("Save Profile Changes");
        saveBtn.addActionListener(e -> saveProfile());
        gbc.gridx = 1; gbc.gridy = 6;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(14, 6, 6, 6);
        form.add(saveBtn, gbc);

        gbc.gridx = 0; gbc.gridy = 7; gbc.weighty = 1.0;
        form.add(Box.createVerticalGlue(), gbc);

        editCard.add(form, BorderLayout.CENTER);
        split.add(editCard);

        canvas.add(split, BorderLayout.CENTER);
        JScrollPane scroll = Theme.optimizeScrollPane(new JScrollPane(canvas), false);
        scroll.setBorder(null);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        add(scroll, BorderLayout.CENTER);
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, JComponent label, JComponent field) {
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.WEST;
        label.setForeground(Theme.TEXT_MUTED);
        label.setFont(Theme.FONT_SMALL_BOLD);
        panel.add(label, gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        field.setPreferredSize(new Dimension(210, 34));
        field.setMinimumSize(new Dimension(160, 34));
        panel.add(field, gbc);
    }

    public void refreshData() {
        User current = context.authService().getCurrentUser();
        if (current == null) return;

        avatarLabel.setText(Theme.initialsOf(current.getFullName()));
        displayNameLabel.setText(current.getFullName());
        roleBadgeLabel.setText(current.getRole().getDisplayName() + "  •  " + current.getDepartment());
        usernameLabel.setText("Username: @" + current.getUsername() + "  |  ID: " + current.getId());

        nameField.setText(current.getFullName());
        emailField.setText(current.getEmail());
        deptField.setText(current.getDepartment());
        phoneField.setText(current.getPhone());
        newPasswordField.setText("");

        if (current instanceof Teacher teacher) {
            extraLabel.setText("Subjects (comma-separated):");
            extraField.setText(String.join(", ", teacher.getSubjects()));
            scopeLabel.setText("Employee Code: " + teacher.getEmployeeCode());

            int sessionsCount = context.sessionService().getSessionsForCurrentUser().size();
            int reqCount = context.lendingService().getRequestsForCurrentUser().size();
            int repCount = context.reportService().getReportsForCurrentUser().size();
            personalSummaryArea.setText(
                    "Teaching Subjects:\n  " + (teacher.getSubjects().isEmpty() ? "General" : String.join(", ", teacher.getSubjects()))
                            + "\n\nActivity Snapshot:\n"
                            + "  • Laboratory Sessions Conducted/Joined: " + sessionsCount + "\n"
                            + "  • Equipment Lending Requests: " + reqCount + "\n"
                            + "  • Session Reports Filed: " + repCount + "\n\n"
                            + "Note: Additional Teachers and Lab Assistants can be added directly inside any Live Session Room.");
        } else if (current instanceof LabFaculty faculty) {
            extraLabel.setText("Designation:");
            extraField.setText(faculty.getDesignation());
            String labs = context.authService().getAccessibleLaboratoriesForCurrentUser().stream()
                    .map(Laboratory::toString)
                    .collect(Collectors.joining("\n  • "));
            scopeLabel.setText("Designation: " + faculty.getDesignation());

            int managedEq = (int) context.equipmentService().getAllEquipment().stream()
                    .filter(e -> faculty.canManageLab(e.getLaboratoryId())).count();
            int labReqs = context.lendingService().getRequestsForCurrentUser().size();
            personalSummaryArea.setText(
                    "Assigned Laboratories (Access Scope):\n"
                            + (labs.isEmpty() ? "  • None assigned yet" : "  • " + labs)
                            + "\n\nOperations Snapshot:\n"
                            + "  • Equipment Catalog Items Managed: " + managedEq + "\n"
                            + "  • Lending Requests in Assigned Labs: " + labReqs + "\n\n"
                            + "Note: Lab Assistants can also be assigned dynamically inside Live Session Rooms.");
        }
    }

    private void saveProfile() {
        try {
            User current = context.authService().requireLoggedIn();
            String pwd = new String(newPasswordField.getPassword());
            context.authService().updateProfile(
                    current.getId(),
                    nameField.getText(),
                    emailField.getText(),
                    deptField.getText(),
                    phoneField.getText(),
                    extraField.getText(),
                    pwd);
            Theme.showInfo(this, "Your profile has been updated.");
        } catch (Exception ex) {
            Theme.showError(this, ex);
        }
    }
}
