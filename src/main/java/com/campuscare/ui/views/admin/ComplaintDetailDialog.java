package com.campuscare.ui.views.admin;

import com.campuscare.model.Complaint;
import com.campuscare.model.ComplaintStatus;
import com.campuscare.service.ComplaintService;
import com.campuscare.service.ImageService;
import com.campuscare.ui.components.ModernButton;
import com.campuscare.ui.components.ModernTextArea;
import com.campuscare.ui.components.ModernTextField;
import com.campuscare.ui.components.RoundedPanel;
import com.campuscare.ui.components.StatusBadge;
import com.campuscare.ui.theme.UITheme;

import javax.swing.*;
import java.awt.*;

/**
 * Interactive Modal Dialog for Administrators & HODs to inspect complaint details,
 * verify photo proof, respect Anonymous Student Protection, update resolution status,
 * and record official administrative notes into the timeline.
 * 
 * Features:
 * - Permanent floating action button bar (Close & Save always visible on screen).
 * - Screen-constrained height (max 520px) so it never gets cut off by the Windows taskbar.
 * - Smooth scrollable center content with clean formatting (no raw HTML tags).
 */
public class ComplaintDetailDialog extends JDialog {
    private final Complaint complaint;
    private final ComplaintService complaintService;
    private final Runnable onUpdatedCallback;

    private JComboBox<ComplaintStatus> cmbStatus;
    private ModernTextField txtDepartment;
    private ModernTextArea txtRemarks;

    public ComplaintDetailDialog(Window owner, Complaint complaint, Runnable onUpdatedCallback) {
        super(owner, "Complaint Resolution & Details: " + complaint.getId(), ModalityType.APPLICATION_MODAL);
        this.complaint = complaint;
        this.complaintService = ComplaintService.getInstance();
        this.onUpdatedCallback = onUpdatedCallback;

        // Ensure dialog fits comfortably on 1366x768 and 1080p laptop screens
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int dialogW = Math.min(740, (int) (screenSize.width * 0.90));
        int dialogH = Math.min(520, (int) (screenSize.height * 0.78));

        setSize(dialogW, dialogH);
        setMinimumSize(new Dimension(540, 420));
        setResizable(true);
        setLocationRelativeTo(owner);

        getContentPane().setLayout(new BorderLayout());
        getContentPane().setBackground(UITheme.CARD_BG);

        buildUI();
    }

    private void buildUI() {
        // CENTER SCROLLABLE CONTENT
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(UITheme.CARD_BG);
        content.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        // 1. Top Header: ID + Status Badge
        JPanel headerRow = new JPanel(new BorderLayout());
        headerRow.setOpaque(false);
        headerRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        JLabel lblId = new JLabel(complaint.getId() + " · " + complaint.getTitle());
        lblId.setFont(UITheme.FONT_SECTION_TITLE);
        lblId.setForeground(UITheme.TEXT_INK);

        StatusBadge badge = new StatusBadge(complaint.getStatus());
        headerRow.add(lblId, BorderLayout.WEST);
        headerRow.add(badge, BorderLayout.EAST);
        content.add(headerRow);
        content.add(Box.createVerticalStrut(12));

        // 2. Anonymous Student Protection Banner (Crucial HCI / Academic constraint)
        if (complaint.isAnonymous()) {
            RoundedPanel anonBanner = new RoundedPanel(12, UITheme.SECURITY_GREEN_BG, new Color(0x86, 0xEF, 0xAC));
            anonBanner.setLayout(new BorderLayout(10, 0));
            anonBanner.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
            anonBanner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));

            JLabel lblAnonAlert = new JLabel("[PROTECTED] ANONYMOUS STUDENT PRIVACY ACTIVE");
            lblAnonAlert.setFont(UITheme.FONT_BODY_BOLD);
            lblAnonAlert.setForeground(new Color(0x14, 0x53, 0x2D));

            JLabel lblAnonSub = new JLabel("Student name & roll number are hidden from Admin/HOD to prevent retaliation.");
            lblAnonSub.setFont(UITheme.FONT_SMALL);
            lblAnonSub.setForeground(new Color(0x16, 0x65, 0x34));

            JPanel anonText = new JPanel();
            anonText.setLayout(new BoxLayout(anonText, BoxLayout.Y_AXIS));
            anonText.setOpaque(false);
            anonText.add(lblAnonAlert);
            anonText.add(lblAnonSub);

            anonBanner.add(anonText, BorderLayout.CENTER);
            content.add(anonBanner);
            content.add(Box.createVerticalStrut(12));
        }

        // 3. Metadata Grid (Category, Location, Submitter, Date)
        RoundedPanel metaPanel = new RoundedPanel(12, UITheme.BG_SURFACE, UITheme.LINE_BORDER);
        metaPanel.setLayout(new GridLayout(2, 2, 14, 6));
        metaPanel.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        metaPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));

        metaPanel.add(new JLabel("<html><b>Category:</b> " + complaint.getCategory().getLabel() + "</html>"));
        metaPanel.add(new JLabel("<html><b>Location:</b> " + complaint.getLocation() + "</html>"));

        String submitterName = complaint.isAnonymous() ? "[Protected] Anonymous Student" :
                (complaint.getSubmitterName() + " (" + complaint.getSubmitterRollNumber() + ")");
        metaPanel.add(new JLabel("<html><b>Submitter:</b> " + submitterName + "</html>"));
        metaPanel.add(new JLabel("<html><b>Reported:</b> " + complaint.getCreatedAt() + " · <b>" + complaint.getUpvotes() + " Affected</b></html>"));

        content.add(metaPanel);
        content.add(Box.createVerticalStrut(12));

        // 4. Description
        JLabel lblDescHead = new JLabel("Full Complaint Description:");
        lblDescHead.setFont(UITheme.FONT_BODY_BOLD);
        content.add(lblDescHead);
        content.add(Box.createVerticalStrut(4));

        RoundedPanel descBox = new RoundedPanel(12, Color.WHITE, UITheme.LINE_BORDER);
        descBox.setLayout(new BorderLayout());
        descBox.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        descBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));

        JTextArea txtDesc = new JTextArea(complaint.getDescription());
        txtDesc.setFont(UITheme.FONT_BODY);
        txtDesc.setEditable(false);
        txtDesc.setLineWrap(true);
        txtDesc.setWrapStyleWord(true);
        txtDesc.setBackground(Color.WHITE);
        descBox.add(txtDesc, BorderLayout.CENTER);
        content.add(descBox);
        content.add(Box.createVerticalStrut(12));

        // 5. Photo Proof Viewer
        JLabel lblProof = new JLabel("Uploaded Evidence / Photo Proof:");
        lblProof.setFont(UITheme.FONT_BODY_BOLD);
        content.add(lblProof);
        content.add(Box.createVerticalStrut(4));

        RoundedPanel photoProofBox = new RoundedPanel(12, UITheme.BG_SURFACE, UITheme.LINE_BORDER);
        photoProofBox.setLayout(new BorderLayout(12, 0));
        photoProofBox.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        photoProofBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));

        JLabel lblThumb = new JLabel();
        lblThumb.setPreferredSize(new Dimension(90, 60));
        lblThumb.setHorizontalAlignment(SwingConstants.CENTER);

        if (complaint.getPhotoPath() != null && !complaint.getPhotoPath().isEmpty()) {
            ImageIcon icon = ImageService.createThumbnail(complaint.getPhotoPath(), 85, 55);
            if (icon != null) {
                lblThumb.setIcon(icon);
            } else {
                lblThumb.setText("Photo attached");
            }
        } else {
            lblThumb.setText("No photo");
        }

        JLabel lblPhotoDetails = new JLabel("<html><b>Attachment:</b> " +
                (complaint.getPhotoPath() != null ? complaint.getPhotoPath() : "None provided by student") +
                "<br><span style='color:#64748B;font-size:11px'>Verified by CampusCare File Storage Engine</span></html>");

        photoProofBox.add(lblThumb, BorderLayout.WEST);
        photoProofBox.add(lblPhotoDetails, BorderLayout.CENTER);

        content.add(photoProofBox);
        content.add(Box.createVerticalStrut(14));

        // 6. Action Form: Update Status, Assigned Department & Admin Remarks
        JLabel lblActionTitle = new JLabel("Update Resolution Status & Remarks:");
        lblActionTitle.setFont(UITheme.FONT_BODY_BOLD);
        lblActionTitle.setForeground(UITheme.PRIMARY_TEAL);
        content.add(lblActionTitle);
        content.add(Box.createVerticalStrut(6));

        JPanel formGrid = new JPanel(new GridLayout(1, 2, 14, 0));
        formGrid.setOpaque(false);
        formGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));

        // Status Changer dropdown
        JPanel statusBox = new JPanel();
        statusBox.setLayout(new BoxLayout(statusBox, BoxLayout.Y_AXIS));
        statusBox.setOpaque(false);
        statusBox.add(new JLabel("Set Status:"));
        statusBox.add(Box.createVerticalStrut(4));
        cmbStatus = new JComboBox<>(ComplaintStatus.values());
        cmbStatus.setSelectedItem(complaint.getStatus());
        cmbStatus.setFont(UITheme.FONT_BODY);
        statusBox.add(cmbStatus);
        formGrid.add(statusBox);

        // Assigned Department
        JPanel deptBox = new JPanel();
        deptBox.setLayout(new BoxLayout(deptBox, BoxLayout.Y_AXIS));
        deptBox.setOpaque(false);
        deptBox.add(new JLabel("Assign Department / Staff:"));
        deptBox.add(Box.createVerticalStrut(4));
        txtDepartment = new ModernTextField("e.g. Block C Facilities Team");
        if (complaint.getAssignedDepartment() != null) {
            txtDepartment.setText(complaint.getAssignedDepartment());
        }
        deptBox.add(txtDepartment);
        formGrid.add(deptBox);

        content.add(formGrid);
        content.add(Box.createVerticalStrut(10));

        // Official Admin Remarks
        JLabel lblRemarks = new JLabel("Official Administration Remarks / Work Order Note:");
        lblRemarks.setFont(UITheme.FONT_BODY_MEDIUM);
        content.add(lblRemarks);
        content.add(Box.createVerticalStrut(4));

        txtRemarks = new ModernTextArea("Enter official note, technician assignment, or resolution details...");
        txtRemarks.setPreferredSize(new Dimension(300, 60));
        txtRemarks.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));

        // Clean raw HTML tags from remarks for plain-text editing
        if (complaint.getAdminRemarks() != null) {
            String cleanRemarks = complaint.getAdminRemarks()
                    .replaceAll("<br\\s*/?>", "\n")
                    .replaceAll("<[^>]+>", "")
                    .trim();
            txtRemarks.setText(cleanRemarks);
        }
        content.add(txtRemarks);
        content.add(Box.createVerticalStrut(10));

        // Add scrollable content to CENTER
        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        getContentPane().add(scroll, BorderLayout.CENTER);

        // PERMANENT FLOATING ACTION BAR AT SOUTH (NEVER CUT OFF OR HIDDEN!)
        JPanel bottomBar = new JPanel(new BorderLayout());
        bottomBar.setBackground(Color.WHITE);
        bottomBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.LINE_BORDER),
                BorderFactory.createEmptyBorder(12, 20, 12, 20)
        ));

        JLabel lblHelp = new JLabel("Status updates immediately notify the student and advance the timeline.");
        lblHelp.setFont(UITheme.FONT_SMALL);
        lblHelp.setForeground(UITheme.TEXT_MUTED);
        bottomBar.add(lblHelp, BorderLayout.WEST);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnRow.setOpaque(false);

        ModernButton btnDelete = new ModernButton("Delete Ticket", ModernButton.Style.DANGER);
        btnDelete.setPreferredSize(new Dimension(120, 38));
        btnDelete.addActionListener(e -> deleteComplaint());

        ModernButton btnClose = new ModernButton("Close", ModernButton.Style.GHOST);
        btnClose.setPreferredSize(new Dimension(90, 38));
        btnClose.addActionListener(e -> dispose());

        ModernButton btnSave = new ModernButton("Save Resolution", ModernButton.Style.PRIMARY);
        btnSave.setPreferredSize(new Dimension(150, 38));
        btnSave.addActionListener(e -> saveResolution());

        btnRow.add(btnDelete);
        btnRow.add(btnClose);
        btnRow.add(btnSave);
        bottomBar.add(btnRow, BorderLayout.EAST);

        getContentPane().add(bottomBar, BorderLayout.SOUTH);
    }

    private void saveResolution() {
        ComplaintStatus newStatus = (ComplaintStatus) cmbStatus.getSelectedItem();
        String dept = txtDepartment.getText().trim();
        String remarks = txtRemarks.getText().trim();

        complaintService.updateStatus(complaint.getId(), newStatus, remarks, dept);

        JOptionPane.showMessageDialog(this,
                "Complaint " + complaint.getId() + " has been updated to '" + newStatus.getLabel() + "'!\n" +
                "Timeline milestone advanced and student notification registered.",
                "Status Updated",
                JOptionPane.INFORMATION_MESSAGE);

        if (onUpdatedCallback != null) {
            onUpdatedCallback.run();
        }
        dispose();
    }

    private void deleteComplaint() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to permanently delete complaint " + complaint.getId() + " (" + complaint.getTitle() + ")?\nThis action cannot be undone.",
                "Confirm Delete Ticket",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            complaintService.deleteComplaint(complaint.getId());
            JOptionPane.showMessageDialog(this, "Complaint " + complaint.getId() + " has been permanently deleted.", "Deleted", JOptionPane.INFORMATION_MESSAGE);
            if (onUpdatedCallback != null) {
                onUpdatedCallback.run();
            }
            dispose();
        }
    }
}
