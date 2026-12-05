package com.jsf.showcase.butterfaces.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class TaskListTest {

    @Test
    void constructorAndGettersSetters() {
        TaskList list = new TaskList("Groceries");
        assertNull(list.getId());
        assertEquals("Groceries", list.getName());
        assertFalse(list.isShared());
        assertFalse(list.isArchived());
        assertEquals(0, list.getSortOrder());

        list.setId(1L);
        list.setDescription("Weekly shopping");
        list.setIcon("cart");
        list.setThemeColor("#00478d");
        list.setShared(true);
        list.setArchived(false);
        list.setSortOrder(3);
        list.setCreatedAt(LocalDateTime.of(2026, 12, 1, 9, 0));
        list.setUpdatedAt(LocalDateTime.of(2026, 12, 2, 9, 0));
        list.setVersion(1L);

        assertEquals(1L, list.getId());
        assertEquals("Weekly shopping", list.getDescription());
        assertEquals("cart", list.getIcon());
        assertEquals("#00478d", list.getThemeColor());
        assertTrue(list.isShared());
        assertFalse(list.isArchived());
        assertEquals(3, list.getSortOrder());
        assertEquals(LocalDateTime.of(2026, 12, 1, 9, 0), list.getCreatedAt());
        assertEquals(LocalDateTime.of(2026, 12, 2, 9, 0), list.getUpdatedAt());
        assertEquals(1L, list.getVersion());
    }

    @Test
    void tasksCollectionInitialized() {
        TaskList list = new TaskList("List");
        assertNotNull(list.getTasks());
        assertTrue(list.getTasks().isEmpty());
    }

    @Test
    void equalsAndHashCodeById() {
        TaskList a = new TaskList("A");
        a.setId(1L);
        TaskList b = new TaskList("B");
        b.setId(1L);
        TaskList c = new TaskList("C");
        c.setId(2L);

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a, c);
    }

    @Test
    void toStringContainsName() {
        TaskList list = new TaskList("MyList");
        assertTrue(list.toString().contains("MyList"));
    }
}
