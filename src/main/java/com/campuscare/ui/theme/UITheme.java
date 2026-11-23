package com.campuscare.ui.theme;

import java.awt.*;

/**
 * Design system tokens and color palette matching the CampusCare mockup specification.
 */
public final class UITheme {

    private UITheme() {}

    // Core Color Palette
    public static final Color BG_SURFACE = new Color(0xF6, 0xF7, 0xFB); // #F6F7FB
    public static final Color CARD_BG = new Color(0xFF, 0xFF, 0xFF);    // #FFFFFF
    public static final Color LINE_BORDER = new Color(0xE5, 0xE8, 0xF0); // #E5E8F0

    // Accent Teal Colors
    public static final Color PRIMARY_TEAL = new Color(0x0D, 0x94, 0x88); // #0D9488
    public static final Color PRIMARY_TEAL_HOVER = new Color(0x0F, 0x76, 0x6E); // darker teal
    public static final Color SOFT_TEAL = new Color(0xE6, 0xF6, 0xF4);    // #E6F6F4
    public static final Color ACCENT_INK = Color.WHITE;

    // Typography Ink Colors
    public static final Color TEXT_INK = new Color(0x0B, 0x12, 0x20);  // #0B1220
    public static final Color TEXT_MUTED = new Color(0x64, 0x74, 0x8B); // #64748B
    public static final Color TEXT_LIGHT = new Color(0x94, 0xA3, 0xB8);

    // Status Badges
    public static final Color STATUS_SUBMITTED_TEXT = new Color(0x43, 0x38, 0xCA); // #4338CA
    public static final Color STATUS_SUBMITTED_BG = new Color(0xEE, 0xF0, 0xFF);   // #EEF0FF

    public static final Color STATUS_IN_PROGRESS_TEXT = new Color(0xB4, 0x53, 0x09); // #B45309
    public static final Color STATUS_IN_PROGRESS_BG = new Color(0xFE, 0xF3, 0xE2);   // #FEF3E2

    public static final Color STATUS_RESOLVED_TEXT = new Color(0x15, 0x80, 0x3D); // #15803D
    public static final Color STATUS_RESOLVED_BG = new Color(0xE7, 0xF6, 0xEC);   // #E7F6EC

    // Anonymous Security Green Alert
    public static final Color SECURITY_GREEN = new Color(0x16, 0xA3, 0x4A);
    public static final Color SECURITY_GREEN_BG = new Color(0xDC, 0xFC, 0xE7);

    // Sidebar Colors
    public static final Color SIDEBAR_BG = Color.WHITE;
    public static final Color SIDEBAR_ACTIVE_BG = SOFT_TEAL;
    public static final Color SIDEBAR_ACTIVE_TEXT = PRIMARY_TEAL;

    // Fonts (Segoe UI / SansSerif fallback)
    public static final String FONT_FAMILY = "Segoe UI";

    public static final Font FONT_DISPLAY_LARGE = new Font(FONT_FAMILY, Font.BOLD, 24);
    public static final Font FONT_SECTION_TITLE = new Font(FONT_FAMILY, Font.BOLD, 18);
    public static final Font FONT_CARD_TITLE = new Font(FONT_FAMILY, Font.BOLD, 15);
    public static final Font FONT_BODY = new Font(FONT_FAMILY, Font.PLAIN, 14);
    public static final Font FONT_BODY_BOLD = new Font(FONT_FAMILY, Font.BOLD, 14);
    public static final Font FONT_BODY_MEDIUM = new Font(FONT_FAMILY, Font.PLAIN, 13);
    public static final Font FONT_SMALL = new Font(FONT_FAMILY, Font.PLAIN, 12);
    public static final Font FONT_SMALL_BOLD = new Font(FONT_FAMILY, Font.BOLD, 12);
    public static final Font FONT_KPI_NUMBER = new Font(FONT_FAMILY, Font.BOLD, 28);
}
