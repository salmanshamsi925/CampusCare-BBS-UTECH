package com.campuscare.ui.views.student;

import com.campuscare.model.Complaint;
import com.campuscare.model.ComplaintStatus;
import com.campuscare.model.User;
import com.campuscare.service.ComplaintService;
import com.campuscare.ui.components.ModernButton;
import com.campuscare.ui.components.ProgressBarCard;
import com.campuscare.ui.components.RoundedPanel;
import com.campuscare.ui.components.ScrollablePanel;
import com.campuscare.ui.components.StatCard;
import com.campuscare.ui.theme.UITheme;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.function.Consumer;

/**
 * Modern Dashboard view for Students and Teachers.
 * Displays greeting, personal KPI statistics (Open, In Progress, Resolved),
 * and an interactive list of recent complaints with live progress bars.
 */
public class StudentHomeView extends JPanel {
    private User user;
    private final ComplaintService complaintService;
    private final Runnable onNavigateToSubmit;
    private final Consumer<Complaint> onNavigateToTrack;

    private JLabel lblInit;
    private JLabel lblGreeting;
    private JLabel lblRoleDept;
    private StatCard statOpen;
    private StatCard statProgress;
    private StatCard statResolved;
    private JPanel cardsContainer;

    public StudentHomeView(User user, Runnable onNavigateToSubmit, Consumer<Complaint> onNavigateToTrack) {
        this.user = user;
        this.complaintService = ComplaintService.getInstance();
        this.onNavigateToSubmit = onNavigateToSubmit;
        this.onNavigateToTrack = onNavigateToTrack;

        setBackground(UITheme.BG_SURFACE);
        setLayout(new BorderLayout());

        buildUI();
        refreshData();
    }

    private void buildUI() {
        ScrollablePanel mainContent = new ScrollablePanel();
        mainContent.setLayout(new BoxLayout(mainContent, BoxLayout.Y_AXIS));
        mainContent.setBackground(UITheme.BG_SURFACE);
        mainContent.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 1. Top Header Row: User Avatar, Name, Department & "+ New Complaint" button
        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);
        topRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));

        JPanel userProfilePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        userProfilePanel.setOpaque(false);

        // Circular Avatar
        RoundedPanel avatar = new RoundedPanel(999, UITheme.SOFT_TEAL, UITheme.SOFT_TEAL);
        avatar.setPreferredSize(new Dimension(46, 46));
        avatar.setLayout(new GridBagLayout());
        String initial = (user != null && user.getName() != null && !user.getName().isEmpty())
                ? user.getName().substring(0, 1).toUpperCase() : "U";
        lblInit = new JLabel(initial);
        lblInit.setFont(new Font(UITheme.FONT_FAMILY, Font.BOLD, 18));
        lblInit.setForeground(UITheme.PRIMARY_TEAL);
        avatar.add(lblInit);
        userProfilePanel.add(avatar);

        // Greeting & Department
        JPanel greetingPanel = new JPanel();
        greetingPanel.setLayout(new BoxLayout(greetingPanel, BoxLayout.Y_AXIS));
        greetingPanel.setOpaque(false);

        lblGreeting = new JLabel("Welcome, " + (user != null ? user.getName() : "Campus Member"));
        lblGreeting.setFont(UITheme.FONT_SECTION_TITLE);
        lblGreeting.setForeground(UITheme.TEXT_INK);

        String roleDept = (user != null ? user.getRole().getDisplayName() : "Student") + " · " +
                (user != null && user.getDepartment() != null ? user.getDepartment() : "BBS-UTECH");
        lblRoleDept = new JLabel(roleDept);
        lblRoleDept.setFont(UITheme.FONT_SMALL);
        lblRoleDept.setForeground(UITheme.TEXT_MUTED);

        greetingPanel.add(lblGreeting);
        greetingPanel.add(Box.createVerticalStrut(2));
        greetingPanel.add(lblRoleDept);
        userProfilePanel.add(greetingPanel);

        topRow.add(userProfilePanel, BorderLayout.WEST);

        // Quick "+ Submit Complaint" button
        ModernButton btnNew = new ModernButton("+ Submit New Complaint", ModernButton.Style.PRIMARY);
        btnNew.setFont(UITheme.FONT_BODY_BOLD);
        btnNew.addActionListener(e -> {
            if (onNavigateToSubmit != null) onNavigateToSubmit.run();
        });
        topRow.add(btnNew, BorderLayout.EAST);

        mainContent.add(topRow);
        mainContent.add(Box.createVerticalStrut(24));

        // 2. Personal KPI Stat Cards (3 Columns: Open, In Progress, Resolved)
        JPanel statsGrid = new JPanel(new GridLayout(1, 3, 14, 0));
        statsGrid.setOpaque(false);
        statsGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));

        statOpen = new StatCard("Submitted & Open", "0", "Awaiting initial review");
        statProgress = new StatCard("In Progress", "0", "Technician assigned");
        statResolved = new StatCard("Resolved", "0", "Successfully fixed");

        statsGrid.add(statOpen);
        statsGrid.add(statProgress);
        statsGrid.add(statResolved);

        mainContent.add(statsGrid);
        mainContent.add(Box.createVerticalStrut(28));

        // 3. Section Title Row
        JPanel sectionTitleRow = new JPanel(new BorderLayout());
        sectionTitleRow.setOpaque(false);
        sectionTitleRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));

        JLabel lblSecTitle = new JLabel("My Recent Complaints");
        lblSecTitle.setFont(UITheme.FONT_SECTION_TITLE);
        lblSecTitle.setForeground(UITheme.TEXT_INK);

        JLabel lblHint = new JLabel("Click any complaint to track live resolution timeline");
        lblHint.setFont(UITheme.FONT_SMALL);
        lblHint.setForeground(UITheme.TEXT_MUTED);

        sectionTitleRow.add(lblSecTitle, BorderLayout.WEST);
        sectionTitleRow.add(lblHint, BorderLayout.EAST);

        mainContent.add(sectionTitleRow);
        mainContent.add(Box.createVerticalStrut(14));

        // 4. Cards Container (Scrollable)
        cardsContainer = new JPanel();
        cardsContainer.setLayout(new BoxLayout(cardsContainer, BoxLayout.Y_AXIS));
        cardsContainer.setOpaque(false);

        mainContent.add(cardsContainer);

        JScrollPane scrollPane = new JScrollPane(mainContent);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(14);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);

        add(scrollPane, BorderLayout.CENTER);
    }

    public void setUser(User user) {
        this.user = user;
        if (lblInit != null) {
            String initial = (user != null && user.getName() != null && !user.getName().isEmpty())
                    ? user.getName().substring(0, 1).toUpperCase() : "U";
            lblInit.setText(initial);
        }
        if (lblGreeting != null) {
            lblGreeting.setText("Welcome, " + (user != null ? user.getName() : "Campus Member"));
        }
        if (lblRoleDept != null) {
            String roleDept = (user != null ? user.getRole().getDisplayName() : "Student") + " · " +
                    (user != null && user.getDepartment() != null ? user.getDepartment() : "BBS-UTECH");
            lblRoleDept.setText(roleDept);
        }
        refreshData();
    }

    public void refreshData() {
        List<Complaint> myComplaints = complaintService.getComplaintsForUser(user);

        // If user hasn't submitted complaints yet, also show some public complaints so it never looks blank
        if (myComplaints.isEmpty()) {
            myComplaints = complaintService.getAllComplaints();
        }

        int countOpen = 0;
        int countProg = 0;
        int countDone = 0;

        for (Complaint c : myComplaints) {
            if (c.getStatus() == ComplaintStatus.SUBMITTED) countOpen++;
            else if (c.getStatus() == ComplaintStatus.IN_PROGRESS) countProg++;
            else if (c.getStatus() == ComplaintStatus.RESOLVED) countDone++;
        }

        statOpen.setValue(String.valueOf(countOpen));
        statProgress.setValue(String.valueOf(countProg));
        statResolved.setValue(String.valueOf(countDone));

        cardsContainer.removeAll();
        for (Complaint c : myComplaints) {
            ProgressBarCard card = new ProgressBarCard(c, user, clickedComplaint -> {
                if (onNavigateToTrack != null) {
                    onNavigateToTrack.accept(clickedComplaint);
                }
            });
            card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 140));
            cardsContainer.add(card);
            cardsContainer.add(Box.createVerticalStrut(12));
        }

        cardsContainer.revalidate();
        cardsContainer.repaint();
    }
}
