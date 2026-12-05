package com.jsf.showcase.butterfaces.reducedscope.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TaskItemTest {

    @Test
    void defaultConstructor() {
        TaskItem item = new TaskItem();
        assertNotNull(item);
    }

    @Test
    void constructorAndGetters() {
        java.util.Date date = new java.util.Date();
        TaskItem item = new TaskItem(7L, "Do thing", "High", "Open", true, date, 5, "notes");
        assertEquals(7L, item.getId());
        assertEquals("Do thing", item.getTitle());
        assertEquals("High", item.getPriority());
        assertEquals("Open", item.getStatus());
        assertTrue(item.isImportant());
        assertSame(date, item.getDueDate());
        assertEquals(5, item.getEstimate());
        assertEquals("notes", item.getNotes());
    }

    @Test
    void getPriorityKeyLowercases() {
        TaskItem item = new TaskItem();
        item.setPriority("High");
        assertEquals("high", item.getPriorityKey());
        item.setPriority("LOW");
        assertEquals("low", item.getPriorityKey());
        item.setPriority(null);
        assertEquals("low", item.getPriorityKey());
    }

    @Test
    void settersUpdateFields() {
        TaskItem item = new TaskItem();
        item.setId(1L);
        item.setTitle("T");
        item.setPriority("P");
        item.setStatus("S");
        item.setImportant(false);
        item.setEstimate(3);
        item.setNotes("N");

        assertEquals(1L, item.getId());
        assertEquals("T", item.getTitle());
        assertEquals("P", item.getPriority());
        assertEquals("S", item.getStatus());
        assertFalse(item.isImportant());
        assertEquals(3, item.getEstimate());
        assertEquals("N", item.getNotes());
    }
}
