package com.jsf.showcase.butterfaces.entity;

public enum Horizon {
    DAILY("Daily", "Today"),
    WEEKLY("Weekly", "This Week"),
    MONTHLY("Monthly", "This Month"),
    FUTURE("Future", "Someday");

    private final String displayName;
    private final String shortName;

    Horizon(String displayName, String shortName) {
        this.displayName = displayName;
        this.shortName = shortName;
    }

    public String getDisplayName() { return displayName; }
    public String getShortName() { return shortName; }
}