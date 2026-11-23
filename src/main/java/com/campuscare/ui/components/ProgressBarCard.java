package com.campuscare.ui.components;

import com.campuscare.model.Complaint;
import com.campuscare.model.User;
import com.campuscare.ui.theme.UITheme;
import com.campuscare.ui.theme.UIUtils;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;

/**
 * Interactive card component representing a complaint with status badge,
 * metadata, community upvote counter, and a smooth percentage progress bar.
 */
public class ProgressBarCard extends RoundedPanel {
    private final Complaint complaint;
    private final User currentUser;

    public ProgressBarCard(Complaint complaint, User currentUser, Consumer<Complaint> clickListener) {
        super(16, UITheme.CARD_BG, UITheme.LINE_BORDER);
        this.complaint = complaint;
        this.currentUser = currentUser;

        setLayout(new BorderLayout(0, 10));
        setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // Top Row: ID + Status Pill Badge
        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);

        JLabel lblId = new JLabel(complaint.getId());
        lblId.setFont(UITheme.FONT_BODY_BOLD);
        lblId.setForeground(UITheme.PRIMARY_TEAL);

        StatusBadge badge = new StatusBadge(complaint.getStatus());
        topRow.add(lblId, BorderLayout.WEST);
        topRow.add(badge, BorderLayout.EAST);

        // Center Stack: Title + Category/Location Subtitle
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setOpaque(false);

        JLabel lblTitle = new JLabel(complaint.getTitle());
        lblTitle.setFont(UITheme.FONT_CARD_TITLE);
        lblTitle.setForeground(UITheme.TEXT_INK);
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        String subtitleText = complaint.getCategory().getLabel() + " · " + complaint.getLocation();
        if (complaint.isAnonymous()) {
            subtitleText += " · [Protected] Anonymous";
        }
        JLabel lblSubtitle = new JLabel(subtitleText);
        lblSubtitle.setFont(UITheme.FONT_BODY_MEDIUM);
        lblSubtitle.setForeground(UITheme.TEXT_MUTED);
        lblSubtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        centerPanel.add(lblTitle);
        centerPanel.add(Box.createVerticalStrut(4));
        centerPanel.add(lblSubtitle);

        // Bottom Row: Progress bar + affected count
        JPanel bottomPanel = new JPanel(new BorderLayout(0, 6));
        bottomPanel.setOpaque(false);

        CustomProgressBar progressBar = new CustomProgressBar(complaint.getStatus().getProgressPercentage());

        JPanel infoRow = new JPanel(new BorderLayout());
        infoRow.setOpaque(false);

        JLabel lblProgressText = new JLabel(complaint.getStatus().getProgressPercentage() + "% Complete (" + complaint.getStatus().getLabel() + ")");
        lblProgressText.setFont(UITheme.FONT_SMALL_BOLD);
        lblProgressText.setForeground(UITheme.PRIMARY_TEAL);

        JLabel lblAffected = new JLabel("▲ " + complaint.getUpvotes() + " Facing Issue");
        lblAffected.setFont(UITheme.FONT_SMALL);
        lblAffected.setForeground(UITheme.TEXT_MUTED);

        infoRow.add(lblProgressText, BorderLayout.WEST);
        infoRow.add(lblAffected, BorderLayout.EAST);

        bottomPanel.add(progressBar, BorderLayout.NORTH);
        bottomPanel.add(infoRow, BorderLayout.SOUTH);

        add(topRow, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        // Mouse hover interactions
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                setBorderColor(UITheme.PRIMARY_TEAL);
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                setBorderColor(UITheme.LINE_BORDER);
                repaint();
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                if (clickListener != null) {
                    clickListener.accept(complaint);
                }
            }
        });
    }

    public Complaint getComplaint() {
        return complaint;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    private static class CustomProgressBar extends JComponent {
        private final int percentage;

        public CustomProgressBar(int percentage) {
            this.percentage = Math.max(0, Math.min(100, percentage));
            setPreferredSize(new Dimension(100, 8));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            UIUtils.enableAntiAliasing(g2);

            int w = getWidth();
            int h = getHeight();

            // Background track
            g2.setColor(UITheme.LINE_BORDER);
            g2.fillRoundRect(0, 0, w, h, 999, 999);

            // Active progress fill
            int fillW = (int) (w * (percentage / 100.0));
            if (fillW > 0) {
                g2.setColor(percentage == 100 ? UITheme.STATUS_RESOLVED_TEXT : UITheme.PRIMARY_TEAL);
                g2.fillRoundRect(0, 0, fillW, h, 999, 999);
            }

            g2.dispose();
        }
    }
}
