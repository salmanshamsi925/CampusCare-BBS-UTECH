package com.campuscare.ui.components;

import com.campuscare.ui.theme.UITheme;
import com.campuscare.ui.theme.UIUtils;

import javax.swing.*;
import java.awt.*;

/**
 * A custom modern JPanel with anti-aliased rounded corners,
 * customizable border color, background fill, and optional subtle shadow.
 */
public class RoundedPanel extends JPanel {
    private int cornerRadius = 16;
    private Color backgroundColor = UITheme.CARD_BG;
    private Color borderColor = UITheme.LINE_BORDER;
    private int borderWidth = 1;
    private boolean drawShadow = false;

    public RoundedPanel() {
        this(16, UITheme.CARD_BG, UITheme.LINE_BORDER);
    }

    public RoundedPanel(int radius) {
        this(radius, UITheme.CARD_BG, UITheme.LINE_BORDER);
    }

    public RoundedPanel(int radius, Color bgColor) {
        this(radius, bgColor, UITheme.LINE_BORDER);
    }

    public RoundedPanel(int radius, Color bgColor, Color borderColor) {
        this.cornerRadius = radius;
        this.backgroundColor = bgColor;
        this.borderColor = borderColor;
        setOpaque(false);
    }

    public void setCornerRadius(int radius) {
        this.cornerRadius = radius;
        repaint();
    }

    public void setBackgroundColor(Color color) {
        this.backgroundColor = color;
        repaint();
    }

    public void setBorderColor(Color color) {
        this.borderColor = color;
        repaint();
    }

    public void setDrawShadow(boolean drawShadow) {
        this.drawShadow = drawShadow;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        UIUtils.enableAntiAliasing(g2);

        int w = getWidth();
        int h = getHeight();

        // Optional subtle shadow
        if (drawShadow) {
            g2.setColor(new Color(11, 18, 32, 12));
            g2.fillRoundRect(2, 3, w - 4, h - 3, cornerRadius + 2, cornerRadius + 2);
            g2.setColor(new Color(11, 18, 32, 6));
            g2.fillRoundRect(1, 2, w - 2, h - 2, cornerRadius + 4, cornerRadius + 4);
        }

        // Card background fill
        g2.setColor(backgroundColor);
        g2.fillRoundRect(0, 0, w - 1, h - 1, cornerRadius, cornerRadius);

        // Border outline
        if (borderColor != null && borderWidth > 0) {
            g2.setColor(borderColor);
            g2.setStroke(new BasicStroke(borderWidth));
            g2.drawRoundRect(0, 0, w - 1, h - 1, cornerRadius, cornerRadius);
        }

        g2.dispose();
        super.paintComponent(g);
    }
}
