package com.jsf.showcase.butterfaces.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TaskTest {

    @Test
    void constructorAndGettersSetters() {
        Task task = new Task("Buy milk");
        assertNull(task.getId());
        assertEquals("Buy milk", task.getTitle());
        assertEquals(Priority.P3_LOW, task.getPriority());
        assertEquals(Status.OPEN, task.getStatus());
        assertEquals(EntryType.TASK, task.getEntryType());
        assertEquals(Horizon.DAILY, task.getHorizon());
        assertEquals(0, task.getPosition());

        task.setId(1L);
        task.setDescription("Get milk from store");
        task.setPriority(Priority.P1_HIGH);
        task.setStatus(Status.DONE);
        task.setEntryType(EntryType.EVENT);
        task.setHorizon(Horizon.WEEKLY);
        task.setTargetDate(LocalDate.of(2026, 12, 6));
        task.setStartDate(LocalDate.of(2026, 12, 5));
        task.setEndDate(LocalDate.of(2026, 12, 7));
        task.setCompletedDate(LocalDate.of(2026, 12, 6));
        task.setAssignee("alice");
        task.setPosition(5);
        task.setCreatedAt(LocalDateTime.of(2026, 12, 5, 10, 0));
        task.setUpdatedAt(LocalDateTime.of(2026, 12, 6, 11, 0));
        task.setVersion(1L);

        assertEquals(1L, task.getId());
        assertEquals("Get milk from store", task.getDescription());
        assertEquals(Priority.P1_HIGH, task.getPriority());
        assertEquals(Status.DONE, task.getStatus());
        assertEquals(EntryType.EVENT, task.getEntryType());
        assertEquals(Horizon.WEEKLY, task.getHorizon());
        assertEquals(LocalDate.of(2026, 12, 6), task.getTargetDate());
        assertEquals(LocalDate.of(2026, 12, 5), task.getStartDate());
        assertEquals(LocalDate.of(2026, 12, 7), task.getEndDate());
        assertEquals(LocalDate.of(2026, 12, 6), task.getCompletedDate());
        assertEquals("alice", task.getAssignee());
        assertEquals(5, task.getPosition());
        assertEquals(LocalDateTime.of(2026, 12, 5, 10, 0), task.getCreatedAt());
        assertEquals(LocalDateTime.of(2026, 12, 6, 11, 0), task.getUpdatedAt());
        assertEquals(1L, task.getVersion());
    }

    @Test
    void addTagAndRemoveTag() {
        Task task = new Task("Task");
        Tag tag = new Tag("urgent");
        task.addTag(tag);
        assertTrue(task.getTags().contains(tag));
        assertTrue(tag.getTasks().contains(task));

        task.removeTag(tag);
        assertFalse(task.getTags().contains(tag));
        assertFalse(tag.getTasks().contains(tag));
    }

    @Test
    void addTagDuplicateIsIgnored() {
        Task task = new Task("Task");
        Tag tag = new Tag("urgent");
        task.addTag(tag);
        task.addTag(tag);
        assertEquals(1, task.getTags().size());
        assertEquals(1, tag.getTasks().size());
    }

    @Test
    void equalsAndHashCodeById() {
        Task a = new Task("A");
        a.setId(1L);
        Task b = new Task("B");
        b.setId(1L);
        Task c = new Task("C");
        c.setId(2L);

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a, c);
        assertNotEquals(a, null);
        assertNotEquals(a, "not a task");
    }

    @Test
    void toStringContainsTitle() {
        Task task = new Task("Hello");
        assertTrue(task.toString().contains("Hello"));
    }
}
