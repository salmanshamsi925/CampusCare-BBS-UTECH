package com.campuscare.model;

/**
 * Enumeration representing the user roles in CampusCare.
 */
public enum Role {
    STUDENT("Student", "Undergraduate / Graduate Student"),
    TEACHER("Teacher", "Faculty Member / Lecturer"),
    ADMIN("Admin", "HOD / Campus Administrator");

    private final String displayName;
    private final String description;

    Role(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    public static Role fromString(String roleStr) {
        if (roleStr == null) return STUDENT;
        for (Role role : values()) {
            if (role.name().equalsIgnoreCase(roleStr) || role.displayName.equalsIgnoreCase(roleStr)) {
                return role;
            }
        }
        return STUDENT;
    }
}
