package com.jsf.showcase.butterfaces.entity;

public enum Priority {
    P1_HIGH("High", "danger"),
    P2_MEDIUM("Medium", "warning"),
    P3_LOW("Low", "info");

    private final String displayName;
    private final String badgeClass;

    Priority(String displayName, String badgeClass) {
        this.displayName = displayName;
        this.badgeClass = badgeClass;
    }

    public String getDisplayName() { return displayName; }
    public String getBadgeClass() { return badgeClass; }
}