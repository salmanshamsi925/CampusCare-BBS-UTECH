package com.campuscare.ui.components;

import com.campuscare.ui.theme.UITheme;
import com.campuscare.ui.theme.UIUtils;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;

/**
 * High-visibility security toggle switch for 100% Anonymous Student Protection.
 * Prominently alerts the student that their name and roll number will be masked.
 */
public class AnonymousToggleSwitch extends RoundedPanel {
    private boolean isAnonymous = true; // default true for maximum student protection!
    private Consumer<Boolean> onToggle;

    private final JLabel lblTitle;
    private final JLabel lblDesc;
    private final SwitchPill switchPill;

    public AnonymousToggleSwitch() {
        super(14, UITheme.SECURITY_GREEN_BG, new Color(0xBB, 0xF7, 0xD0));
        setLayout(new BorderLayout(14, 0));
        setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // Switch button component
        switchPill = new SwitchPill();
        switchPill.setPreferredSize(new Dimension(50, 28));

        // Label details
        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);

        lblTitle = new JLabel("Submit Anonymously (Identity Masked)");
        lblTitle.setFont(UITheme.FONT_BODY_BOLD);
        lblTitle.setForeground(new Color(0x14, 0x53, 0x2D));

        lblDesc = new JLabel("<html><p style='width: 310px; margin: 0; line-height: 1.25; color: #166534; font-size: 11px;'>Your name and roll number are masked. HOD and Admin cannot see who submitted this complaint.</p></html>");

        textPanel.add(lblTitle);
        textPanel.add(Box.createVerticalStrut(2));
        textPanel.add(lblDesc);

        add(textPanel, BorderLayout.CENTER);
        add(switchPill, BorderLayout.EAST);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                toggle();
                switchPill.repaint();
            }
        });
    }

    public void setOnToggle(Consumer<Boolean> onToggle) {
        this.onToggle = onToggle;
    }

    public boolean isAnonymous() {
        return isAnonymous;
    }

    public void setAnonymous(boolean anonymous) {
        this.isAnonymous = anonymous;
        updateColors();
        repaint();
    }

    private void toggle() {
        this.isAnonymous = !this.isAnonymous;
        updateColors();
        repaint();
        if (onToggle != null) {
            onToggle.accept(this.isAnonymous);
        }
    }

    private void updateColors() {
        if (isAnonymous) {
            setBackgroundColor(UITheme.SECURITY_GREEN_BG);
            setBorderColor(new Color(0xBB, 0xF7, 0xD0));
            lblTitle.setText("Submit Anonymously (Identity Masked)");
            lblTitle.setForeground(new Color(0x14, 0x53, 0x2D));
            lblDesc.setText("<html><p style='width: 310px; margin: 0; line-height: 1.25; color: #166534; font-size: 11px;'>Your name and roll number are masked. HOD and Admin cannot see who submitted this complaint.</p></html>");
        } else {
            setBackgroundColor(new Color(0xF8, 0xFA, 0xFC));
            setBorderColor(UITheme.LINE_BORDER);
            lblTitle.setText("Standard Submission (Identity Visible)");
            lblTitle.setForeground(UITheme.TEXT_INK);
            lblDesc.setText("<html><p style='width: 310px; margin: 0; line-height: 1.25; color: #64748B; font-size: 11px;'>Your student name and department will be attached to this complaint ticket.</p></html>");
        }
    }

    private class SwitchPill extends JComponent {
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            UIUtils.enableAntiAliasing(g2);

            int w = getWidth();
            int h = getHeight();
            int pillH = 24;
            int pillY = (h - pillH) / 2;
            int circleD = pillH - 4;

            if (isAnonymous) {
                g2.setColor(UITheme.SECURITY_GREEN);
                g2.fillRoundRect(0, pillY, w, pillH, 999, 999);

                // Circle on right
                g2.setColor(Color.WHITE);
                g2.fillOval(w - circleD - 3, pillY + 2, circleD, circleD);
            } else {
                g2.setColor(new Color(0xCB, 0xD5, 0xE1));
                g2.fillRoundRect(0, pillY, w, pillH, 999, 999);

                // Circle on left
                g2.setColor(Color.WHITE);
                g2.fillOval(3, pillY + 2, circleD, circleD);
            }

            g2.dispose();
        }
    }
}
