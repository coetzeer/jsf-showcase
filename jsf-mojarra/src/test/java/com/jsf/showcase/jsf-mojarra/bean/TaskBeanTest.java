package com.jsf.showcase.mojarra.bean;

import com.jsf.showcase.mojarra.entity.EntryType;
import com.jsf.showcase.mojarra.entity.Status;
import com.jsf.showcase.mojarra.entity.Task;
import com.jsf.showcase.mojarra.entity.TaskList;
import com.jsf.showcase.mojarra.entity.Tag;
import com.jsf.showcase.mojarra.repository.TaskListRepository;
import com.jsf.showcase.mojarra.repository.TaskRepository;
import com.jsf.showcase.mojarra.repository.TagRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskBeanTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private TaskListRepository taskListRepository;

    @Mock
    private TagRepository tagRepository;

    @InjectMocks
    private TaskBean taskBean;

    @Test
    void viewTaskReturnsNavigationString() {
        String result = taskBean.viewTask(42L);
        assertEquals("task-detail?faces-redirect=true&id=42", result);
    }

    @Test
    void editTaskReturnsNavigationString() {
        String result = taskBean.editTask(7L);
        assertEquals("task-edit?faces-redirect=true&id=7", result);
    }

    @Test
    void createTaskReturnsNavigationString() {
        assertEquals("task-edit?faces-redirect=true", taskBean.createTask());
    }

    @Test
    void loadTaskSetsTask() {
        Task task = new Task("T");
        task.setId(1L);
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));

        taskBean.loadTask(1L);

        assertSame(task, taskBean.getTask());
        assertEquals(1L, taskBean.getTaskId());
    }

    @Test
    void loadTaskNullIdDoesNothing() {
        taskBean.loadTask(null);
        assertNull(taskBean.getTaskId());
    }

    @Test
    void saveTaskNewTaskSetsDefaults() {
        Task task = new Task("New");
        taskBean.setTask(task);
        when(taskRepository.save(any(Task.class))).thenAnswer(inv -> {
            Task t = inv.getArgument(0);
            t.setId(100L);
            return t;
        });

        String result = taskBean.saveTask();

        assertEquals(Status.OPEN, task.getStatus());
        assertEquals(0, task.getPosition());
        assertEquals("task-detail?faces-redirect=true&id=100", result);
    }

    @Test
    void saveTaskNullDoesNothing() {
        taskBean.setTask(null);
        assertNull(taskBean.saveTask());
    }

    @Test
    void deleteTaskRemovesAndNavigates() {
        Task task = new Task("T");
        task.setId(5L);
        String result = taskBean.deleteTask(task);
        assertEquals("dashboard?faces-redirect=true", result);
        verify(taskRepository).delete(task);
    }

    @Test
    void deleteTaskNullIdDoesNothing() {
        Task task = new Task("T");
        assertNull(taskBean.deleteTask(task));
        verify(taskRepository, never()).delete(any());
    }

    @Test
    void toggleCompleteSwitchesStatus() {
        Task task = new Task("T");
        task.setId(3L);
        task.setStatus(Status.OPEN);
        when(taskRepository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));
        when(taskRepository.findById(3L)).thenReturn(Optional.of(task));

        taskBean.toggleComplete(task);

        assertEquals(Status.DONE, task.getStatus());
        verify(taskRepository).save(task);
    }

    @Test
    void startProgressSetsInProgress() {
        Task task = new Task("T");
        task.setId(3L);
        when(taskRepository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));
        when(taskRepository.findById(3L)).thenReturn(Optional.of(task));

        taskBean.startProgress(task);

        assertEquals(Status.IN_PROGRESS, task.getStatus());
        verify(taskRepository).save(task);
    }

    @Test
    void markBlockedSetsBlocked() {
        Task task = new Task("T");
        task.setId(3L);
        when(taskRepository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));
        when(taskRepository.findById(3L)).thenReturn(Optional.of(task));

        taskBean.markBlocked(task);

        assertEquals(Status.BLOCKED, task.getStatus());
        verify(taskRepository).save(task);
    }

    @Test
    void migrateTaskSetsMigratedAndTomorrow() {
        Task task = new Task("T");
        task.setId(3L);
        when(taskRepository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));

        String result = taskBean.migrateTask(task);

        assertEquals(Status.MIGRATED, task.getStatus());
        assertEquals(LocalDate.now().plusDays(1), task.getTargetDate());
        assertEquals("bujo/daily?faces-redirect=true", result);
    }

    @Test
    void duplicateTaskCreatesCopy() {
        Task original = new Task("Original");
        original.setId(1L);
        original.setDescription("desc");
        original.setPriority(com.jsf.showcase.mojarra.entity.Priority.P1_HIGH);
        original.setEntryType(EntryType.TASK);
        original.setTargetDate(LocalDate.of(2026, 12, 1));
        when(taskRepository.save(any(Task.class))).thenAnswer(inv -> {
            Task copy = inv.getArgument(0);
            copy.setId(42L);
            return copy;
        });

        String result = taskBean.duplicateTask(original);

        assertNotNull(result);
        assertTrue(result.contains("id=42"));
        verify(taskRepository).save(argThat(c -> "Original (Copy)".equals(c.getTitle())));
    }
}
