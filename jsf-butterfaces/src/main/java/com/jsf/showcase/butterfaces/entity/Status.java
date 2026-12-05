package com.jsf.showcase.butterfaces.entity;

public enum Status {
    OPEN("Open", "secondary"),
    IN_PROGRESS("In Progress", "primary"),
    BLOCKED("Blocked", "danger"),
    DONE("Done", "success"),
    MIGRATED("Migrated", "info");

    private final String displayName;
    private final String badgeClass;

    Status(String displayName, String badgeClass) {
        this.displayName = displayName;
        this.badgeClass = badgeClass;
    }

    public String getDisplayName() { return displayName; }
    public String getBadgeClass() { return badgeClass; }
}