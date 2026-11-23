package com.campuscare.ui.views.student;

import com.campuscare.model.Complaint;
import com.campuscare.model.User;
import com.campuscare.service.ComplaintService;
import com.campuscare.service.ImageService;
import com.campuscare.ui.components.*;
import com.campuscare.ui.theme.UITheme;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Modern Status Tracking View displaying the visual 4-step resolution timeline,
 * Admin remarks, technician assignments, photo proof viewer, and follow-up updates.
 */
public class TrackStatusView extends JPanel {
    private User user;
    private final ComplaintService complaintService;
    private Complaint selectedComplaint;

    private JComboBox<String> cmbComplaintSelector;
    private JLabel lblTitle;
    private JLabel lblMeta;
    private StatusBadge statusBadge;
    private TimelineView timelineView;
    private JLabel lblAdminNote;
    private JLabel lblPhotoProof;
    private ModernTextArea txtNewComment;

    public TrackStatusView(User user, Complaint initialComplaint) {
        this.user = user;
        this.complaintService = ComplaintService.getInstance();
        this.selectedComplaint = initialComplaint != null ? initialComplaint : getFirstAvailableComplaint();

        setBackground(UITheme.BG_SURFACE);
        setLayout(new BorderLayout());

        buildUI();
        loadComplaintData();
    }

    private Complaint getFirstAvailableComplaint() {
        List<Complaint> list = complaintService.getComplaintsForUser(user);
        if (!list.isEmpty()) return list.get(0);
        List<Complaint> all = complaintService.getAllComplaints();
        return !all.isEmpty() ? all.get(0) : null;
    }

    private void buildUI() {
        ScrollablePanel container = new ScrollablePanel();
        container.setLayout(new BoxLayout(container, BoxLayout.Y_AXIS));
        container.setBackground(UITheme.BG_SURFACE);
        container.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        // 1. Top Header with Selector Dropdown
        JPanel headerRow = new JPanel(new BorderLayout(14, 0));
        headerRow.setOpaque(false);
        headerRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));

        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setOpaque(false);

        JLabel lblH = new JLabel("Track Status Timeline");
        lblH.setFont(UITheme.FONT_DISPLAY_LARGE);
        lblH.setForeground(UITheme.TEXT_INK);

        JLabel lblSub = new JLabel("Live 4-step progress updates from campus administration.");
        lblSub.setFont(UITheme.FONT_BODY_MEDIUM);
        lblSub.setForeground(UITheme.TEXT_MUTED);

        titlePanel.add(lblH);
        titlePanel.add(Box.createVerticalStrut(2));
        titlePanel.add(lblSub);
        headerRow.add(titlePanel, BorderLayout.WEST);

        // Complaint selector dropdown
        List<Complaint> allComplaints = complaintService.getAllComplaints();
        String[] options = new String[allComplaints.size()];
        for (int i = 0; i < allComplaints.size(); i++) {
            Complaint c = allComplaints.get(i);
            options[i] = c.getId() + " - " + c.getTitle();
        }
        cmbComplaintSelector = new JComboBox<>(options);
        cmbComplaintSelector.setFont(UITheme.FONT_BODY);
        cmbComplaintSelector.setPreferredSize(new Dimension(240, 36));
        cmbComplaintSelector.addActionListener(e -> {
            int idx = cmbComplaintSelector.getSelectedIndex();
            if (idx >= 0 && idx < allComplaints.size()) {
                selectComplaint(allComplaints.get(idx));
            }
        });
        headerRow.add(cmbComplaintSelector, BorderLayout.EAST);

        container.add(headerRow);
        container.add(Box.createVerticalStrut(18));

        // 2. Active Complaint Header Card
        RoundedPanel infoCard = new RoundedPanel(18, UITheme.CARD_BG, UITheme.LINE_BORDER);
        infoCard.setLayout(new BorderLayout(16, 0));
        infoCard.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));
        infoCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));

        JPanel infoText = new JPanel();
        infoText.setLayout(new BoxLayout(infoText, BoxLayout.Y_AXIS));
        infoText.setOpaque(false);

        lblTitle = new JLabel("Water cooler not working");
        lblTitle.setFont(UITheme.FONT_SECTION_TITLE);
        lblTitle.setForeground(UITheme.TEXT_INK);

        lblMeta = new JLabel("Facilities · Block C, 2nd floor · Reported by Ali Khan");
        lblMeta.setFont(UITheme.FONT_BODY_MEDIUM);
        lblMeta.setForeground(UITheme.TEXT_MUTED);

        infoText.add(lblTitle);
        infoText.add(Box.createVerticalStrut(4));
        infoText.add(lblMeta);

        statusBadge = new StatusBadge(selectedComplaint != null ? selectedComplaint.getStatus() : null);

        JPanel eastActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        eastActions.setOpaque(false);

        ModernButton btnDeleteComplaint = new ModernButton("Delete", ModernButton.Style.DANGER, 6);
        btnDeleteComplaint.setFont(UITheme.FONT_SMALL_BOLD);
        btnDeleteComplaint.setPreferredSize(new Dimension(80, 32));
        btnDeleteComplaint.addActionListener(e -> deleteCurrentComplaint());

        eastActions.add(statusBadge);
        eastActions.add(btnDeleteComplaint);

        infoCard.add(infoText, BorderLayout.CENTER);
        infoCard.add(eastActions, BorderLayout.EAST);

        container.add(infoCard);
        container.add(Box.createVerticalStrut(20));

        // 3. Two-Column Grid: Timeline on Left (1.2fr), Admin Notes & Photo Proof on Right (1fr)
        JPanel gridPanel = new JPanel(new GridLayout(1, 2, 20, 0));
        gridPanel.setOpaque(false);
        gridPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 500));

        // LEFT COLUMN: Visual Timeline Card
        RoundedPanel timelineCard = new RoundedPanel(18, UITheme.CARD_BG, UITheme.LINE_BORDER);
        timelineCard.setLayout(new BorderLayout());
        timelineCard.setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));

        JLabel lblProgTitle = new JLabel("Resolution Progress");
        lblProgTitle.setFont(UITheme.FONT_SECTION_TITLE);
        lblProgTitle.setForeground(UITheme.TEXT_INK);
        timelineCard.add(lblProgTitle, BorderLayout.NORTH);

        timelineView = new TimelineView(selectedComplaint != null ? selectedComplaint.getTimeline() : null);
        JPanel timelineWrapper = new JPanel(new BorderLayout());
        timelineWrapper.setOpaque(false);
        timelineWrapper.setBorder(BorderFactory.createEmptyBorder(16, 0, 0, 0));
        timelineWrapper.add(timelineView, BorderLayout.NORTH);
        timelineCard.add(timelineWrapper, BorderLayout.CENTER);

        // RIGHT COLUMN: Updates, Admin Remarks & Photo Proof
        JPanel rightCol = new JPanel();
        rightCol.setLayout(new BoxLayout(rightCol, BoxLayout.Y_AXIS));
        rightCol.setOpaque(false);

        // Admin Remarks Card
        RoundedPanel remarksCard = new RoundedPanel(16, UITheme.CARD_BG, UITheme.LINE_BORDER);
        remarksCard.setLayout(new BoxLayout(remarksCard, BoxLayout.Y_AXIS));
        remarksCard.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        remarksCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblRemHeader = new JLabel("Official Administration Remarks");
        lblRemHeader.setFont(UITheme.FONT_BODY_BOLD);
        lblRemHeader.setForeground(UITheme.TEXT_INK);
        remarksCard.add(lblRemHeader);
        remarksCard.add(Box.createVerticalStrut(6));

        lblAdminNote = new JLabel("<html><body style='width:250px;'><p style='color:#0B1220;line-height:1.4;margin:0;'>Technician will replace the filter by Thursday.</p></body></html>");
        lblAdminNote.setFont(UITheme.FONT_BODY);
        remarksCard.add(lblAdminNote);
        rightCol.add(remarksCard);

        rightCol.add(Box.createVerticalStrut(14));

        // Photo Proof Preview Card
        RoundedPanel photoCard = new RoundedPanel(16, UITheme.CARD_BG, UITheme.LINE_BORDER);
        photoCard.setLayout(new BorderLayout(12, 8));
        photoCard.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        photoCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblPhotoHeader = new JLabel("Evidence Photo Proof");
        lblPhotoHeader.setFont(UITheme.FONT_BODY_BOLD);
        lblPhotoHeader.setForeground(UITheme.TEXT_INK);
        photoCard.add(lblPhotoHeader, BorderLayout.NORTH);

        lblPhotoProof = new JLabel();
        lblPhotoProof.setHorizontalAlignment(SwingConstants.CENTER);
        lblPhotoProof.setPreferredSize(new Dimension(160, 110));
        lblPhotoProof.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        photoCard.add(lblPhotoProof, BorderLayout.CENTER);

        ModernButton btnViewFull = new ModernButton("View Full Photo", ModernButton.Style.GHOST, 8);
        btnViewFull.setFont(UITheme.FONT_SMALL_BOLD);
        btnViewFull.addActionListener(e -> showFullPhotoDialog());
        photoCard.add(btnViewFull, BorderLayout.SOUTH);

        rightCol.add(photoCard);
        rightCol.add(Box.createVerticalStrut(14));

        // Add follow-up comment section
        RoundedPanel commentBox = new RoundedPanel(16, UITheme.CARD_BG, UITheme.LINE_BORDER);
        commentBox.setLayout(new BoxLayout(commentBox, BoxLayout.Y_AXIS));
        commentBox.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        commentBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblCommentPrompt = new JLabel("Post Follow-up Note / Inquiry");
        lblCommentPrompt.setFont(UITheme.FONT_BODY_BOLD);
        lblCommentPrompt.setForeground(UITheme.TEXT_INK);
        commentBox.add(lblCommentPrompt);
        commentBox.add(Box.createVerticalStrut(6));

        txtNewComment = new ModernTextArea("Write an update, question, or verification note...");
        txtNewComment.setPreferredSize(new Dimension(240, 60));
        txtNewComment.setMaximumSize(new Dimension(Integer.MAX_VALUE, 65));
        commentBox.add(txtNewComment);
        commentBox.add(Box.createVerticalStrut(8));

        ModernButton btnPost = new ModernButton("Post Note", ModernButton.Style.PRIMARY, 8);
        btnPost.setFont(UITheme.FONT_SMALL_BOLD);
        btnPost.setAlignmentX(Component.RIGHT_ALIGNMENT);
        btnPost.addActionListener(e -> postComment());
        commentBox.add(btnPost);

        rightCol.add(commentBox);

        gridPanel.add(timelineCard);
        gridPanel.add(rightCol);

        container.add(gridPanel);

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
        this.selectedComplaint = getFirstAvailableComplaint();
        loadComplaintData();
    }

    public void selectComplaint(Complaint complaint) {
        this.selectedComplaint = complaint;
        loadComplaintData();
    }

    private void loadComplaintData() {
        if (selectedComplaint == null) return;

        lblTitle.setText(selectedComplaint.getId() + " · " + selectedComplaint.getTitle());

        String submitterDisplay = selectedComplaint.getDisplaySubmitter(user);
        String meta = selectedComplaint.getCategory().getLabel() + " · " +
                selectedComplaint.getLocation() + " · Reported by " + submitterDisplay +
                " (" + selectedComplaint.getCreatedAt() + ")";
        lblMeta.setText(meta);

        statusBadge.setStatus(selectedComplaint.getStatus());
        timelineView.setEvents(selectedComplaint.getTimeline());

        String remarks = selectedComplaint.getAdminRemarks();
        if (remarks == null || remarks.trim().isEmpty()) {
            remarks = "No administrative remarks recorded yet. Assigned department: " +
                    (selectedComplaint.getAssignedDepartment() != null ? selectedComplaint.getAssignedDepartment() : "General Maintenance");
        }
        lblAdminNote.setText("<html><body style='width:250px;'><p style='color:#0B1220;line-height:1.4;margin:0;'>" + remarks + "</p></body></html>");

        // Photo thumbnail
        if (selectedComplaint.getPhotoPath() != null && !selectedComplaint.getPhotoPath().isEmpty()) {
            ImageIcon icon = ImageService.createThumbnail(selectedComplaint.getPhotoPath(), 260, 100);
            if (icon != null) {
                lblPhotoProof.setIcon(icon);
                lblPhotoProof.setText("");
            } else {
                lblPhotoProof.setIcon(null);
                lblPhotoProof.setText("<html><span style='color:#64748B'>Photo attached: " + selectedComplaint.getPhotoPath() + "</span></html>");
            }
        } else {
            lblPhotoProof.setIcon(null);
            lblPhotoProof.setText("<html><span style='color:#64748B'>No photo proof attached.</span></html>");
        }
    }

    private void showFullPhotoDialog() {
        if (selectedComplaint == null || selectedComplaint.getPhotoPath() == null || selectedComplaint.getPhotoPath().isEmpty()) {
            JOptionPane.showMessageDialog(this, "No photo proof attached to this complaint.", "No Photo", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Photo Proof: " + selectedComplaint.getId(), true);
        dlg.setLayout(new BorderLayout());
        dlg.setSize(680, 520);
        dlg.setLocationRelativeTo(this);

        ImageIcon fullIcon = ImageService.createThumbnail(selectedComplaint.getPhotoPath(), 640, 440);
        JLabel imgLabel = new JLabel(fullIcon);
        imgLabel.setHorizontalAlignment(SwingConstants.CENTER);

        dlg.add(new JScrollPane(imgLabel), BorderLayout.CENTER);
        dlg.setVisible(true);
    }

    private void postComment() {
        String comment = txtNewComment.getText().trim();
        if (comment.isEmpty()) return;

        String currentRemarks = selectedComplaint.getAdminRemarks();
        String actorName = (user != null) ? user.getName() : "Campus Member";
        String updatedRemarks = (currentRemarks != null && !currentRemarks.isEmpty() ? currentRemarks + "<br><br>" : "") +
                "<b>" + actorName + " (" + user.getRole().getDisplayName() + "):</b> " + comment;

        complaintService.updateStatus(selectedComplaint.getId(), selectedComplaint.getStatus(), updatedRemarks, selectedComplaint.getAssignedDepartment());
        txtNewComment.setText("");
        loadComplaintData();
    }

    private void deleteCurrentComplaint() {
        if (selectedComplaint == null) return;
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete complaint " + selectedComplaint.getId() + " (" + selectedComplaint.getTitle() + ")?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            complaintService.deleteComplaint(selectedComplaint.getId());
            JOptionPane.showMessageDialog(this, "Complaint " + selectedComplaint.getId() + " has been deleted.", "Deleted", JOptionPane.INFORMATION_MESSAGE);
            selectedComplaint = getFirstAvailableComplaint();
            loadComplaintData();
        }
    }
}
