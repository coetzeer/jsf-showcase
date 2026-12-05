package com.jsf.showcase.butterfaces.repository;

import com.jsf.showcase.butterfaces.entity.EntryType;
import com.jsf.showcase.butterfaces.entity.Horizon;
import com.jsf.showcase.butterfaces.entity.Priority;
import com.jsf.showcase.butterfaces.entity.Status;
import com.jsf.showcase.butterfaces.entity.Task;
import com.jsf.showcase.butterfaces.entity.TaskList;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class TaskRepositoryTest {

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private TestEntityManager entityManager;

    private Task saveTask(String title, LocalDate targetDate, Status status, Priority priority) {
        Task task = new Task(title);
        task.setTargetDate(targetDate);
        task.setStatus(status);
        task.setPriority(priority);
        task.setEntryType(EntryType.TASK);
        task.setHorizon(Horizon.DAILY);
        return entityManager.persistAndFlush(task);
    }

    @Test
    void findByStatusOrderByPositionAsc() {
        Task t1 = saveTask("t1", LocalDate.of(2026, 12, 1), Status.OPEN, Priority.P3_LOW);
        t1.setPosition(2);
        Task t2 = saveTask("t2", LocalDate.of(2026, 12, 1), Status.OPEN, Priority.P3_LOW);
        t2.setPosition(1);
        entityManager.flush();

        List<Task> result = taskRepository.findByStatusOrderByPositionAsc(Status.OPEN);
        assertEquals(2, result.size());
        assertEquals("t2", result.get(0).getTitle());
        assertEquals("t1", result.get(1).getTitle());
    }

    @Test
    void findByPriorityAndStatusNotOrderByTargetDateAsc() {
        saveTask("high", LocalDate.of(2026, 12, 5), Status.OPEN, Priority.P1_HIGH);
        saveTask("low", LocalDate.of(2026, 12, 1), Status.OPEN, Priority.P3_LOW);
        saveTask("done", LocalDate.of(2026, 12, 1), Status.DONE, Priority.P1_HIGH);
        entityManager.flush();

        List<Task> result = taskRepository.findByPriorityAndStatusNotOrderByTargetDateAsc(Priority.P1_HIGH, Status.DONE);
        assertEquals(1, result.size());
        assertEquals("high", result.get(0).getTitle());
    }

    @Test
    void findByTargetDateAndStatusNotOrderByPriorityDescTargetDateAsc() {
        saveTask("today-low", LocalDate.of(2026, 12, 5), Status.OPEN, Priority.P3_LOW);
        saveTask("today-high", LocalDate.of(2026, 12, 5), Status.OPEN, Priority.P1_HIGH);
        saveTask("tomorrow-high", LocalDate.of(2026, 12, 6), Status.OPEN, Priority.P1_HIGH);
        entityManager.flush();

        List<Task> result = taskRepository.findByTargetDateAndStatusNotOrderByPriorityDescTargetDateAsc(
                LocalDate.of(2026, 12, 5), Status.DONE);
        assertEquals(2, result.size());
        assertEquals("today-high", result.get(0).getTitle());
        assertEquals("today-low", result.get(1).getTitle());
    }

    @Test
    void findOverdueTasks() {
        saveTask("overdue", LocalDate.of(2020, 1, 1), Status.OPEN, Priority.P1_HIGH);
        saveTask("future", LocalDate.of(2030, 1, 1), Status.OPEN, Priority.P1_HIGH);
        saveTask("done-overdue", LocalDate.of(2020, 1, 1), Status.DONE, Priority.P1_HIGH);
        entityManager.flush();

        List<Task> result = taskRepository.findOverdueTasks(LocalDate.of(2026, 12, 5), Status.DONE);
        assertEquals(1, result.size());
        assertEquals("overdue", result.get(0).getTitle());
    }

    @Test
    void countByStatus() {
        saveTask("a", LocalDate.of(2026, 12, 1), Status.OPEN, Priority.P3_LOW);
        saveTask("b", LocalDate.of(2026, 12, 1), Status.OPEN, Priority.P3_LOW);
        saveTask("c", LocalDate.of(2026, 12, 1), Status.DONE, Priority.P3_LOW);
        entityManager.flush();

        assertEquals(2, taskRepository.countByStatus(Status.OPEN));
        assertEquals(1, taskRepository.countByStatus(Status.DONE));
    }

    @Test
    void countByPriorityAndStatusNot() {
        saveTask("high-open", LocalDate.of(2026, 12, 1), Status.OPEN, Priority.P1_HIGH);
        saveTask("low-open", LocalDate.of(2026, 12, 1), Status.OPEN, Priority.P3_LOW);
        saveTask("high-done", LocalDate.of(2026, 12, 1), Status.DONE, Priority.P1_HIGH);
        entityManager.flush();

        assertEquals(1, taskRepository.countByPriorityAndStatusNot(Priority.P1_HIGH, Status.DONE));
        assertEquals(2, taskRepository.countByPriorityAndStatusNot(Priority.P3_LOW, Status.DONE));
    }

    @Test
    void countByTargetDateBetweenAndStatusNot() {
        saveTask("in-range", LocalDate.of(2026, 12, 3), Status.OPEN, Priority.P3_LOW);
        saveTask("out-of-range", LocalDate.of(2026, 12, 10), Status.OPEN, Priority.P3_LOW);
        saveTask("done-in-range", LocalDate.of(2026, 12, 3), Status.DONE, Priority.P3_LOW);
        entityManager.flush();

        long count = taskRepository.countByTargetDateBetweenAndStatusNot(
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 5), Status.DONE);
        assertEquals(1, count);
    }

    @Test
    void countByTargetDateIsNullAndStatusNot() {
        saveTask("no-date", null, Status.OPEN, Priority.P3_LOW);
        saveTask("has-date", LocalDate.of(2026, 12, 1), Status.OPEN, Priority.P3_LOW);
        entityManager.flush();

        assertEquals(1, taskRepository.countByTargetDateIsNullAndStatusNot(Status.DONE));
    }
}
