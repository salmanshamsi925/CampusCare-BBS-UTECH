package com.campuscare.ui.theme;

import javax.swing.*;
import java.awt.*;

/**
 * Utility helper methods for Graphics2D anti-aliasing, rounded geometry,
 * Look-and-Feel initialization, and layout spacing.
 */
public final class UIUtils {

    private UIUtils() {}

    /**
     * Attempts to install FlatLaf Light look and feel; falls back gracefully to system L&F.
     */
    public static void setupLookAndFeel() {
        try {
            // Check if FlatLaf is available via reflection so compilation/running
            // never crashes even if FlatLaf jar is absent
            Class<?> flatLafClass = Class.forName("com.formdev.flatlaf.FlatLightLaf");
            Object lafInstance = flatLafClass.getDeclaredConstructor().newInstance();
            UIManager.setLookAndFeel((LookAndFeel) lafInstance);

            // Configure FlatLaf defaults
            UIManager.put("Button.arc", 12);
            UIManager.put("Component.arc", 12);
            UIManager.put("ProgressBar.arc", 999);
            UIManager.put("TextComponent.arc", 10);
            UIManager.put("ScrollBar.showButtons", false);
            UIManager.put("ScrollBar.width", 10);
        } catch (Throwable t) {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}
        }

        // Global font setup
        setGlobalFont(UITheme.FONT_BODY);
    }

    public static void setGlobalFont(Font font) {
        FontUIResource f = new FontUIResource(font);
        for (Object key : UIManager.getDefaults().keySet()) {
            if (key.toString().toLowerCase().endsWith(".font")) {
                UIManager.put(key, f);
            }
        }
    }

    /**
     * Enables full high-quality anti-aliasing on a Graphics2D context.
     */
    public static void enableAntiAliasing(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
    }

    public static FontUIResource FontUIResource(Font font) {
        return new FontUIResource(font);
    }

    public static class FontUIResource extends Font implements javax.swing.plaf.UIResource {
        public FontUIResource(Font font) {
            super(font);
        }
    }
}
