package com.campuscare.ui.views;

import com.campuscare.model.Role;
import com.campuscare.model.User;
import com.campuscare.service.AuthService;
import com.campuscare.ui.components.*;
import com.campuscare.ui.theme.UITheme;

import javax.swing.*;
import java.awt.*;
import java.util.function.Consumer;

/**
 * Modern, Smart, and HCI-Compliant Login View for CampusCare (BBS-UTECH).
 * 
 * HCI Principles Applied:
 * - Minimal Cognitive Load: Zero walls of text or marketing clutter.
 * - Clear Visual Hierarchy: Clean university masthead, elevated authentication card, and subtle footer.
 * - Fitts's & Hick's Law: Accessible touch/click targets and instant 1-click viva evaluation buttons.
 * - Responsive: Works flawlessly across 1366x768 (125% DPI scaling) to 4K displays.
 */
public class LoginView extends JPanel {
    private final AuthService authService;
    private final Consumer<User> onLoginSuccess;

    private RoleChipGroup roleChips;
    private ModernTextField txtEmail;
    private ModernPasswordField txtPassword;
    private ModernButton btnTogglePass;
    private boolean isPasswordVisible = false;
    private ModernButton btnSignIn;
    private JLabel lblError;

    public LoginView(Consumer<User> onLoginSuccess) {
        this.authService = AuthService.getInstance();
        this.onLoginSuccess = onLoginSuccess;

        setLayout(new BorderLayout());
        setBackground(UITheme.BG_SURFACE);

        buildUI();
    }

    private void buildUI() {
        // ==========================================
        // 1. TOP BRAND MASTHEAD (University Context)
        // ==========================================
        JPanel topMasthead = new JPanel(new BorderLayout());
        topMasthead.setBackground(UITheme.CARD_BG);
        topMasthead.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.LINE_BORDER),
                BorderFactory.createEmptyBorder(10, 24, 10, 24)
        ));

        // Left brand & institution info
        JPanel brandLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        brandLeft.setOpaque(false);

        RoundedPanel logoBadge = new RoundedPanel(8, UITheme.PRIMARY_TEAL, UITheme.PRIMARY_TEAL);
        logoBadge.setPreferredSize(new Dimension(32, 32));
        logoBadge.setLayout(new GridBagLayout());
        JLabel lblLogoCC = new JLabel("CC");
        lblLogoCC.setFont(new Font(UITheme.FONT_FAMILY, Font.BOLD, 14));
        lblLogoCC.setForeground(Color.WHITE);
        logoBadge.add(lblLogoCC);
        brandLeft.add(logoBadge);

        JLabel lblBrandName = new JLabel("CampusCare");
        lblBrandName.setFont(new Font(UITheme.FONT_FAMILY, Font.BOLD, 16));
        lblBrandName.setForeground(UITheme.TEXT_INK);
        brandLeft.add(lblBrandName);

        JLabel lblSep = new JLabel("·");
        lblSep.setFont(new Font(UITheme.FONT_FAMILY, Font.BOLD, 14));
        lblSep.setForeground(UITheme.TEXT_LIGHT);
        brandLeft.add(lblSep);

        JLabel lblUnivName = new JLabel("BBS-UTECH Smart Issue Resolution Portal");
        lblUnivName.setFont(UITheme.FONT_BODY_MEDIUM);
        lblUnivName.setForeground(UITheme.TEXT_MUTED);
        brandLeft.add(lblUnivName);

        topMasthead.add(brandLeft, BorderLayout.WEST);

        // Right system status pill
        JPanel statusRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        statusRight.setOpaque(false);

        RoundedPanel statusPill = new RoundedPanel(12, UITheme.STATUS_RESOLVED_BG, new Color(0xBB, 0xF7, 0xD0));
        statusPill.setLayout(new FlowLayout(FlowLayout.CENTER, 8, 3));
        JLabel lblStatusDot = new JLabel("●");
        lblStatusDot.setFont(new Font(UITheme.FONT_FAMILY, Font.BOLD, 10));
        lblStatusDot.setForeground(UITheme.STATUS_RESOLVED_TEXT);
        JLabel lblStatusText = new JLabel("System Online");
        lblStatusText.setFont(UITheme.FONT_SMALL_BOLD);
        lblStatusText.setForeground(UITheme.STATUS_RESOLVED_TEXT);
        statusPill.add(lblStatusDot);
        statusPill.add(lblStatusText);
        statusRight.add(statusPill);

        JLabel lblVersion = new JLabel("v1.0 (Viva Release)");
        lblVersion.setFont(UITheme.FONT_SMALL);
        lblVersion.setForeground(UITheme.TEXT_LIGHT);
        statusRight.add(lblVersion);

        topMasthead.add(statusRight, BorderLayout.EAST);
        add(topMasthead, BorderLayout.NORTH);

        // ==========================================
        // 2. CENTER CANVAS WITH ELEVATED LOGIN CARD
        // ==========================================
        JPanel centerCanvas = new JPanel(new GridBagLayout());
        centerCanvas.setOpaque(false);

        // Elevated modern card with drop shadow
        RoundedPanel card = new RoundedPanel(20, UITheme.CARD_BG, UITheme.LINE_BORDER);
        card.setDrawShadow(true);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(24, 32, 22, 32));
        card.setPreferredSize(new Dimension(460, 520));
        card.setMaximumSize(new Dimension(480, 540));
        card.setMinimumSize(new Dimension(420, 480));

        // Card Header: CC Icon + Heading + Subtitle (All Center Aligned)
        RoundedPanel cardLogo = new RoundedPanel(10, UITheme.PRIMARY_TEAL, UITheme.PRIMARY_TEAL);
        cardLogo.setPreferredSize(new Dimension(42, 42));
        cardLogo.setMaximumSize(new Dimension(42, 42));
        cardLogo.setLayout(new GridBagLayout());
        cardLogo.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel lblCardLogoText = new JLabel("CC");
        lblCardLogoText.setFont(new Font(UITheme.FONT_FAMILY, Font.BOLD, 16));
        lblCardLogoText.setForeground(Color.WHITE);
        cardLogo.add(lblCardLogoText);
        card.add(cardLogo);
        card.add(Box.createVerticalStrut(8));

        JLabel lblCardTitle = new JLabel("Sign In to CampusCare");
        lblCardTitle.setFont(UITheme.FONT_SECTION_TITLE);
        lblCardTitle.setForeground(UITheme.TEXT_INK);
        lblCardTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(lblCardTitle);
        card.add(Box.createVerticalStrut(2));

        JLabel lblCardSub = new JLabel("Enter your BBS-UTECH university credentials");
        lblCardSub.setFont(UITheme.FONT_BODY_MEDIUM);
        lblCardSub.setForeground(UITheme.TEXT_MUTED);
        lblCardSub.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(lblCardSub);
        card.add(Box.createVerticalStrut(14));

        // Form Container with Consistent Full-Width Child Layout
        int formWidth = 390;

        // Role Segmented Tabs
        JPanel rolePanel = new JPanel(new BorderLayout(0, 4));
        rolePanel.setOpaque(false);
        rolePanel.setMaximumSize(new Dimension(formWidth, 60));
        rolePanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblRolePrompt = new JLabel("Select Portal Role");
        lblRolePrompt.setFont(UITheme.FONT_BODY_BOLD);
        lblRolePrompt.setForeground(UITheme.TEXT_INK);
        rolePanel.add(lblRolePrompt, BorderLayout.NORTH);

        roleChips = new RoleChipGroup(Role.STUDENT);
        rolePanel.add(roleChips, BorderLayout.CENTER);
        card.add(rolePanel);
        card.add(Box.createVerticalStrut(10));

        // University Email Field
        JPanel emailPanel = new JPanel(new BorderLayout(0, 3));
        emailPanel.setOpaque(false);
        emailPanel.setMaximumSize(new Dimension(formWidth, 60));
        emailPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblEmail = new JLabel("University Email");
        lblEmail.setFont(UITheme.FONT_BODY_BOLD);
        lblEmail.setForeground(UITheme.TEXT_INK);
        emailPanel.add(lblEmail, BorderLayout.NORTH);

        txtEmail = new ModernTextField("name@bbs-utech.edu.pk");
        txtEmail.setText("student@bbs-utech.edu.pk");
        txtEmail.setPreferredSize(new Dimension(formWidth, 36));
        emailPanel.add(txtEmail, BorderLayout.CENTER);
        card.add(emailPanel);
        card.add(Box.createVerticalStrut(8));

        // Password Field with Clean "Show" / "Hide" Button
        JPanel passPanel = new JPanel(new BorderLayout(0, 3));
        passPanel.setOpaque(false);
        passPanel.setMaximumSize(new Dimension(formWidth, 60));
        passPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblPass = new JLabel("Password");
        lblPass.setFont(UITheme.FONT_BODY_BOLD);
        lblPass.setForeground(UITheme.TEXT_INK);
        passPanel.add(lblPass, BorderLayout.NORTH);

        JPanel passRow = new JPanel(new BorderLayout(8, 0));
        passRow.setOpaque(false);

        txtPassword = new ModernPasswordField("••••••••");
        txtPassword.setText("student123");
        txtPassword.setPreferredSize(new Dimension(305, 36));

        btnTogglePass = new ModernButton("Show", ModernButton.Style.GHOST, 8);
        btnTogglePass.setFont(UITheme.FONT_SMALL_BOLD);
        btnTogglePass.setPreferredSize(new Dimension(75, 36));
        btnTogglePass.addActionListener(e -> togglePasswordVisibility());

        passRow.add(txtPassword, BorderLayout.CENTER);
        passRow.add(btnTogglePass, BorderLayout.EAST);
        passPanel.add(passRow, BorderLayout.CENTER);
        card.add(passPanel);

        // Role chip change listener updates default emails for instant testing
        roleChips.setOnRoleChanged(role -> {
            switch (role) {
                case STUDENT -> {
                    txtEmail.setText("student@bbs-utech.edu.pk");
                    txtPassword.setText("student123");
                }
                case TEACHER -> {
                    txtEmail.setText("teacher@bbs-utech.edu.pk");
                    txtPassword.setText("teacher123");
                }
                case ADMIN -> {
                    txtEmail.setText("admin@bbs-utech.edu.pk");
                    txtPassword.setText("admin123");
                }
            }
            lblError.setText(" ");
        });

        // Error message label
        lblError = new JLabel(" ");
        lblError.setFont(UITheme.FONT_SMALL_BOLD);
        lblError.setForeground(new Color(0xDC, 0x26, 0x26));
        lblError.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(Box.createVerticalStrut(3));
        card.add(lblError);
        card.add(Box.createVerticalStrut(3));

        // Sign In Action Button
        btnSignIn = new ModernButton("Sign In to CampusCare", ModernButton.Style.PRIMARY);
        btnSignIn.setPreferredSize(new Dimension(formWidth, 40));
        btnSignIn.setMaximumSize(new Dimension(formWidth, 40));
        btnSignIn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnSignIn.addActionListener(e -> performLogin());
        card.add(btnSignIn);

        // Registration and Account Deletion Links
        card.add(Box.createVerticalStrut(8));
        JPanel registerRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        registerRow.setOpaque(false);
        registerRow.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblNoAcc = new JLabel("New to CampusCare?");
        lblNoAcc.setFont(UITheme.FONT_BODY_MEDIUM);
        lblNoAcc.setForeground(UITheme.TEXT_MUTED);

        JButton btnRegister = new JButton("Create account");
        btnRegister.setFont(UITheme.FONT_BODY_BOLD);
        btnRegister.setForeground(UITheme.PRIMARY_TEAL);
        btnRegister.setBorderPainted(false);
        btnRegister.setContentAreaFilled(false);
        btnRegister.setFocusPainted(false);
        btnRegister.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnRegister.addActionListener(e -> showRegistrationDialog());

        JLabel lblDot = new JLabel("·");
        lblDot.setForeground(UITheme.TEXT_LIGHT);

        JButton btnDeleteAccount = new JButton("Delete account");
        btnDeleteAccount.setFont(UITheme.FONT_BODY_BOLD);
        btnDeleteAccount.setForeground(new Color(0xDC, 0x26, 0x26));
        btnDeleteAccount.setBorderPainted(false);
        btnDeleteAccount.setContentAreaFilled(false);
        btnDeleteAccount.setFocusPainted(false);
        btnDeleteAccount.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnDeleteAccount.addActionListener(e -> showDeleteAccountDialog());

        registerRow.add(lblNoAcc);
        registerRow.add(btnRegister);
        registerRow.add(lblDot);
        registerRow.add(btnDeleteAccount);
        card.add(registerRow);

        card.add(Box.createVerticalStrut(10));

        // Viva Quick Demo Buttons (Minimal & Clean, 1 Row, Zero Truncation!)
        RoundedPanel demoPanel = new RoundedPanel(10, new Color(0xF8, 0xFA, 0xFC), UITheme.LINE_BORDER);
        demoPanel.setLayout(new BorderLayout(0, 6));
        demoPanel.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        demoPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        demoPanel.setMaximumSize(new Dimension(formWidth, 74));
        demoPanel.setPreferredSize(new Dimension(formWidth, 74));

        JLabel lblDemo = new JLabel("Quick 1-Click Demo Login:");
        lblDemo.setFont(UITheme.FONT_SMALL_BOLD);
        lblDemo.setForeground(UITheme.TEXT_MUTED);
        demoPanel.add(lblDemo, BorderLayout.NORTH);

        JPanel demoBtns = new JPanel(new GridLayout(1, 3, 6, 0));
        demoBtns.setOpaque(false);

        ModernButton btnDemoStudent = new ModernButton("Student", ModernButton.Style.GHOST, 6);
        btnDemoStudent.setFont(UITheme.FONT_SMALL_BOLD);
        btnDemoStudent.addActionListener(e -> loginDemo(Role.STUDENT));

        ModernButton btnDemoTeacher = new ModernButton("Teacher", ModernButton.Style.GHOST, 6);
        btnDemoTeacher.setFont(UITheme.FONT_SMALL_BOLD);
        btnDemoTeacher.addActionListener(e -> loginDemo(Role.TEACHER));

        ModernButton btnDemoAdmin = new ModernButton("Admin / HOD", ModernButton.Style.GHOST, 6);
        btnDemoAdmin.setFont(UITheme.FONT_SMALL_BOLD);
        btnDemoAdmin.addActionListener(e -> loginDemo(Role.ADMIN));

        demoBtns.add(btnDemoStudent);
        demoBtns.add(btnDemoTeacher);
        demoBtns.add(btnDemoAdmin);
        demoPanel.add(demoBtns, BorderLayout.CENTER);

        card.add(demoPanel);

        // Center card inside GridBagLayout
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(16, 16, 16, 16);

        centerCanvas.add(card, gbc);

        JScrollPane scrollPane = new JScrollPane(centerCanvas);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(14);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);

        add(scrollPane, BorderLayout.CENTER);

        // ==========================================
        // 3. BOTTOM FOOTER BAR (Clean University Footer)
        // ==========================================
        JPanel bottomFooter = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 8));
        bottomFooter.setBackground(UITheme.BG_SURFACE);
        bottomFooter.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.LINE_BORDER));

        JLabel lblFooterUniv = new JLabel("Benazir Bhutto Shaheed University of Technology and Skill Development (BBS-UTECH) · Khairpur Mirs");
        lblFooterUniv.setFont(UITheme.FONT_SMALL);
        lblFooterUniv.setForeground(UITheme.TEXT_LIGHT);
        bottomFooter.add(lblFooterUniv);

        add(bottomFooter, BorderLayout.SOUTH);
    }

    private void togglePasswordVisibility() {
        if (isPasswordVisible) {
            txtPassword.setEchoChar('•');
            btnTogglePass.setText("Show");
            isPasswordVisible = false;
        } else {
            txtPassword.setEchoChar((char) 0);
            btnTogglePass.setText("Hide");
            isPasswordVisible = true;
        }
    }

    private void performLogin() {
        String email = txtEmail.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();
        Role role = roleChips.getSelectedRole();

        if (email.isEmpty()) {
            lblError.setText("[!] Please enter your university email");
            txtEmail.requestFocus();
            return;
        }

        if (btnSignIn != null) {
            btnSignIn.setText("Signing in...");
            btnSignIn.setEnabled(false);
        }
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

        SwingUtilities.invokeLater(() -> {
            try {
                AuthService.LoginResult res = authService.login(email, password, role);
                setCursor(Cursor.getDefaultCursor());
                if (res.isSuccess()) {
                    lblError.setText(" ");
                    if (onLoginSuccess != null) {
                        onLoginSuccess.accept(res.getUser());
                    }
                } else {
                    if (btnSignIn != null) {
                        btnSignIn.setText("Sign In to CampusCare");
                        btnSignIn.setEnabled(true);
                    }
                    lblError.setText("[!] " + res.getMessage());
                }
            } catch (Exception ex) {
                setCursor(Cursor.getDefaultCursor());
                if (btnSignIn != null) {
                    btnSignIn.setText("Sign In to CampusCare");
                    btnSignIn.setEnabled(true);
                }
                lblError.setText("[!] Login error: " + ex.getMessage());
            }
        });
    }

    private void loginDemo(Role role) {
        if (btnSignIn != null) {
            btnSignIn.setText("Signing in as " + role.getDisplayName() + "...");
            btnSignIn.setEnabled(false);
        }
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

        SwingUtilities.invokeLater(() -> {
            try {
                User user = authService.loginAsDemo(role);
                setCursor(Cursor.getDefaultCursor());
                if (onLoginSuccess != null) {
                    onLoginSuccess.accept(user);
                }
            } catch (Exception ex) {
                setCursor(Cursor.getDefaultCursor());
                if (btnSignIn != null) {
                    btnSignIn.setText("Sign In to CampusCare");
                    btnSignIn.setEnabled(true);
                }
                lblError.setText("[!] Demo login error: " + ex.getMessage());
            }
        });
    }

    public void resetFields() {
        if (btnSignIn != null) {
            btnSignIn.setText("Sign In to CampusCare");
            btnSignIn.setEnabled(true);
        }
        setCursor(Cursor.getDefaultCursor());
        if (lblError != null) {
            lblError.setText(" ");
        }
        if (txtPassword != null) {
            txtPassword.setText("");
        }
    }

    private void showRegistrationDialog() {
        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Register New BBS-UTECH Account", true);
        dlg.setLayout(new BorderLayout());
        dlg.setSize(480, 540);
        dlg.setLocationRelativeTo(this);
        dlg.setResizable(true);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(UITheme.CARD_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JLabel lblH = new JLabel("Create CampusCare Account");
        lblH.setFont(UITheme.FONT_SECTION_TITLE);
        lblH.setForeground(UITheme.TEXT_INK);
        panel.add(lblH);

        JLabel lblSub = new JLabel("Enter your BBS-UTECH university credentials.");
        lblSub.setFont(UITheme.FONT_SMALL);
        lblSub.setForeground(UITheme.TEXT_MUTED);
        panel.add(lblSub);
        panel.add(Box.createVerticalStrut(14));

        // Name
        panel.add(new JLabel("Full Name:"));
        ModernTextField regName = new ModernTextField("e.g. Asad Ullah");
        regName.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        panel.add(regName);
        panel.add(Box.createVerticalStrut(8));

        // Email
        panel.add(new JLabel("University Email:"));
        ModernTextField regEmail = new ModernTextField("e.g. asad@bbs-utech.edu.pk");
        regEmail.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        panel.add(regEmail);
        panel.add(Box.createVerticalStrut(8));

        // Role
        panel.add(new JLabel("Role:"));
        RoleChipGroup regRoleChips = new RoleChipGroup(Role.STUDENT);
        panel.add(regRoleChips);
        panel.add(Box.createVerticalStrut(8));

        // Department
        panel.add(new JLabel("Department:"));
        ModernTextField regDept = new ModernTextField("e.g. Computer Science / Electrical");
        regDept.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        panel.add(regDept);
        panel.add(Box.createVerticalStrut(8));

        // Roll Number
        panel.add(new JLabel("Roll Number / Employee ID:"));
        ModernTextField regRoll = new ModernTextField("e.g. CS-2023-012");
        regRoll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        panel.add(regRoll);
        panel.add(Box.createVerticalStrut(8));

        // Password with Show/Hide toggle
        panel.add(new JLabel("Password:"));
        JPanel regPassRow = new JPanel(new BorderLayout(8, 0));
        regPassRow.setOpaque(false);
        regPassRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        ModernPasswordField regPass = new ModernPasswordField("••••••••");
        ModernButton btnRegTogglePass = new ModernButton("Show", ModernButton.Style.GHOST, 8);
        btnRegTogglePass.setFont(UITheme.FONT_SMALL_BOLD);
        btnRegTogglePass.setPreferredSize(new Dimension(75, 36));
        boolean[] regPassVisible = {false};
        btnRegTogglePass.addActionListener(e -> {
            if (regPassVisible[0]) {
                regPass.setEchoChar('•');
                btnRegTogglePass.setText("Show");
                regPassVisible[0] = false;
            } else {
                regPass.setEchoChar((char) 0);
                btnRegTogglePass.setText("Hide");
                regPassVisible[0] = true;
            }
        });

        regPassRow.add(regPass, BorderLayout.CENTER);
        regPassRow.add(btnRegTogglePass, BorderLayout.EAST);
        panel.add(regPassRow);
        panel.add(Box.createVerticalStrut(12));

        JLabel regError = new JLabel(" ");
        regError.setForeground(new Color(0xDC, 0x26, 0x26));
        regError.setFont(UITheme.FONT_SMALL_BOLD);
        panel.add(regError);
        panel.add(Box.createVerticalStrut(6));

        ModernButton btnSubmit = new ModernButton("Create My Account", ModernButton.Style.PRIMARY);
        btnSubmit.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        btnSubmit.addActionListener(e -> {
            AuthService.LoginResult res = authService.register(
                    regName.getText(),
                    regEmail.getText(),
                    new String(regPass.getPassword()),
                    regRoleChips.getSelectedRole(),
                    regDept.getText(),
                    regRoll.getText()
            );
            if (res.isSuccess()) {
                dlg.dispose();
                if (onLoginSuccess != null) {
                    onLoginSuccess.accept(res.getUser());
                }
            } else {
                regError.setText("[!] " + res.getMessage());
            }
        });
        panel.add(btnSubmit);

        JScrollPane scroll = new JScrollPane(panel);
        scroll.setBorder(null);
        dlg.add(scroll, BorderLayout.CENTER);
        dlg.setVisible(true);
    }

    private void showDeleteAccountDialog() {
        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Delete BBS-UTECH Account", true);
        dlg.setLayout(new BorderLayout());
        dlg.setSize(440, 320);
        dlg.setLocationRelativeTo(this);
        dlg.setResizable(false);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(UITheme.CARD_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JLabel lblH = new JLabel("Delete Account");
        lblH.setFont(UITheme.FONT_SECTION_TITLE);
        lblH.setForeground(new Color(0xDC, 0x26, 0x26));
        panel.add(lblH);

        JLabel lblSub = new JLabel("Enter your credentials to permanently delete your account.");
        lblSub.setFont(UITheme.FONT_SMALL);
        lblSub.setForeground(UITheme.TEXT_MUTED);
        panel.add(lblSub);
        panel.add(Box.createVerticalStrut(14));

        panel.add(new JLabel("University Email:"));
        ModernTextField delEmail = new ModernTextField("name@bbs-utech.edu.pk");
        delEmail.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        panel.add(delEmail);
        panel.add(Box.createVerticalStrut(8));

        panel.add(new JLabel("Password:"));
        ModernPasswordField delPass = new ModernPasswordField("••••••••");
        delPass.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        panel.add(delPass);
        panel.add(Box.createVerticalStrut(10));

        JLabel lblDelError = new JLabel(" ");
        lblDelError.setForeground(new Color(0xDC, 0x26, 0x26));
        lblDelError.setFont(UITheme.FONT_SMALL_BOLD);
        panel.add(lblDelError);
        panel.add(Box.createVerticalStrut(6));

        ModernButton btnConfirmDelete = new ModernButton("Permanently Delete Account", ModernButton.Style.DANGER);
        btnConfirmDelete.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        btnConfirmDelete.addActionListener(e -> {
            String email = delEmail.getText().trim();
            String pass = new String(delPass.getPassword()).trim();
            if (email.isEmpty() || pass.isEmpty()) {
                lblDelError.setText("Please enter both email and password.");
                return;
            }
            AuthService.LoginResult res = authService.login(email, pass, null);
            if (!res.isSuccess()) {
                lblDelError.setText("Invalid credentials: " + res.getMessage());
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(dlg,
                    "Are you sure you want to permanently delete account " + email + "?\nThis action cannot be undone.",
                    "Confirm Account Deletion",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);
            if (confirm == JOptionPane.YES_OPTION) {
                boolean deleted = authService.deleteAccount(email);
                if (deleted) {
                    dlg.dispose();
                    JOptionPane.showMessageDialog(this,
                            "Account (" + email + ") has been permanently deleted.",
                            "Account Deleted",
                            JOptionPane.INFORMATION_MESSAGE);
                } else {
                    lblDelError.setText("Failed to delete account from database.");
                }
            }
        });
        panel.add(btnConfirmDelete);

        dlg.add(panel, BorderLayout.CENTER);
        dlg.setVisible(true);
    }
}
