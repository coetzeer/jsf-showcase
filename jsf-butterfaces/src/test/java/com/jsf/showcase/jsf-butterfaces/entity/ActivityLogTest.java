package com.jsf.showcase.butterfaces.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class ActivityLogTest {

    @Test
    void constructorAndGettersSetters() {
        Task task = new Task("Task");
        ActivityLog log = new ActivityLog("created", task);
        assertNull(log.getId());
        assertEquals("created", log.getAction());
        assertSame(task, log.getTask());

        log.setId(1L);
        log.setAction("updated");
        log.setDetails("changed priority");
        log.setPerformedBy("alice");
        log.setCreatedAt(LocalDateTime.of(2026, 12, 5, 10, 0));

        assertEquals(1L, log.getId());
        assertEquals("updated", log.getAction());
        assertEquals("changed priority", log.getDetails());
        assertEquals("alice", log.getPerformedBy());
        assertEquals(LocalDateTime.of(2026, 12, 5, 10, 0), log.getCreatedAt());
    }

    @Test
    void equalsAndHashCodeById() {
        ActivityLog a = new ActivityLog("a", new Task("T"));
        a.setId(1L);
        ActivityLog b = new ActivityLog("b", new Task("T"));
        b.setId(1L);
        ActivityLog c = new ActivityLog("c", new Task("T"));
        c.setId(2L);

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a, c);
    }

    @Test
    void toStringContainsAction() {
        ActivityLog log = new ActivityLog("created", new Task("T"));
        assertTrue(log.toString().contains("created"));
    }
}
