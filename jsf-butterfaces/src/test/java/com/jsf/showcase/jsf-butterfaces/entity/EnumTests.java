package com.jsf.showcase.butterfaces.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EnumTests {

    @Test
    void priorityValues() {
        assertEquals(3, Priority.values().length);
        assertEquals(Priority.P1_HIGH, Priority.valueOf("P1_HIGH"));
        assertEquals("High", Priority.P1_HIGH.getDisplayName());
        assertEquals("danger", Priority.P1_HIGH.getBadgeClass());
        assertEquals("Medium", Priority.P2_MEDIUM.getDisplayName());
        assertEquals("Low", Priority.P3_LOW.getDisplayName());
    }

    @Test
    void statusValues() {
        assertEquals(5, Status.values().length);
        assertEquals(Status.OPEN, Status.valueOf("OPEN"));
        assertEquals("Open", Status.OPEN.getDisplayName());
        assertEquals("secondary", Status.OPEN.getBadgeClass());
        assertEquals("In Progress", Status.IN_PROGRESS.getDisplayName());
        assertEquals("Blocked", Status.BLOCKED.getDisplayName());
        assertEquals("Done", Status.DONE.getDisplayName());
        assertEquals("Migrated", Status.MIGRATED.getDisplayName());
    }

    @Test
    void entryTypeValues() {
        assertEquals(3, EntryType.values().length);
        assertEquals(EntryType.TASK, EntryType.valueOf("TASK"));
        assertEquals("Task", EntryType.TASK.getDisplayName());
        assertEquals("•", EntryType.TASK.getBujoSymbol());
        assertEquals("Event", EntryType.EVENT.getDisplayName());
        assertEquals("○", EntryType.EVENT.getBujoSymbol());
        assertEquals("Note", EntryType.NOTE.getDisplayName());
        assertEquals("—", EntryType.NOTE.getBujoSymbol());
    }

    @Test
    void horizonValues() {
        assertEquals(4, Horizon.values().length);
        assertEquals(Horizon.DAILY, Horizon.valueOf("DAILY"));
        assertEquals("Daily", Horizon.DAILY.getDisplayName());
        assertEquals("Today", Horizon.DAILY.getShortName());
        assertEquals("Weekly", Horizon.WEEKLY.getDisplayName());
        assertEquals("Monthly", Horizon.MONTHLY.getDisplayName());
        assertEquals("Future", Horizon.FUTURE.getDisplayName());
    }

    @Test
    void enumOrdinalAndName() {
        assertEquals(0, Priority.P1_HIGH.ordinal());
        assertEquals("P1_HIGH", Priority.P1_HIGH.name());
        assertEquals(0, Status.OPEN.ordinal());
        assertEquals("OPEN", Status.OPEN.name());
    }
}
