package com.jsf.showcase.butterfaces.bean;

import com.jsf.showcase.butterfaces.entity.EntryType;
import com.jsf.showcase.butterfaces.entity.Horizon;
import com.jsf.showcase.butterfaces.entity.Priority;
import com.jsf.showcase.butterfaces.entity.Status;
import com.jsf.showcase.butterfaces.entity.Task;
import com.jsf.showcase.butterfaces.entity.TaskList;
import com.jsf.showcase.butterfaces.entity.Tag;
import com.jsf.showcase.butterfaces.repository.TaskListRepository;
import com.jsf.showcase.butterfaces.repository.TaskRepository;
import com.jsf.showcase.butterfaces.repository.TagRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;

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
    void prepareCreateTaskSetsDefaults() {
        taskBean.prepareCreateTask();

        assertFalse(taskBean.isEditingTask());
        assertNotNull(taskBean.getCurrentTask());
        assertEquals(Status.OPEN, taskBean.getCurrentTask().getStatus());
        assertEquals(Priority.P3_LOW, taskBean.getCurrentTask().getPriority());
        assertEquals(EntryType.TASK, taskBean.getCurrentTask().getEntryType());
        assertEquals(LocalDate.now(), taskBean.getCurrentTask().getTargetDate());
    }

    @Test
    void editTaskSetsEditingAndCurrentTask() {
        Task task = new Task("T");
        task.setId(5L);

        taskBean.editTask(task);

        assertTrue(taskBean.isEditingTask());
        assertSame(task, taskBean.getCurrentTask());
    }

    @Test
    void viewTaskLoadsTask() {
        Task task = new Task("T");
        task.setId(3L);
        when(taskRepository.findById(3L)).thenReturn(java.util.Optional.of(task));

        taskBean.viewTask(3L);

        assertSame(task, taskBean.getCurrentTask());
        assertFalse(taskBean.isEditingTask());
    }

    @Test
    void saveTaskTrimsTitleAndSaves() {
        Task task = new Task("  New Task  ");
        taskBean.setCurrentTask(task);
        taskBean.setEditingTask(false);
        when(taskRepository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));

        taskBean.saveTask();

        assertEquals("New Task", task.getTitle());
        assertNotNull(task.getCreatedAt());
        assertNotNull(task.getUpdatedAt());
        verify(taskRepository).save(task);
    }

    @Test
    void saveTaskIgnoresBlankTitle() {
        taskBean.getCurrentTask().setTitle("   ");
        taskBean.saveTask();
        verify(taskRepository, never()).save(any());
    }

    @Test
    void deleteTaskRemovesTask() {
        Task task = new Task("T");
        task.setId(4L);
        taskBean.deleteTask(task);
        verify(taskRepository).delete(task);
    }

    @Test
    void completeTaskSetsDoneAndCompletedAt() {
        Task task = new Task("T");
        when(taskRepository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));

        taskBean.completeTask(task);

        assertEquals(Status.DONE, task.getStatus());
        assertNotNull(task.getCompletedAt());
        verify(taskRepository).save(task);
    }

    @Test
    void reopenTaskSetsOpenAndClearsCompletedAt() {
        Task task = new Task("T");
        task.setStatus(Status.DONE);
        task.setCompletedAt(LocalDateTime.now());
        when(taskRepository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));

        taskBean.reopenTask(task);

        assertEquals(Status.OPEN, task.getStatus());
        assertNull(task.getCompletedAt());
        verify(taskRepository).save(task);
    }

    @Test
    void setHorizonUpdatesTask() {
        Task task = new Task("T");
        when(taskRepository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));

        taskBean.setHorizon(task, Horizon.WEEKLY);

        assertEquals(Horizon.WEEKLY, task.getHorizon());
        verify(taskRepository).save(task);
    }

    @Test
    void addTagAddsToCurrentTask() {
        Task task = new Task("T");
        taskBean.setCurrentTask(task);
        Tag tag = new Tag("urgent");
        when(taskRepository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));

        taskBean.addTag(tag);

        assertTrue(task.getTags().contains(tag));
        verify(taskRepository).save(task);
    }

    @Test
    void removeTagRemovesFromCurrentTask() {
        Task task = new Task("T");
        Tag tag = new Tag("urgent");
        task.addTag(tag);
        taskBean.setCurrentTask(task);
        when(taskRepository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));

        taskBean.removeTag(tag);

        assertFalse(task.getTags().contains(tag));
        verify(taskRepository).save(task);
    }

    @Test
    void gettersReturnEnumValues() {
        assertEquals(3, taskBean.getPriorities().length);
        assertEquals(5, taskBean.getStatuses().length);
        assertEquals(3, taskBean.getEntryTypes().length);
        assertEquals(4, taskBean.getHorizons().length);
    }
}
