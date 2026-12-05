package com.jsf.showcase.icefaces.bean;

import com.jsf.showcase.icefaces.entity.EntryType;
import com.jsf.showcase.icefaces.entity.Priority;
import com.jsf.showcase.icefaces.entity.Status;
import com.jsf.showcase.icefaces.entity.Task;
import com.jsf.showcase.icefaces.entity.TaskList;
import com.jsf.showcase.icefaces.entity.Tag;
import com.jsf.showcase.icefaces.repository.TaskListRepository;
import com.jsf.showcase.icefaces.repository.TaskRepository;
import com.jsf.showcase.icefaces.repository.TagRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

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
        String result = taskBean.viewTask(7L);
        assertEquals("task-detail?faces-redirect=true&id=7", result);
    }

    @Test
    void editTaskReturnsNavigationString() {
        String result = taskBean.editTask(3L);
        assertEquals("task-edit?faces-redirect=true&id=3", result);
    }

    @Test
    void createTaskReturnsNavigationString() {
        String result = taskBean.createTask();
        assertEquals("task-edit?faces-redirect=true", result);
    }

    @Test
    void loadTaskLoadsFoundTask() {
        Task task = new Task("T");
        task.setId(4L);
        when(taskRepository.findById(4L)).thenReturn(Optional.of(task));

        taskBean.loadTask(4L);

        assertSame(task, taskBean.getTask());
        assertEquals(Long.valueOf(4L), taskBean.getTaskId());
    }

    @Test
    void loadTaskWithNullIdDoesNothing() {
        taskBean.loadTask(null);
        assertNull(taskBean.getTask());
        assertNull(taskBean.getTaskId());
    }

    @Test
    void saveTaskSavesNewTaskWithDefaults() {
        Task task = new Task("New Task");
        taskBean.setTask(task);
        when(taskListRepository.findAllByOrderBySortOrderAsc()).thenReturn(List.of());
        when(taskRepository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));

        String result = taskBean.saveTask();

        assertEquals(Status.OPEN, task.getStatus());
        assertEquals(0, task.getPosition());
        assertEquals("task-detail?faces-redirect=true&id=" + task.getId(), result);
        verify(taskRepository).save(task);
    }

    @Test
    void saveTaskReturnsNullWhenTaskIsNull() {
        taskBean.setTask(null);
        assertNull(taskBean.saveTask());
    }

    @Test
    void deleteTaskDeletesAndReturnsDashboard() {
        Task task = new Task("T");
        task.setId(6L);

        String result = taskBean.deleteTask(task);

        assertEquals("dashboard?faces-redirect=true", result);
        verify(taskRepository).delete(task);
    }

    @Test
    void deleteTaskReturnsNullWhenTaskNull() {
        assertNull(taskBean.deleteTask(null));
    }

    @Test
    void deleteTaskReturnsNullWhenTaskHasNoId() {
        assertNull(taskBean.deleteTask(new Task("T")));
    }

    @Test
    void toggleCompleteFlipsStatus() {
        Task task = new Task("T");
        task.setId(1L);
        task.setStatus(Status.OPEN);
        when(taskRepository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));

        String result = taskBean.toggleComplete(task);

        assertEquals(Status.DONE, task.getStatus());
        assertNull(result);
        verify(taskRepository).save(task);
    }

    @Test
    void startProgressSetsInProgress() {
        Task task = new Task("T");
        task.setId(1L);
        task.setStatus(Status.OPEN);
        when(taskRepository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));

        taskBean.startProgress(task);

        assertEquals(Status.IN_PROGRESS, task.getStatus());
        verify(taskRepository).save(task);
    }

    @Test
    void markBlockedSetsBlocked() {
        Task task = new Task("T");
        task.setId(1L);
        task.setStatus(Status.OPEN);
        when(taskRepository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));

        taskBean.markBlocked(task);

        assertEquals(Status.BLOCKED, task.getStatus());
        verify(taskRepository).save(task);
    }

    @Test
    void migrateTaskSetsMigratedAndTomorrow() {
        Task task = new Task("T");
        task.setId(1L);
        when(taskRepository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));

        String result = taskBean.migrateTask(task);

        assertEquals(Status.MIGRATED, task.getStatus());
        assertEquals(java.time.LocalDate.now().plusDays(1), task.getTargetDate());
        assertEquals("bujo/daily?faces-redirect=true", result);
        verify(taskRepository).save(task);
    }

    @Test
    void duplicateTaskCreatesCopy() {
        Task original = new Task("Original");
        original.setId(1L);
        original.setDescription("desc");
        original.setPriority(Priority.P1_HIGH);
        original.setEntryType(EntryType.TASK);
        when(taskRepository.save(any(Task.class))).thenAnswer(inv -> {
            Task copy = inv.getArgument(0);
            copy.setId(9L);
            return copy;
        });

        String result = taskBean.duplicateTask(original);

        assertNotNull(result);
        assertTrue(result.contains("id=9"));
        verify(taskRepository).save(argThat(c -> "Original (Copy)".equals(c.getTitle())
                && Status.OPEN == c.getStatus()
                && Priority.P1_HIGH == c.getPriority()));
    }

    @Test
    void goBackReturnsDashboard() {
        assertEquals("dashboard?faces-redirect=true", taskBean.goBack());
    }
}
