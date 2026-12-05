package com.jsf.showcase.butterfaces.bean;

import com.jsf.showcase.butterfaces.entity.Status;
import com.jsf.showcase.butterfaces.entity.Task;
import com.jsf.showcase.butterfaces.repository.TaskRepository;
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
class KanbanBeanTest {

    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private KanbanBean kanbanBean;

    @Test
    void loadColumnsPopulatesAllFour() {
        when(taskRepository.findByStatusOrderByPositionAsc(Status.OPEN)).thenReturn(List.of());
        when(taskRepository.findByStatusOrderByPositionAsc(Status.IN_PROGRESS)).thenReturn(List.of());
        when(taskRepository.findByStatusOrderByPositionAsc(Status.BLOCKED)).thenReturn(List.of());
        when(taskRepository.findByStatusOrderByPositionAsc(Status.DONE)).thenReturn(List.of());

        kanbanBean.loadColumns();

        assertNotNull(kanbanBean.getOpenTasks());
        assertNotNull(kanbanBean.getInProgressTasks());
        assertNotNull(kanbanBean.getBlockedTasks());
        assertNotNull(kanbanBean.getDoneTasks());
    }

    @Test
    void selectTaskStoresTask() {
        Task task = new Task("T");
        kanbanBean.selectTask(task);
        assertSame(task, kanbanBean.getSelectedTask());
    }

    @Test
    void moveTaskUpdatesStatusAndPosition() {
        Task task = new Task("T");
        task.setId(1L);
        when(taskRepository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));
        when(taskRepository.findByStatusOrderByPositionAsc(any(Status.class))).thenReturn(List.of());

        kanbanBean.moveTask(task, Status.DONE, 3);

        assertEquals(Status.DONE, task.getStatus());
        assertEquals(3, task.getPosition());
        verify(taskRepository).save(task);
    }

    @Test
    void onTaskDropUpdatesExistingTask() {
        Task task = new Task("T");
        task.setId(1L);
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));
        when(taskRepository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));
        when(taskRepository.findByStatusOrderByPositionAsc(any(Status.class))).thenReturn(List.of());

        kanbanBean.onTaskDrop(1L, "DONE", 2);

        assertEquals(Status.DONE, task.getStatus());
        assertEquals(2, task.getPosition());
        verify(taskRepository).save(task);
    }

    @Test
    void onTaskDropIgnoresMissingTask() {
        when(taskRepository.findById(99L)).thenReturn(Optional.empty());

        kanbanBean.onTaskDrop(99L, "DONE", 2);

        verify(taskRepository, never()).save(any());
    }

    @Test
    void updateTaskPositionsSetsSequentialPositions() {
        Task t1 = new Task("A");
        Task t2 = new Task("B");
        when(taskRepository.saveAll(anyList())).thenAnswer(inv -> inv.getArgument(0));

        kanbanBean.updateTaskPositions(List.of(t1, t2));

        assertEquals(0, t1.getPosition());
        assertEquals(1, t2.getPosition());
        verify(taskRepository).saveAll(List.of(t1, t2));
    }
}
