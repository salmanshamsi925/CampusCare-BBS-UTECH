package com.campuscare.ui.components;

import com.campuscare.model.ComplaintStatus;
import com.campuscare.ui.theme.UITheme;
import com.campuscare.ui.theme.UIUtils;

import javax.swing.*;
import java.awt.*;

/**
 * A pill badge displaying complaint status with exact colors matching the mockup specification.
 */
public class StatusBadge extends JComponent {
    private ComplaintStatus status;
    private String customText;

    public StatusBadge(ComplaintStatus status) {
        this.status = status;
        this.customText = status != null ? status.getLabel() : "Unknown";
        initBadge();
    }

    public StatusBadge(String customText, Color fg, Color bg) {
        this.customText = customText;
        initBadge();
    }

    private void initBadge() {
        setFont(UITheme.FONT_SMALL_BOLD);
        setOpaque(false);
    }

    public void setStatus(ComplaintStatus status) {
        this.status = status;
        this.customText = status != null ? status.getLabel() : "Unknown";
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        int textW = fm.stringWidth(customText);
        int textH = fm.getHeight();
        return new Dimension(textW + 20, Math.max(24, textH + 8));
    }

    @Override
    public Dimension getMinimumSize() {
        return getPreferredSize();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        UIUtils.enableAntiAliasing(g2);

        int w = getWidth();
        int h = getHeight();

        Color bg = status != null ? status.getBackgroundColor() : UITheme.SOFT_TEAL;
        Color fg = status != null ? status.getTextColor() : UITheme.PRIMARY_TEAL;

        // Pill shape background
        g2.setColor(bg);
        g2.fillRoundRect(0, 0, w, h, 999, 999);

        // Text
        g2.setColor(fg);
        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        int textW = fm.stringWidth(customText);
        int textH = fm.getAscent();
        int x = (w - textW) / 2;
        int y = (h + textH) / 2 - 2;

        g2.drawString(customText, x, y);

        g2.dispose();
    }
}
