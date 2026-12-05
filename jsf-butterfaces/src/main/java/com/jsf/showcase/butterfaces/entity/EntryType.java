package com.jsf.showcase.butterfaces.entity;

public enum EntryType {
    TASK("Task", "•"),
    EVENT("Event", "○"),
    NOTE("Note", "—");

    private final String displayName;
    private final String bujoSymbol;

    EntryType(String displayName, String bujoSymbol) {
        this.displayName = displayName;
        this.bujoSymbol = bujoSymbol;
    }

    public String getDisplayName() { return displayName; }
    public String getBujoSymbol() { return bujoSymbol; }
}