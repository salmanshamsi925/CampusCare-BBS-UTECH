package com.campuscare.model;

import java.awt.Color;

/**
 * Enumeration of complaint statuses, including UI badge colors and progress percentages.
 */
public enum ComplaintStatus {
    SUBMITTED("Submitted", 25, new Color(0x43, 0x38, 0xCA), new Color(0xEE, 0xF0, 0xFF)),
    IN_PROGRESS("In Progress", 60, new Color(0xB4, 0x53, 0x09), new Color(0xFE, 0xF3, 0xE2)),
    RESOLVED("Resolved", 100, new Color(0x15, 0x80, 0x3D), new Color(0xE7, 0xF6, 0xEC));

    private final String label;
    private final int progressPercentage;
    private final Color textColor;
    private final Color backgroundColor;

    ComplaintStatus(String label, int progressPercentage, Color textColor, Color backgroundColor) {
        this.label = label;
        this.progressPercentage = progressPercentage;
        this.textColor = textColor;
        this.backgroundColor = backgroundColor;
    }

    public String getLabel() {
        return label;
    }

    public int getProgressPercentage() {
        return progressPercentage;
    }

    public Color getTextColor() {
        return textColor;
    }

    public Color getBackgroundColor() {
        return backgroundColor;
    }

    public static ComplaintStatus fromString(String text) {
        if (text == null) return SUBMITTED;
        for (ComplaintStatus s : values()) {
            if (s.name().equalsIgnoreCase(text) || s.label.equalsIgnoreCase(text)) {
                return s;
            }
        }
        return SUBMITTED;
    }

    @Override
    public String toString() {
        return label;
    }
}
