package com.campuscare.ui.components;

import com.campuscare.ui.theme.UITheme;

import javax.swing.*;
import java.awt.*;

/**
 * Modern KPI Stat Card displaying a metric title, bold primary value,
 * and optional trend / category subtitle.
 */
public class StatCard extends RoundedPanel {
    private final JLabel lblTitle;
    private final JLabel lblValue;
    private final JLabel lblSubtitle;

    public StatCard(String title, String value, String subtitle) {
        super(16, UITheme.CARD_BG, UITheme.LINE_BORDER);
        setLayout(new BorderLayout(0, 4));
        setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        lblTitle = new JLabel(title);
        lblTitle.setFont(UITheme.FONT_BODY_MEDIUM);
        lblTitle.setForeground(UITheme.TEXT_MUTED);

        lblValue = new JLabel(value);
        lblValue.setFont(UITheme.FONT_KPI_NUMBER);
        lblValue.setForeground(UITheme.TEXT_INK);

        lblSubtitle = new JLabel(subtitle != null ? subtitle : "");
        lblSubtitle.setFont(UITheme.FONT_SMALL);
        lblSubtitle.setForeground(UITheme.TEXT_MUTED);

        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setOpaque(false);

        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblValue.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblSubtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        centerPanel.add(lblTitle);
        centerPanel.add(Box.createVerticalStrut(4));
        centerPanel.add(lblValue);
        if (subtitle != null && !subtitle.isEmpty()) {
            centerPanel.add(Box.createVerticalStrut(4));
            centerPanel.add(lblSubtitle);
        }

        add(centerPanel, BorderLayout.CENTER);
    }

    public void setValue(String value) {
        lblValue.setText(value);
    }

    public void setSubtitle(String subtitle) {
        lblSubtitle.setText(subtitle);
    }
}
