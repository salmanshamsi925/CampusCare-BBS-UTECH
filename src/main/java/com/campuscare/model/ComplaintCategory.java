package com.campuscare.model;

/**
 * Enumeration of complaint categories with friendly labels and icons/descriptions.
 */
public enum ComplaintCategory {
    MAINTENANCE("Maintenance", "Fans, lighting, electrical, wiring, furniture"),
    FACILITIES("Facilities", "Water cooler, RO plant, drinking water, campus grounds"),
    WASHROOM_HYGIENE("Washroom/Hygiene", "Cleanliness, taps, sanitation, hygiene supplies"),
    LAB_PROJECTOR("Lab/Projector", "Lab PCs, multimedia projectors, HDMI cables, Wi-Fi"),
    ADMINISTRATIVE("Administrative", "Accounts office, fee challan, ID cards, exam slips"),
    OTHER("Other", "General complaints or campus inquiries");

    private final String label;
    private final String description;

    ComplaintCategory(String label, String description) {
        this.label = label;
        this.description = description;
    }

    public String getLabel() {
        return label;
    }

    public String getDescription() {
        return description;
    }

    public static ComplaintCategory fromString(String text) {
        if (text == null) return MAINTENANCE;
        for (ComplaintCategory cat : values()) {
            if (cat.name().equalsIgnoreCase(text) || cat.label.equalsIgnoreCase(text)) {
                return cat;
            }
        }
        return MAINTENANCE;
    }

    @Override
    public String toString() {
        return label;
    }
}
