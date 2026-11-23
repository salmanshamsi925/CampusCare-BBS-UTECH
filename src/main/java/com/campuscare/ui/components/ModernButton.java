package com.campuscare.ui.components;

import com.campuscare.ui.theme.UITheme;
import com.campuscare.ui.theme.UIUtils;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Modern styled JButton with customizable styles (PRIMARY, GHOST, DARK, SUCCESS, DANGER),
 * rounded corners, hover transitions, and anti-aliased rendering.
 */
public class ModernButton extends JButton {

    public enum Style {
        PRIMARY, GHOST, DARK, SUCCESS, DANGER
    }

    private Style style = Style.PRIMARY;
    private int cornerRadius = 12;
    private boolean isHovered = false;
    private boolean isPressed = false;

    public ModernButton(String text) {
        this(text, Style.PRIMARY);
    }

    public ModernButton(String text, Style style) {
        super(text);
        this.style = style;
        initButton();
    }

    public ModernButton(String text, Style style, int radius) {
        super(text);
        this.style = style;
        this.cornerRadius = radius;
        initButton();
    }

    private void initButton() {
        setFont(UITheme.FONT_BODY_BOLD);
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setMargin(new Insets(10, 16, 10, 16));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                isHovered = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                isHovered = false;
                repaint();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                isPressed = true;
                repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                isPressed = false;
                repaint();
            }
        });
    }

    public void setStyle(Style style) {
        this.style = style;
        repaint();
    }

    public void setCornerRadius(int radius) {
        this.cornerRadius = radius;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        UIUtils.enableAntiAliasing(g2);

        int w = getWidth();
        int h = getHeight();

        Color bg;
        Color border = null;
        Color fg;

        switch (style) {
            case GHOST -> {
                bg = isPressed ? new Color(0xEE, 0xF2, 0xF6) : (isHovered ? new Color(0xF8, 0xFA, 0xFC) : Color.WHITE);
                border = UITheme.LINE_BORDER;
                fg = UITheme.TEXT_INK;
            }
            case DARK -> {
                bg = isPressed ? new Color(0x05, 0x09, 0x10) : (isHovered ? new Color(0x1E, 0x29, 0x3B) : UITheme.TEXT_INK);
                fg = Color.WHITE;
            }
            case SUCCESS -> {
                bg = isPressed ? new Color(0x15, 0x80, 0x3D) : (isHovered ? new Color(0x16, 0xA3, 0x4A) : new Color(0x22, 0xC5, 0x5E));
                fg = Color.WHITE;
            }
            case DANGER -> {
                bg = isPressed ? new Color(0x99, 0x1B, 0x1B) : (isHovered ? new Color(0xDC, 0x26, 0x26) : new Color(0xEF, 0x44, 0x44));
                fg = Color.WHITE;
            }
            case PRIMARY -> {
                bg = isPressed ? new Color(0x0F, 0x76, 0x6E) : (isHovered ? new Color(0x11, 0x5E, 0x59) : UITheme.PRIMARY_TEAL);
                fg = Color.WHITE;
            }
            default -> {
                bg = UITheme.PRIMARY_TEAL;
                fg = Color.WHITE;
            }
        }

        // Fill background
        g2.setColor(bg);
        g2.fillRoundRect(0, 0, w - 1, h - 1, cornerRadius, cornerRadius);

        // Draw border if ghost
        if (border != null) {
            g2.setColor(border);
            g2.setStroke(new BasicStroke(1f));
            g2.drawRoundRect(0, 0, w - 1, h - 1, cornerRadius, cornerRadius);
        }

        // Draw text
        g2.setColor(fg);
        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        int textW = fm.stringWidth(getText());
        int textH = fm.getAscent();
        int x = (w - textW) / 2;
        int y = (h + textH) / 2 - 2;

        // Draw icon if present
        if (getIcon() != null) {
            int iconW = getIcon().getIconWidth();
            int iconH = getIcon().getIconHeight();
            int totalW = iconW + 8 + textW;
            int iconX = (w - totalW) / 2;
            int iconY = (h - iconH) / 2;
            getIcon().paintIcon(this, g2, iconX, iconY);
            x = iconX + iconW + 8;
        }

        g2.drawString(getText(), x, y);

        g2.dispose();
    }
}
