package com.campuscare.ui.views.student;

import com.campuscare.model.Complaint;
import com.campuscare.model.ComplaintCategory;
import com.campuscare.model.User;
import com.campuscare.service.ComplaintService;
import com.campuscare.ui.components.ModernButton;
import com.campuscare.ui.components.ModernTextField;
import com.campuscare.ui.components.RoundedPanel;
import com.campuscare.ui.components.ScrollablePanel;
import com.campuscare.ui.components.StatusBadge;
import com.campuscare.ui.theme.UITheme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.List;
import java.util.function.Consumer;

/**
 * Modern Public Campus Issues Wall featuring the "+1 Facing Same Issue" Upvote mechanism.
 * 
 * HCI Principles Applied:
 * - F-Shaped Eye Scanning Pattern: Upvote widget on Left (WEST), Content in Center, Actions on Right (EAST).
 * - Fixed Proportions: No content blow-outs or horizontal scrolling bugs.
 * - Visual Feedback: Active teal state for upvoted items.
 */
public class CampusIssuesView extends JPanel {
    private User user;
    private final ComplaintService complaintService;
    private final Consumer<Complaint> onSelectComplaint;

    private ModernTextField txtSearch;
    private JComboBox<String> cmbCategory;
    private JPanel listPanel;

    public CampusIssuesView(User user, Consumer<Complaint> onSelectComplaint) {
        this.user = user;
        this.complaintService = ComplaintService.getInstance();
        this.onSelectComplaint = onSelectComplaint;

        setBackground(UITheme.BG_SURFACE);
        setLayout(new BorderLayout());

        buildUI();
        refreshIssues();
    }

    private void buildUI() {
        ScrollablePanel container = new ScrollablePanel();
        container.setLayout(new BoxLayout(container, BoxLayout.Y_AXIS));
        container.setBackground(UITheme.BG_SURFACE);
        container.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 1. Header Row
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setMaximumSize(new Dimension(Integer.MAX_VALUE, 65));
        header.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblTitle = new JLabel("Campus Issues Wall");
        lblTitle.setFont(UITheme.FONT_DISPLAY_LARGE);
        lblTitle.setForeground(UITheme.TEXT_INK);

        JLabel lblSub = new JLabel("Upvote campus problems affecting you to raise resolution priority with Administration.");
        lblSub.setFont(UITheme.FONT_BODY_MEDIUM);
        lblSub.setForeground(UITheme.TEXT_MUTED);

        JPanel titles = new JPanel();
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.setOpaque(false);
        titles.add(lblTitle);
        titles.add(Box.createVerticalStrut(3));
        titles.add(lblSub);
        header.add(titles, BorderLayout.WEST);

        container.add(header);
        container.add(Box.createVerticalStrut(18));

        // 2. Filter Bar
        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filterBar.setOpaque(false);
        filterBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        filterBar.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtSearch = new ModernTextField("Search issues by title, lab, room, or ID...", 10);
        txtSearch.setPreferredSize(new Dimension(320, 38));
        txtSearch.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                refreshIssues();
            }
        });

        String[] catOptions = new String[ComplaintCategory.values().length + 1];
        catOptions[0] = "All Categories";
        for (int i = 0; i < ComplaintCategory.values().length; i++) {
            catOptions[i + 1] = ComplaintCategory.values()[i].getLabel();
        }
        cmbCategory = new JComboBox<>(catOptions);
        cmbCategory.setFont(UITheme.FONT_BODY);
        cmbCategory.setPreferredSize(new Dimension(180, 38));
        cmbCategory.addActionListener(e -> refreshIssues());

        filterBar.add(txtSearch);
        filterBar.add(cmbCategory);

        container.add(filterBar);
        container.add(Box.createVerticalStrut(16));

        // 3. Issues List Container
        listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setOpaque(false);
        listPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        container.add(listPanel);

        JScrollPane scrollPane = new JScrollPane(container);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(14);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);

        add(scrollPane, BorderLayout.CENTER);
    }

    public void setUser(User user) {
        this.user = user;
        refreshIssues();
    }

    public void refreshIssues() {
        String query = txtSearch.getText().trim();
        String selectedCatStr = (String) cmbCategory.getSelectedItem();
        ComplaintCategory cat = null;
        if (selectedCatStr != null && !selectedCatStr.equals("All Categories")) {
            cat = ComplaintCategory.fromString(selectedCatStr);
        }

        List<Complaint> filtered = complaintService.filterComplaints(query, cat, null);

        listPanel.removeAll();
        if (filtered.isEmpty()) {
            JPanel emptyBox = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 20));
            emptyBox.setOpaque(false);
            JLabel lblEmpty = new JLabel("No campus issues found matching your filters.");
            lblEmpty.setFont(UITheme.FONT_BODY);
            lblEmpty.setForeground(UITheme.TEXT_MUTED);
            emptyBox.add(lblEmpty);
            listPanel.add(emptyBox);
        } else {
            for (Complaint c : filtered) {
                listPanel.add(createIssueCard(c));
                listPanel.add(Box.createVerticalStrut(12));
            }
        }

        listPanel.revalidate();
        listPanel.repaint();
    }

    private JPanel createIssueCard(Complaint complaint) {
        boolean hasVoted = user != null && complaint.hasUpvoted(user.getEmail());

        RoundedPanel card = new RoundedPanel(16, UITheme.CARD_BG, UITheme.LINE_BORDER);
        card.setLayout(new BorderLayout(16, 0));
        card.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        // ==========================================
        // 1. LEFT COLUMN: Modern Upvote Pill (HCI: Left-aligned, never cut off!)
        // ==========================================
        RoundedPanel voteBox = new RoundedPanel(12,
                hasVoted ? UITheme.SOFT_TEAL : new Color(0xF8, 0xFA, 0xFC),
                hasVoted ? UITheme.PRIMARY_TEAL : UITheme.LINE_BORDER);
        voteBox.setPreferredSize(new Dimension(85, 100));
        voteBox.setLayout(new BoxLayout(voteBox, BoxLayout.Y_AXIS));
        voteBox.setBorder(BorderFactory.createEmptyBorder(8, 4, 8, 4));

        JLabel lblArrow = new JLabel("▲");
        lblArrow.setFont(new Font(UITheme.FONT_FAMILY, Font.BOLD, 12));
        lblArrow.setForeground(hasVoted ? UITheme.PRIMARY_TEAL : UITheme.TEXT_MUTED);
        lblArrow.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblVotes = new JLabel(String.valueOf(complaint.getUpvotes()));
        lblVotes.setFont(new Font(UITheme.FONT_FAMILY, Font.BOLD, 18));
        lblVotes.setForeground(hasVoted ? UITheme.PRIMARY_TEAL : UITheme.TEXT_INK);
        lblVotes.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblAffected = new JLabel("Affected");
        lblAffected.setFont(new Font(UITheme.FONT_FAMILY, Font.PLAIN, 10));
        lblAffected.setForeground(UITheme.TEXT_MUTED);
        lblAffected.setAlignmentX(Component.CENTER_ALIGNMENT);

        ModernButton btnVote = new ModernButton(hasVoted ? "Voted" : "+1 Me",
                hasVoted ? ModernButton.Style.PRIMARY : ModernButton.Style.GHOST, 6);
        btnVote.setFont(new Font(UITheme.FONT_FAMILY, Font.BOLD, 11));
        btnVote.setPreferredSize(new Dimension(72, 26));
        btnVote.setMaximumSize(new Dimension(72, 26));
        btnVote.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnVote.addActionListener(e -> {
            if (user != null) {
                complaintService.toggleUpvote(complaint.getId(), user.getEmail());
                refreshIssues();
            } else {
                JOptionPane.showMessageDialog(this, "Please sign in to upvote issues.", "Login Required", JOptionPane.INFORMATION_MESSAGE);
            }
        });

        voteBox.add(lblArrow);
        voteBox.add(lblVotes);
        voteBox.add(lblAffected);
        voteBox.add(Box.createVerticalStrut(4));
        voteBox.add(btnVote);
        card.add(voteBox, BorderLayout.WEST);

        // ==========================================
        // 2. CENTER COLUMN: Left-Aligned Issue Details (Zero Indentation Drift!)
        // ==========================================
        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setOpaque(false);

        // Header Line: ID + Category + Location + Status Pill
        JPanel topRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        topRow.setOpaque(false);
        topRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        topRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));

        JLabel lblId = new JLabel(complaint.getId());
        lblId.setFont(UITheme.FONT_BODY_BOLD);
        lblId.setForeground(UITheme.PRIMARY_TEAL);

        JLabel lblDot = new JLabel("·");
        lblDot.setForeground(UITheme.TEXT_LIGHT);

        JLabel lblLoc = new JLabel(complaint.getCategory().getLabel() + " · " + complaint.getLocation());
        lblLoc.setFont(UITheme.FONT_BODY_MEDIUM);
        lblLoc.setForeground(UITheme.TEXT_MUTED);

        topRow.add(lblId);
        topRow.add(lblDot);
        topRow.add(lblLoc);
        topRow.add(new StatusBadge(complaint.getStatus()));
        center.add(topRow);
        center.add(Box.createVerticalStrut(3));

        // Title
        JLabel lblTitle = new JLabel(complaint.getTitle());
        lblTitle.setFont(UITheme.FONT_CARD_TITLE);
        lblTitle.setForeground(UITheme.TEXT_INK);
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        center.add(lblTitle);
        center.add(Box.createVerticalStrut(2));

        // Description (Strictly constrained HTML paragraph so it never blows out width!)
        String desc = complaint.getDescription();
        if (desc.length() > 140) desc = desc.substring(0, 137) + "...";
        JLabel lblDesc = new JLabel("<html><body style='width: 360px;'><p style='color: #64748B; font-family: Segoe UI, sans-serif; font-size: 11px; margin: 0; line-height: 1.3;'>" + desc + "</p></body></html>");
        lblDesc.setAlignmentX(Component.LEFT_ALIGNMENT);
        center.add(lblDesc);
        center.add(Box.createVerticalStrut(4));

        // Submitter Meta
        String submitterDisplay = complaint.getDisplaySubmitter(user);
        JLabel lblMeta = new JLabel("Reported by " + submitterDisplay + " · " + complaint.getCreatedAt());
        lblMeta.setFont(UITheme.FONT_SMALL);
        lblMeta.setForeground(UITheme.TEXT_LIGHT);
        lblMeta.setAlignmentX(Component.LEFT_ALIGNMENT);
        center.add(lblMeta);

        card.add(center, BorderLayout.CENTER);

        // ==========================================
        // 3. RIGHT COLUMN: Action Buttons
        // ==========================================
        JPanel rightBox = new JPanel();
        rightBox.setLayout(new BoxLayout(rightBox, BoxLayout.Y_AXIS));
        rightBox.setOpaque(false);
        rightBox.setPreferredSize(new Dimension(130, 80));
        rightBox.setAlignmentX(Component.CENTER_ALIGNMENT);

        ModernButton btnTrack = new ModernButton("Track Issue →", ModernButton.Style.GHOST, 8);
        btnTrack.setFont(UITheme.FONT_SMALL_BOLD);
        btnTrack.setPreferredSize(new Dimension(125, 32));
        btnTrack.setMaximumSize(new Dimension(125, 32));
        btnTrack.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnTrack.addActionListener(e -> {
            if (onSelectComplaint != null) {
                onSelectComplaint.accept(complaint);
            }
        });
        rightBox.add(btnTrack);

        if (user != null && user.isAdmin()) {
            ModernButton btnDel = new ModernButton("Delete", ModernButton.Style.DANGER, 8);
            btnDel.setFont(UITheme.FONT_SMALL_BOLD);
            btnDel.setPreferredSize(new Dimension(125, 28));
            btnDel.setMaximumSize(new Dimension(125, 28));
            btnDel.setAlignmentX(Component.CENTER_ALIGNMENT);
            btnDel.addActionListener(e -> {
                int confirm = JOptionPane.showConfirmDialog(this,
                        "Are you sure you want to delete post " + complaint.getId() + " (" + complaint.getTitle() + ")?",
                        "Confirm Delete",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE);
                if (confirm == JOptionPane.YES_OPTION) {
                    complaintService.deleteComplaint(complaint.getId());
                    refreshIssues();
                }
            });
            rightBox.add(Box.createVerticalStrut(6));
            rightBox.add(btnDel);
        }

        card.add(rightBox, BorderLayout.EAST);

        return card;
    }
}
