package com.campuscare.ui.components;

import com.campuscare.ui.theme.UITheme;
import com.campuscare.ui.theme.UIUtils;

import javax.swing.*;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

/**
 * Modern styled JTextArea with rounded corners, focus accent highlights,
 * and built-in placeholder support.
 */
public class ModernTextArea extends JTextArea {
    private String placeholder = "";
    private int cornerRadius = 12;
    private boolean isFocused = false;

    public ModernTextArea() {
        this("", 12);
    }

    public ModernTextArea(String placeholder) {
        this(placeholder, 12);
    }

    public ModernTextArea(String placeholder, int radius) {
        this.placeholder = placeholder;
        this.cornerRadius = radius;
        initArea();
    }

    private void initArea() {
        setOpaque(false);
        setFont(UITheme.FONT_BODY);
        setForeground(UITheme.TEXT_INK);
        setCaretColor(UITheme.PRIMARY_TEAL);
        setLineWrap(true);
        setWrapStyleWord(true);
        setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                isFocused = true;
                repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                isFocused = false;
                repaint();
            }
        });
    }

    public void setPlaceholder(String placeholder) {
        this.placeholder = placeholder;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        UIUtils.enableAntiAliasing(g2);

        int w = getWidth();
        int h = getHeight();

        // Background
        g2.setColor(Color.WHITE);
        g2.fillRoundRect(0, 0, w - 1, h - 1, cornerRadius, cornerRadius);

        // Border
        if (isFocused) {
            g2.setColor(UITheme.PRIMARY_TEAL);
            g2.setStroke(new BasicStroke(1.8f));
        } else {
            g2.setColor(UITheme.LINE_BORDER);
            g2.setStroke(new BasicStroke(1.0f));
        }
        g2.drawRoundRect(0, 0, w - 1, h - 1, cornerRadius, cornerRadius);

        g2.dispose();
        super.paintComponent(g);

        // Placeholder
        if (getText().isEmpty() && !placeholder.isEmpty() && !isFocused) {
            Graphics2D gText = (Graphics2D) g.create();
            UIUtils.enableAntiAliasing(gText);
            gText.setColor(UITheme.TEXT_MUTED);
            gText.setFont(getFont());
            FontMetrics fm = gText.getFontMetrics();
            int y = 14 + fm.getAscent();
            gText.drawString(placeholder, 14, y);
            gText.dispose();
        }
    }
}
