package com.campuscare.ui.views.student;

import com.campuscare.model.Complaint;
import com.campuscare.model.ComplaintCategory;
import com.campuscare.model.User;
import com.campuscare.service.ComplaintService;
import com.campuscare.service.ImageService;
import com.campuscare.ui.components.*;
import com.campuscare.ui.theme.UITheme;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.util.function.Consumer;

/**
 * Modern Complaint Submission View.
 * Implements a balanced 2-column professional desktop layout:
 * - Left Column: Category chips, Location, Title, Details, and Anonymous Security Toggle.
 * - Right Column: Large photo upload & live preview dropzone, Student Privacy SLA card, and Action buttons.
 */
public class SubmitComplaintView extends JPanel {
    private User user;
    private final ComplaintService complaintService;
    private final Consumer<Complaint> onComplaintSubmitted;
    private final Runnable onCancel;

    private CategoryChipGroup categoryChips;
    private JComboBox<String> cmbLocation;
    private ModernTextField txtTitle;
    private ModernTextArea txtDescription;
    private AnonymousToggleSwitch anonymousToggle;

    // Photo upload state
    private File selectedPhotoFile = null;
    private JLabel lblPhotoPreview;
    private JLabel lblPhotoInfo;
    private ModernButton btnChoosePhoto;
    private ModernButton btnRemovePhoto;

    public SubmitComplaintView(User user, Consumer<Complaint> onComplaintSubmitted, Runnable onCancel) {
        this.user = user;
        this.complaintService = ComplaintService.getInstance();
        this.onComplaintSubmitted = onComplaintSubmitted;
        this.onCancel = onCancel;

        setBackground(UITheme.BG_SURFACE);
        setLayout(new BorderLayout());

        buildUI();
    }

    private void buildUI() {
        ScrollablePanel container = new ScrollablePanel();
        container.setLayout(new BoxLayout(container, BoxLayout.Y_AXIS));
        container.setBackground(UITheme.BG_SURFACE);
        container.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 1. Top Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));

        JPanel titles = new JPanel();
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.setOpaque(false);

        JLabel lblHeading = new JLabel("Submit New Complaint");
        lblHeading.setFont(UITheme.FONT_DISPLAY_LARGE);
        lblHeading.setForeground(UITheme.TEXT_INK);

        JLabel lblSub = new JLabel("Describe the campus issue. CampusCare routes it to the designated department.");
        lblSub.setFont(UITheme.FONT_BODY_MEDIUM);
        lblSub.setForeground(UITheme.TEXT_MUTED);

        titles.add(lblHeading);
        titles.add(Box.createVerticalStrut(2));
        titles.add(lblSub);
        headerPanel.add(titles, BorderLayout.WEST);

        container.add(headerPanel);
        container.add(Box.createVerticalStrut(18));

        // 2. Modern 2-Column Balanced Grid (Left: Form Fields & Submit, Right: Photo Proof & Guidelines)
        JPanel gridPanel = new JPanel(new GridBagLayout());
        gridPanel.setOpaque(false);
        gridPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 850));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(0, 0, 0, 20);
        gbc.weighty = 1.0;

        // LEFT COLUMN (Weight 1.35): Form Fields Card
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.35;

        RoundedPanel leftCard = new RoundedPanel(18, UITheme.CARD_BG, UITheme.LINE_BORDER);
        leftCard.setLayout(new BoxLayout(leftCard, BoxLayout.Y_AXIS));
        leftCard.setBorder(BorderFactory.createEmptyBorder(22, 24, 22, 24));

        // Category Section
        JLabel lblCat = new JLabel("Issue Category");
        lblCat.setFont(UITheme.FONT_BODY_BOLD);
        lblCat.setForeground(UITheme.TEXT_INK);
        leftCard.add(lblCat);
        leftCard.add(Box.createVerticalStrut(8));

        categoryChips = new CategoryChipGroup(ComplaintCategory.MAINTENANCE);
        categoryChips.setAlignmentX(Component.LEFT_ALIGNMENT);
        leftCard.add(categoryChips);
        leftCard.add(Box.createVerticalStrut(14));

        // Location Section
        JLabel lblLoc = new JLabel("Campus Location / Room");
        lblLoc.setFont(UITheme.FONT_BODY_BOLD);
        lblLoc.setForeground(UITheme.TEXT_INK);
        leftCard.add(lblLoc);
        leftCard.add(Box.createVerticalStrut(6));

        String[] locations = {
                "Academic Block, Room 14",
                "Computer Lab 3, IT Dept",
                "Software Lab 2, Main Lab",
                "Girls Hostel, 1st Floor",
                "Boys Hostel, Block B",
                "Block C, 2nd floor",
                "Accounts Office, Admin Block",
                "Central Library, Ground Floor",
                "Campus Cafeteria",
                "Sports Complex & Grounds",
                "Other / General Campus Area"
        };
        cmbLocation = new JComboBox<>(locations);
        cmbLocation.setFont(UITheme.FONT_BODY);
        cmbLocation.setPreferredSize(new Dimension(Integer.MAX_VALUE, 38));
        cmbLocation.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        cmbLocation.setAlignmentX(Component.LEFT_ALIGNMENT);
        leftCard.add(cmbLocation);
        leftCard.add(Box.createVerticalStrut(14));

        // Title Section
        JLabel lblTitle = new JLabel("Complaint Title");
        lblTitle.setFont(UITheme.FONT_BODY_BOLD);
        lblTitle.setForeground(UITheme.TEXT_INK);
        leftCard.add(lblTitle);
        leftCard.add(Box.createVerticalStrut(6));

        txtTitle = new ModernTextField("e.g. Broken fan in Lab 3 / Water cooler leaking");
        txtTitle.setPreferredSize(new Dimension(Integer.MAX_VALUE, 38));
        txtTitle.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        txtTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        leftCard.add(txtTitle);
        leftCard.add(Box.createVerticalStrut(14));

        // Details Section
        JLabel lblDesc = new JLabel("Detailed Description");
        lblDesc.setFont(UITheme.FONT_BODY_BOLD);
        lblDesc.setForeground(UITheme.TEXT_INK);
        leftCard.add(lblDesc);
        leftCard.add(Box.createVerticalStrut(6));

        txtDescription = new ModernTextArea("What happened, since when, and how is it affecting students/classes?");
        txtDescription.setPreferredSize(new Dimension(Integer.MAX_VALUE, 110));
        txtDescription.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        txtDescription.setAlignmentX(Component.LEFT_ALIGNMENT);
        leftCard.add(txtDescription);
        leftCard.add(Box.createVerticalStrut(14));

        // 100% Anonymous Student Protection Switch
        anonymousToggle = new AnonymousToggleSwitch();
        anonymousToggle.setAlignmentX(Component.LEFT_ALIGNMENT);
        anonymousToggle.setMaximumSize(new Dimension(Integer.MAX_VALUE, 75));
        leftCard.add(anonymousToggle);
        leftCard.add(Box.createVerticalStrut(18));

        // Form Action Buttons (HCI: Naturally placed right at bottom of the form!)
        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionRow.setOpaque(false);
        actionRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        ModernButton btnCancel = new ModernButton("Cancel", ModernButton.Style.GHOST);
        btnCancel.setPreferredSize(new Dimension(100, 38));
        btnCancel.addActionListener(e -> {
            if (onCancel != null) onCancel.run();
        });

        ModernButton btnSubmit = new ModernButton("Submit Complaint", ModernButton.Style.PRIMARY);
        btnSubmit.setPreferredSize(new Dimension(170, 38));
        btnSubmit.addActionListener(e -> submitForm());

        actionRow.add(btnCancel);
        actionRow.add(btnSubmit);
        leftCard.add(actionRow);

        gridPanel.add(leftCard, gbc);

        // RIGHT COLUMN (Weight 1.0): Photo Upload Proof & Protocol Card
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(0, 0, 0, 0);

        JPanel rightCol = new JPanel();
        rightCol.setLayout(new BoxLayout(rightCol, BoxLayout.Y_AXIS));
        rightCol.setOpaque(false);

        // 1. Photo Proof Upload Zone Card
        RoundedPanel photoCard = new RoundedPanel(18, UITheme.CARD_BG, UITheme.LINE_BORDER);
        photoCard.setLayout(new BoxLayout(photoCard, BoxLayout.Y_AXIS));
        photoCard.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        photoCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblPhotoHeader = new JLabel("Photo Proof (Optional)");
        lblPhotoHeader.setFont(UITheme.FONT_BODY_BOLD);
        lblPhotoHeader.setForeground(UITheme.TEXT_INK);
        photoCard.add(lblPhotoHeader);

        JLabel lblPhotoSub = new JLabel("Attach image of broken equipment, leak, or challan.");
        lblPhotoSub.setFont(UITheme.FONT_SMALL);
        lblPhotoSub.setForeground(UITheme.TEXT_MUTED);
        photoCard.add(lblPhotoSub);
        photoCard.add(Box.createVerticalStrut(12));

        // Dropzone box
        RoundedPanel dropzone = new RoundedPanel(14, UITheme.BG_SURFACE, new Color(0xCB, 0xD5, 0xE1));
        dropzone.setLayout(new BoxLayout(dropzone, BoxLayout.Y_AXIS));
        dropzone.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        dropzone.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblPhotoPreview = new JLabel();
        lblPhotoPreview.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblPhotoPreview.setPreferredSize(new Dimension(140, 90));
        lblPhotoPreview.setHorizontalAlignment(SwingConstants.CENTER);
        dropzone.add(lblPhotoPreview);
        dropzone.add(Box.createVerticalStrut(6));

        lblPhotoInfo = new JLabel("<html><center><b style='color:#334155'>No photo selected</b><br><span style='color:#64748B;font-size:11px'>Supported formats: JPG, PNG, GIF (Max 10 MB)</span></center></html>");
        lblPhotoInfo.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblPhotoInfo.setHorizontalAlignment(SwingConstants.CENTER);
        dropzone.add(lblPhotoInfo);
        dropzone.add(Box.createVerticalStrut(10));

        JPanel photoBtns = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        photoBtns.setOpaque(false);

        btnChoosePhoto = new ModernButton("Browse File...", ModernButton.Style.GHOST, 8);
        btnChoosePhoto.setFont(UITheme.FONT_SMALL_BOLD);
        btnChoosePhoto.addActionListener(e -> choosePhoto());

        btnRemovePhoto = new ModernButton("Remove Photo", ModernButton.Style.DANGER, 8);
        btnRemovePhoto.setFont(UITheme.FONT_SMALL_BOLD);
        btnRemovePhoto.setVisible(false);
        btnRemovePhoto.addActionListener(e -> removePhoto());

        photoBtns.add(btnChoosePhoto);
        photoBtns.add(btnRemovePhoto);
        dropzone.add(photoBtns);

        photoCard.add(dropzone);
        rightCol.add(photoCard);
        rightCol.add(Box.createVerticalStrut(16));

        // 2. CampusCare Guarantee Guidelines Card
        RoundedPanel infoCard = new RoundedPanel(18, UITheme.CARD_BG, UITheme.LINE_BORDER);
        infoCard.setLayout(new BoxLayout(infoCard, BoxLayout.Y_AXIS));
        infoCard.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        infoCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblGuideTitle = new JLabel("BBS-UTECH CampusCare Guarantee");
        lblGuideTitle.setFont(UITheme.FONT_BODY_BOLD);
        lblGuideTitle.setForeground(UITheme.PRIMARY_TEAL);
        infoCard.add(lblGuideTitle);

        JLabel lblGuideSub = new JLabel("Official Student SLA & Protection Protocol");
        lblGuideSub.setFont(UITheme.FONT_SMALL);
        lblGuideSub.setForeground(UITheme.TEXT_MUTED);
        infoCard.add(lblGuideSub);
        infoCard.add(Box.createVerticalStrut(10));

        String[] bulletPoints = {
                "• Automated department routing to assigned technician",
                "• 100% cryptographic anonymity prevents identity leaks",
                "• Peers can '+1 Upvote' to accelerate urgent repairs",
                "• 24-48h SLA response tracked live on your timeline"
        };
        for (String bp : bulletPoints) {
            JLabel lblBp = new JLabel(bp);
            lblBp.setFont(UITheme.FONT_SMALL);
            lblBp.setForeground(UITheme.TEXT_MUTED);
            infoCard.add(lblBp);
            infoCard.add(Box.createVerticalStrut(6));
        }

        rightCol.add(infoCard);

        gridPanel.add(rightCol, gbc);

        container.add(gridPanel);

        JScrollPane scrollPane = new JScrollPane(container);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);

        add(scrollPane, BorderLayout.CENTER);
    }

    private void choosePhoto() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Select Photo Proof");
        fileChooser.setFileFilter(new FileNameExtensionFilter("Image Files (*.jpg, *.png, *.jpeg)", "jpg", "png", "jpeg"));

        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            selectedPhotoFile = fileChooser.getSelectedFile();
            ImageIcon thumb = ImageService.createThumbnail(selectedPhotoFile.getAbsolutePath(), 140, 85);
            if (thumb != null) {
                lblPhotoPreview.setIcon(thumb);
            }
            lblPhotoInfo.setText("<html><center><b>" + selectedPhotoFile.getName() + "</b><br><span style='color:#16A34A;font-size:11px'>✓ Image attached ready to upload</span></center></html>");
            btnRemovePhoto.setVisible(true);
            btnChoosePhoto.setText("Change Photo");
            revalidate();
            repaint();
        }
    }

    private void removePhoto() {
        selectedPhotoFile = null;
        lblPhotoPreview.setIcon(null);
        lblPhotoInfo.setText("<html><center><b>No photo selected</b><br><span style='color:#64748B;font-size:11px'>Supported formats: JPG, PNG, GIF (Max 10 MB)</span></center></html>");
        btnRemovePhoto.setVisible(false);
        btnChoosePhoto.setText("Browse File...");
        revalidate();
        repaint();
    }

    public void setUser(User user) {
        this.user = user;
    }

    private void submitForm() {
        String title = txtTitle.getText().trim();
        String desc = txtDescription.getText().trim();
        ComplaintCategory cat = categoryChips.getSelectedCategory();
        String loc = (String) cmbLocation.getSelectedItem();
        boolean isAnon = anonymousToggle.isAnonymous();

        if (title.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a complaint title.", "Title Required", JOptionPane.WARNING_MESSAGE);
            txtTitle.requestFocus();
            return;
        }

        if (desc.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please describe the issue in detail.", "Details Required", JOptionPane.WARNING_MESSAGE);
            txtDescription.requestFocus();
            return;
        }

        // Save image if uploaded
        String savedImagePath = null;
        if (selectedPhotoFile != null) {
            savedImagePath = ImageService.saveUploadedImage(selectedPhotoFile, "TEMP");
        }

        // Submit to service
        Complaint newComplaint = complaintService.submitComplaint(title, desc, cat, loc, isAnon, savedImagePath, user);

        // Success dialog
        String msg = "Your complaint has been submitted successfully!\n\n" +
                "Complaint ID: " + newComplaint.getId() + "\n" +
                "Category: " + newComplaint.getCategory().getLabel() + "\n" +
                "Privacy Status: " + (isAnon ? "[Protected] 100% Anonymous" : "Standard Account") + "\n\n" +
                "You can track the resolution progress in the Track Status tab.";
        JOptionPane.showMessageDialog(this, msg, "Complaint Submitted", JOptionPane.INFORMATION_MESSAGE);

        // Reset form
        txtTitle.setText("");
        txtDescription.setText("");
        removePhoto();

        if (onComplaintSubmitted != null) {
            onComplaintSubmitted.accept(newComplaint);
        }
    }
}
