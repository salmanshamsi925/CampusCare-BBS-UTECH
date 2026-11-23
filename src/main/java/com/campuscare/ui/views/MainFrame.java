package com.campuscare.ui.views;

import com.campuscare.model.User;
import com.campuscare.service.AuthService;
import com.campuscare.ui.components.ModernButton;
import com.campuscare.ui.components.ModernPasswordField;
import com.campuscare.ui.components.RoundedPanel;
import com.campuscare.ui.theme.UITheme;
import com.campuscare.ui.theme.UIUtils;
import com.campuscare.ui.views.admin.AdminDashboardView;
import com.campuscare.ui.views.admin.ComplaintsTableView;
import com.campuscare.ui.views.student.CampusIssuesView;
import com.campuscare.ui.views.student.StudentHomeView;
import com.campuscare.ui.views.student.SubmitComplaintView;
import com.campuscare.ui.views.student.TrackStatusView;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Master Main Window Frame for CampusCare.
 * Implements modern HCI desktop architecture with top masthead,
 * clean responsive sidebar navigation, and dynamic CardLayout views.
 */
public class MainFrame extends JFrame {
    private User currentUser;
    private final AuthService authService;

    // Root CardLayout for seamless Login <-> Dashboard transitions without closing window
    private CardLayout rootCardLayout;
    private JPanel rootContainer;
    private LoginView loginView;
    private JPanel appContainer;

    // Layout components for main app
    private JPanel mastheadPanel;
    private JPanel sidebarPanel;
    private JPanel contentContainer;
    private CardLayout cardLayout;

    // Masthead dynamic labels
    private JLabel lblMastheadInit;
    private JLabel lblMastheadName;
    private JLabel lblMastheadRole;

    // Sidebar dynamic container
    private JPanel navButtonsContainer;
    private final List<NavButton> navButtons = new ArrayList<>();

    // Sub-views
    private StudentHomeView studentHomeView;
    private SubmitComplaintView submitComplaintView;
    private CampusIssuesView campusIssuesView;
    private TrackStatusView trackStatusView;
    private AdminDashboardView adminDashboardView;
    private ComplaintsTableView complaintsTableView;

    public MainFrame() {
        this(null);
    }

    public MainFrame(User initialUser) {
        this.currentUser = initialUser;
        this.authService = AuthService.getInstance();

        setTitle(currentUser != null
                ? "CampusCare · Smart University Complaint & Resolution System (BBS-UTECH)"
                : "CampusCare · Sign In (BBS-UTECH)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(true);

        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int targetW = (int) (screenSize.width * 0.88);
        int targetH = (int) (screenSize.height * 0.88);
        setSize(Math.max(1024, targetW), Math.max(650, targetH));
        setMinimumSize(new Dimension(900, 580));
        setLocationRelativeTo(null);

        // Open Maximized like a modern web application dashboard
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        buildMasterUI();
    }

    private void buildMasterUI() {
        getContentPane().setLayout(new BorderLayout());
        getContentPane().setBackground(UITheme.BG_SURFACE);

        rootCardLayout = new CardLayout();
        rootContainer = new JPanel(rootCardLayout);
        rootContainer.setOpaque(false);

        // 1. Root Card "LOGIN"
        loginView = new LoginView(user -> showApp(user));
        JScrollPane loginScroll = new JScrollPane(loginView);
        loginScroll.setBorder(null);
        loginScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        loginScroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        loginScroll.getVerticalScrollBar().setUnitIncrement(16);
        loginScroll.getViewport().setBackground(UITheme.BG_SURFACE);
        rootContainer.add(loginScroll, "LOGIN");

        // 2. Root Card "APP"
        appContainer = new JPanel(new BorderLayout());
        appContainer.setOpaque(false);

        mastheadPanel = buildMasthead();
        appContainer.add(mastheadPanel, BorderLayout.NORTH);

        JPanel bodyPanel = new JPanel(new BorderLayout());
        bodyPanel.setOpaque(false);

        sidebarPanel = buildSidebar();
        bodyPanel.add(sidebarPanel, BorderLayout.WEST);

        cardLayout = new CardLayout();
        contentContainer = new JPanel(cardLayout);
        contentContainer.setOpaque(false);

        initializeViews();
        bodyPanel.add(contentContainer, BorderLayout.CENTER);
        appContainer.add(bodyPanel, BorderLayout.CENTER);

        rootContainer.add(appContainer, "APP");
        getContentPane().add(rootContainer, BorderLayout.CENTER);

        if (currentUser != null) {
            showApp(currentUser);
        } else {
            showLogin();
        }
    }

    public void showApp(User user) {
        this.currentUser = user;

        updateMastheadProfile();
        rebuildSidebarNav();

        if (studentHomeView != null) studentHomeView.setUser(user);
        if (campusIssuesView != null) campusIssuesView.setUser(user);
        if (submitComplaintView != null) submitComplaintView.setUser(user);
        if (trackStatusView != null) trackStatusView.setUser(user);
        if (complaintsTableView != null) complaintsTableView.setUser(user);
        if (adminDashboardView != null) adminDashboardView.refreshDashboard();

        if (user.isAdmin()) {
            selectNav("ADMIN_DASHBOARD");
        } else {
            selectNav("STUDENT_HOME");
        }

        setTitle("CampusCare · Smart University Complaint & Resolution System (BBS-UTECH)");
        rootCardLayout.show(rootContainer, "APP");
    }

    public void showLogin() {
        this.currentUser = null;
        if (loginView != null) {
            loginView.resetFields();
        }
        setTitle("CampusCare · Sign In (BBS-UTECH)");
        rootCardLayout.show(rootContainer, "LOGIN");
    }

    private JPanel buildMasthead() {
        JPanel masthead = new JPanel(new BorderLayout());
        masthead.setBackground(Color.WHITE);
        masthead.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.LINE_BORDER),
                BorderFactory.createEmptyBorder(12, 24, 12, 24)
        ));

        // Brand on Left
        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        brand.setOpaque(false);

        RoundedPanel logoBox = new RoundedPanel(10, UITheme.PRIMARY_TEAL, UITheme.PRIMARY_TEAL);
        logoBox.setPreferredSize(new Dimension(38, 38));
        logoBox.setLayout(new GridBagLayout());
        JLabel lblLogo = new JLabel("CC");
        lblLogo.setFont(new Font(UITheme.FONT_FAMILY, Font.BOLD, 16));
        lblLogo.setForeground(Color.WHITE);
        logoBox.add(lblLogo);
        brand.add(logoBox);

        JPanel titleBlock = new JPanel();
        titleBlock.setLayout(new BoxLayout(titleBlock, BoxLayout.Y_AXIS));
        titleBlock.setOpaque(false);

        JLabel lblTitle = new JLabel("CampusCare");
        lblTitle.setFont(UITheme.FONT_SECTION_TITLE);
        lblTitle.setForeground(UITheme.TEXT_INK);

        JLabel lblSub = new JLabel("BBS-UTECH · University Issue Resolution Portal");
        lblSub.setFont(UITheme.FONT_SMALL);
        lblSub.setForeground(UITheme.TEXT_MUTED);

        titleBlock.add(lblTitle);
        titleBlock.add(lblSub);
        brand.add(titleBlock);

        masthead.add(brand, BorderLayout.WEST);

        // User Profile on Right
        JPanel userPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        userPanel.setOpaque(false);

        RoundedPanel avatar = new RoundedPanel(999, UITheme.SOFT_TEAL, UITheme.SOFT_TEAL);
        avatar.setPreferredSize(new Dimension(36, 36));
        avatar.setLayout(new GridBagLayout());
        lblMastheadInit = new JLabel("U");
        lblMastheadInit.setFont(UITheme.FONT_BODY_BOLD);
        lblMastheadInit.setForeground(UITheme.PRIMARY_TEAL);
        avatar.add(lblMastheadInit);
        userPanel.add(avatar);

        JPanel nameRole = new JPanel();
        nameRole.setLayout(new BoxLayout(nameRole, BoxLayout.Y_AXIS));
        nameRole.setOpaque(false);

        lblMastheadName = new JLabel("User");
        lblMastheadName.setFont(UITheme.FONT_BODY_BOLD);
        lblMastheadName.setForeground(UITheme.TEXT_INK);

        lblMastheadRole = new JLabel("Student (Campus)");
        lblMastheadRole.setFont(UITheme.FONT_SMALL);
        lblMastheadRole.setForeground(UITheme.TEXT_MUTED);

        nameRole.add(lblMastheadName);
        nameRole.add(lblMastheadRole);
        userPanel.add(nameRole);

        // Profile and Logout Buttons (Clean HCI Masthead)
        ModernButton btnProfile = new ModernButton("My Account", ModernButton.Style.GHOST, 8);
        btnProfile.setFont(UITheme.FONT_SMALL_BOLD);
        btnProfile.setPreferredSize(new Dimension(95, 32));
        btnProfile.addActionListener(e -> showAccountProfileDialog());
        userPanel.add(btnProfile);

        ModernButton btnLogout = new ModernButton("Sign Out", ModernButton.Style.GHOST, 8);
        btnLogout.setFont(UITheme.FONT_SMALL_BOLD);
        btnLogout.setPreferredSize(new Dimension(85, 32));
        btnLogout.addActionListener(e -> performLogout());
        userPanel.add(btnLogout);

        masthead.add(userPanel, BorderLayout.EAST);
        updateMastheadProfile();
        return masthead;
    }

    private void updateMastheadProfile() {
        if (currentUser == null) return;
        String initial = (currentUser.getName() != null && !currentUser.getName().isEmpty())
                ? currentUser.getName().substring(0, 1).toUpperCase() : "U";
        if (lblMastheadInit != null) lblMastheadInit.setText(initial);
        if (lblMastheadName != null) lblMastheadName.setText(currentUser.getName());
        if (lblMastheadRole != null) {
            String roleStr = currentUser.getRole().getDisplayName();
            lblMastheadRole.setText(roleStr + " (" + (currentUser.getDepartment() != null ? currentUser.getDepartment() : "Campus") + ")");
        }
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(Color.WHITE);
        sidebar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, UITheme.LINE_BORDER),
                BorderFactory.createEmptyBorder(20, 14, 20, 14)
        ));
        sidebar.setPreferredSize(new Dimension(230, 0));

        JLabel lblNavHeading = new JLabel("NAVIGATION");
        lblNavHeading.setFont(new Font(UITheme.FONT_FAMILY, Font.BOLD, 11));
        lblNavHeading.setForeground(UITheme.TEXT_LIGHT);
        lblNavHeading.setBorder(BorderFactory.createEmptyBorder(0, 8, 10, 0));
        lblNavHeading.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(lblNavHeading);

        navButtonsContainer = new JPanel();
        navButtonsContainer.setLayout(new BoxLayout(navButtonsContainer, BoxLayout.Y_AXIS));
        navButtonsContainer.setOpaque(false);
        navButtonsContainer.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(navButtonsContainer);

        rebuildSidebarNav();

        sidebar.add(Box.createVerticalGlue());

        // Quick Switch User / Demo helper at bottom of sidebar
        RoundedPanel roleSwitchBox = new RoundedPanel(12, UITheme.BG_SURFACE, UITheme.LINE_BORDER);
        roleSwitchBox.setLayout(new BoxLayout(roleSwitchBox, BoxLayout.Y_AXIS));
        roleSwitchBox.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        roleSwitchBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
        roleSwitchBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSwitchTitle = new JLabel("Switch Role:");
        lblSwitchTitle.setFont(UITheme.FONT_SMALL_BOLD);
        lblSwitchTitle.setForeground(UITheme.TEXT_MUTED);
        roleSwitchBox.add(lblSwitchTitle);
        roleSwitchBox.add(Box.createVerticalStrut(6));

        JPanel switchRow = new JPanel(new GridLayout(1, 2, 4, 0));
        switchRow.setOpaque(false);

        ModernButton btnSwStudent = new ModernButton("Student", ModernButton.Style.GHOST, 6);
        btnSwStudent.setFont(UITheme.FONT_SMALL);
        btnSwStudent.addActionListener(e -> switchDemoUser(com.campuscare.model.Role.STUDENT));

        ModernButton btnSwAdmin = new ModernButton("Admin/HOD", ModernButton.Style.GHOST, 6);
        btnSwAdmin.setFont(UITheme.FONT_SMALL);
        btnSwAdmin.addActionListener(e -> switchDemoUser(com.campuscare.model.Role.ADMIN));

        switchRow.add(btnSwStudent);
        switchRow.add(btnSwAdmin);
        roleSwitchBox.add(switchRow);

        sidebar.add(roleSwitchBox);

        return sidebar;
    }

    private void rebuildSidebarNav() {
        if (navButtonsContainer == null) return;
        navButtonsContainer.removeAll();
        navButtons.clear();

        if (currentUser != null && currentUser.isAdmin()) {
            addNavButton(navButtonsContainer, "Analytics Dashboard", "ADMIN_DASHBOARD");
            addNavButton(navButtonsContainer, "All Complaints Table", "ADMIN_TABLE");
            addNavButton(navButtonsContainer, "Campus Issues Wall", "CAMPUS_ISSUES");
            addNavButton(navButtonsContainer, "Submit Complaint", "SUBMIT_COMPLAINT");
            addNavButton(navButtonsContainer, "Track Status Timeline", "TRACK_STATUS");
        } else {
            addNavButton(navButtonsContainer, "My Complaints Home", "STUDENT_HOME");
            addNavButton(navButtonsContainer, "Submit New Complaint", "SUBMIT_COMPLAINT");
            addNavButton(navButtonsContainer, "Campus Issues Wall", "CAMPUS_ISSUES");
            addNavButton(navButtonsContainer, "Track Status Timeline", "TRACK_STATUS");
        }

        navButtonsContainer.revalidate();
        navButtonsContainer.repaint();
    }

    private void addNavButton(JPanel container, String text, String cardName) {
        NavButton btn = new NavButton(text, cardName);
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        navButtons.add(btn);
        container.add(btn);
        container.add(Box.createVerticalStrut(4));
    }

    private void initializeViews() {
        studentHomeView = new StudentHomeView(
                currentUser,
                () -> selectNav("SUBMIT_COMPLAINT"),
                complaint -> {
                    trackStatusView.selectComplaint(complaint);
                    selectNav("TRACK_STATUS");
                }
        );

        submitComplaintView = new SubmitComplaintView(
                currentUser,
                submittedComplaint -> {
                    trackStatusView.selectComplaint(submittedComplaint);
                    studentHomeView.refreshData();
                    if (adminDashboardView != null) adminDashboardView.refreshDashboard();
                    if (complaintsTableView != null) complaintsTableView.refreshTable();
                    selectNav("TRACK_STATUS");
                },
                () -> selectNav(currentUser.isAdmin() ? "ADMIN_DASHBOARD" : "STUDENT_HOME")
        );

        campusIssuesView = new CampusIssuesView(
                currentUser,
                complaint -> {
                    trackStatusView.selectComplaint(complaint);
                    selectNav("TRACK_STATUS");
                }
        );

        trackStatusView = new TrackStatusView(currentUser, null);

        adminDashboardView = new AdminDashboardView();
        complaintsTableView = new ComplaintsTableView(currentUser);

        contentContainer.add(studentHomeView, "STUDENT_HOME");
        contentContainer.add(submitComplaintView, "SUBMIT_COMPLAINT");
        contentContainer.add(campusIssuesView, "CAMPUS_ISSUES");
        contentContainer.add(trackStatusView, "TRACK_STATUS");
        contentContainer.add(adminDashboardView, "ADMIN_DASHBOARD");
        contentContainer.add(complaintsTableView, "ADMIN_TABLE");
    }

    public void selectNav(String cardName) {
        cardLayout.show(contentContainer, cardName);

        for (NavButton btn : navButtons) {
            btn.setActive(btn.cardName.equals(cardName));
        }

        // Trigger dynamic refresh on view entry
        switch (cardName) {
            case "STUDENT_HOME" -> studentHomeView.refreshData();
            case "CAMPUS_ISSUES" -> campusIssuesView.refreshIssues();
            case "ADMIN_DASHBOARD" -> adminDashboardView.refreshDashboard();
            case "ADMIN_TABLE" -> complaintsTableView.refreshTable();
        }
    }

    private void switchDemoUser(com.campuscare.model.Role role) {
        User switched = authService.loginAsDemo(role);
        showApp(switched);
    }

    private void showAccountProfileDialog() {
        if (currentUser == null) return;
        JDialog dlg = new JDialog(this, "My Account & Profile", true);
        dlg.setLayout(new BorderLayout());
        dlg.setSize(460, 420);
        dlg.setLocationRelativeTo(this);
        dlg.setResizable(false);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(UITheme.CARD_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 26));

        // Profile Header
        JPanel profileHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        profileHeader.setOpaque(false);
        profileHeader.setAlignmentX(Component.LEFT_ALIGNMENT);

        RoundedPanel avatar = new RoundedPanel(999, UITheme.SOFT_TEAL, UITheme.PRIMARY_TEAL);
        avatar.setPreferredSize(new Dimension(48, 48));
        avatar.setLayout(new GridBagLayout());
        JLabel lblInit = new JLabel(currentUser.getName() != null && !currentUser.getName().isEmpty()
                ? currentUser.getName().substring(0, 1).toUpperCase() : "U");
        lblInit.setFont(new Font(UITheme.FONT_FAMILY, Font.BOLD, 18));
        lblInit.setForeground(UITheme.PRIMARY_TEAL);
        avatar.add(lblInit);
        profileHeader.add(avatar);

        JPanel nameBox = new JPanel();
        nameBox.setLayout(new BoxLayout(nameBox, BoxLayout.Y_AXIS));
        nameBox.setOpaque(false);
        JLabel lblName = new JLabel(currentUser.getName());
        lblName.setFont(UITheme.FONT_SECTION_TITLE);
        lblName.setForeground(UITheme.TEXT_INK);
        JLabel lblRole = new JLabel(currentUser.getRole().getDisplayName() + " · BBS-UTECH Portal");
        lblRole.setFont(UITheme.FONT_SMALL);
        lblRole.setForeground(UITheme.TEXT_MUTED);
        nameBox.add(lblName);
        nameBox.add(lblRole);
        profileHeader.add(nameBox);
        panel.add(profileHeader);
        panel.add(Box.createVerticalStrut(18));

        // Account Details Card
        RoundedPanel detailsCard = new RoundedPanel(12, UITheme.BG_SURFACE, UITheme.LINE_BORDER);
        detailsCard.setLayout(new GridLayout(4, 2, 8, 8));
        detailsCard.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        detailsCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        addDetailRow(detailsCard, "University Email:", currentUser.getEmail());
        addDetailRow(detailsCard, "Department:", currentUser.getDepartment());
        addDetailRow(detailsCard, "ID / Roll Number:", currentUser.getRollNumber());
        addDetailRow(detailsCard, "Account Role:", currentUser.getRole().getDisplayName());
        panel.add(detailsCard);
        panel.add(Box.createVerticalStrut(14));

        // Security Card: Change Password
        RoundedPanel securityCard = new RoundedPanel(12, UITheme.BG_SURFACE, UITheme.LINE_BORDER);
        securityCard.setLayout(new BorderLayout(10, 0));
        securityCard.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        securityCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel secText = new JPanel();
        secText.setLayout(new BoxLayout(secText, BoxLayout.Y_AXIS));
        secText.setOpaque(false);
        JLabel lblSecH = new JLabel("Account Security & Password");
        lblSecH.setFont(UITheme.FONT_BODY_BOLD);
        lblSecH.setForeground(UITheme.TEXT_INK);
        JLabel lblSecSub = new JLabel("Update your personal login password.");
        lblSecSub.setFont(UITheme.FONT_SMALL);
        lblSecSub.setForeground(UITheme.TEXT_MUTED);
        secText.add(lblSecH);
        secText.add(lblSecSub);
        securityCard.add(secText, BorderLayout.CENTER);

        ModernButton btnChangePass = new ModernButton("Change Password", ModernButton.Style.GHOST, 8);
        btnChangePass.setFont(UITheme.FONT_SMALL_BOLD);
        btnChangePass.setPreferredSize(new Dimension(140, 34));
        btnChangePass.addActionListener(e -> showChangePasswordDialog());
        securityCard.add(btnChangePass, BorderLayout.EAST);
        panel.add(securityCard);
        panel.add(Box.createVerticalStrut(14));

        // Danger Zone: Account Deletion (HCI: Safely isolated in Danger Zone)
        RoundedPanel dangerCard = new RoundedPanel(12, new Color(0xFE, 0xF2, 0xF2), new Color(0xFE, 0xCA, 0xCA));
        dangerCard.setLayout(new BorderLayout(10, 0));
        dangerCard.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        dangerCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel dangerText = new JPanel();
        dangerText.setLayout(new BoxLayout(dangerText, BoxLayout.Y_AXIS));
        dangerText.setOpaque(false);
        JLabel lblDangerH = new JLabel("Danger Zone");
        lblDangerH.setFont(UITheme.FONT_BODY_BOLD);
        lblDangerH.setForeground(new Color(0x99, 0x1B, 0x1B));
        JLabel lblDangerSub = new JLabel("Permanently delete this account from database.");
        lblDangerSub.setFont(UITheme.FONT_SMALL);
        lblDangerSub.setForeground(new Color(0xB9, 0x1C, 0x1C));
        dangerText.add(lblDangerH);
        dangerText.add(lblDangerSub);
        dangerCard.add(dangerText, BorderLayout.CENTER);

        ModernButton btnDel = new ModernButton("Delete Account", ModernButton.Style.DANGER, 8);
        btnDel.setFont(UITheme.FONT_SMALL_BOLD);
        btnDel.setPreferredSize(new Dimension(115, 34));
        btnDel.addActionListener(e -> {
            dlg.dispose();
            performDeleteAccount();
        });
        dangerCard.add(btnDel, BorderLayout.EAST);
        panel.add(dangerCard);

        dlg.add(panel, BorderLayout.CENTER);
        dlg.setVisible(true);
    }

    private void showChangePasswordDialog() {
        if (currentUser == null) return;
        JDialog dlg = new JDialog(this, "Change Password · CampusCare", true);
        dlg.setSize(420, 340);
        dlg.setLocationRelativeTo(this);
        dlg.setResizable(false);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(UITheme.CARD_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JLabel lblH = new JLabel("Change Account Password");
        lblH.setFont(UITheme.FONT_SECTION_TITLE);
        lblH.setForeground(UITheme.TEXT_INK);
        panel.add(lblH);

        JLabel lblSub = new JLabel("Enter current password and choose a new secure password.");
        lblSub.setFont(UITheme.FONT_SMALL);
        lblSub.setForeground(UITheme.TEXT_MUTED);
        panel.add(lblSub);
        panel.add(Box.createVerticalStrut(14));

        panel.add(new JLabel("Current Password:"));
        ModernPasswordField txtOldPass = new ModernPasswordField("••••••••");
        txtOldPass.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        panel.add(txtOldPass);
        panel.add(Box.createVerticalStrut(8));

        panel.add(new JLabel("New Password (min 4 characters):"));
        ModernPasswordField txtNewPass = new ModernPasswordField("••••••••");
        txtNewPass.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        panel.add(txtNewPass);
        panel.add(Box.createVerticalStrut(10));

        JLabel lblError = new JLabel(" ");
        lblError.setForeground(new Color(0xDC, 0x26, 0x26));
        lblError.setFont(UITheme.FONT_SMALL_BOLD);
        panel.add(lblError);
        panel.add(Box.createVerticalStrut(6));

        ModernButton btnSubmit = new ModernButton("Update Password", ModernButton.Style.PRIMARY);
        btnSubmit.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        btnSubmit.addActionListener(e -> {
            String oldPass = new String(txtOldPass.getPassword()).trim();
            String newPass = new String(txtNewPass.getPassword()).trim();
            if (oldPass.isEmpty() || newPass.isEmpty()) {
                lblError.setText("[!] Please fill both password fields.");
                return;
            }
            if (newPass.length() < 4) {
                lblError.setText("[!] New password must be at least 4 characters.");
                return;
            }
            boolean success = authService.changePassword(currentUser.getEmail(), oldPass, newPass);
            if (success) {
                JOptionPane.showMessageDialog(dlg, "Your password has been updated successfully!", "Password Changed", JOptionPane.INFORMATION_MESSAGE);
                dlg.dispose();
            } else {
                lblError.setText("[!] Current password incorrect. Please try again.");
            }
        });
        panel.add(btnSubmit);

        dlg.add(panel, BorderLayout.CENTER);
        dlg.setVisible(true);
    }

    private void addDetailRow(JPanel container, String label, String value) {
        JLabel lblK = new JLabel(label);
        lblK.setFont(UITheme.FONT_SMALL_BOLD);
        lblK.setForeground(UITheme.TEXT_MUTED);
        JLabel lblV = new JLabel(value != null && !value.isEmpty() ? value : "N/A");
        lblV.setFont(UITheme.FONT_SMALL);
        lblV.setForeground(UITheme.TEXT_INK);
        container.add(lblK);
        container.add(lblV);
    }

    private void performDeleteAccount() {
        if (currentUser == null) return;
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to permanently delete your account (" + currentUser.getEmail() + ")?\n" +
                "All your user profile credentials will be removed immediately.\n" +
                "This action cannot be undone.",
                "Confirm Account Deletion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            String email = currentUser.getEmail();
            boolean deleted = authService.deleteAccount(email);
            if (deleted) {
                JOptionPane.showMessageDialog(this,
                        "Your account (" + email + ") has been deleted successfully.",
                        "Account Deleted",
                        JOptionPane.INFORMATION_MESSAGE);
                showLogin();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Failed to delete account. Please try again.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void performLogout() {
        authService.logout();
        showLogin();
    }

    /**
     * Modern sidebar button with active soft-teal background and primary teal text.
     */
    private class NavButton extends JButton {
        private final String cardName;
        private boolean isActive = false;

        public NavButton(String text, String cardName) {
            super(text);
            this.cardName = cardName;

            setFont(UITheme.FONT_BODY_BOLD);
            setHorizontalAlignment(SwingConstants.LEFT);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));

            addActionListener(e -> selectNav(cardName));
        }

        public void setActive(boolean active) {
            this.isActive = active;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            UIUtils.enableAntiAliasing(g2);

            int w = getWidth();
            int h = getHeight();

            if (isActive) {
                g2.setColor(UITheme.SOFT_TEAL);
                g2.fillRoundRect(0, 0, w - 1, h - 1, 10, 10);
                setForeground(UITheme.PRIMARY_TEAL);
            } else {
                setForeground(UITheme.TEXT_MUTED);
            }

            g2.dispose();
            super.paintComponent(g);
        }
    }
}
