package com.jsf.showcase.bootsfaces.bean;

import com.jsf.showcase.bootsfaces.entity.EntryType;
import com.jsf.showcase.bootsfaces.entity.Horizon;
import com.jsf.showcase.bootsfaces.entity.Priority;
import com.jsf.showcase.bootsfaces.entity.Status;
import com.jsf.showcase.bootsfaces.entity.Task;
import com.jsf.showcase.bootsfaces.entity.TaskList;
import com.jsf.showcase.bootsfaces.repository.TaskListRepository;
import com.jsf.showcase.bootsfaces.repository.TaskRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DashboardBeanTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private TaskListRepository taskListRepository;

    @InjectMocks
    private DashboardBean dashboardBean;

    @Test
    void loadDashboardDataPopulatesAllSections() {
        when(taskListRepository.findAllByOrderBySortOrderAsc()).thenReturn(List.of());
        when(taskRepository.findByPriorityAndStatusNotOrderByTargetDateAsc(Priority.P1_HIGH, Status.DONE))
                .thenReturn(List.of());
        when(taskRepository.findByTargetDateAndStatusNotOrderByPriorityDescTargetDateAsc(any(), any(Status.class)))
                .thenReturn(List.of());
        when(taskRepository.findOverdueTasks(any(LocalDate.class), any(Status.class))).thenReturn(List.of());
        when(taskRepository.findByStatusOrderByUpdatedAtDesc(Status.IN_PROGRESS)).thenReturn(List.of());
        when(taskRepository.count()).thenReturn(0L);
        when(taskRepository.countByStatus(Status.DONE)).thenReturn(0L);

        dashboardBean.loadDashboardData();

        assertNotNull(dashboardBean.getAllLists());
        assertNotNull(dashboardBean.getHighPriorityTasks());
        assertNotNull(dashboardBean.getDueTodayTasks());
        assertNotNull(dashboardBean.getOverdueTasks());
        assertNotNull(dashboardBean.getInProgressTasks());
        assertNotNull(dashboardBean.getTomorrowTasks());
        assertEquals("0%", dashboardBean.getCompletionRate());
        assertEquals(0, dashboardBean.getActiveTasksCount());
    }

    @Test
    void quickAddTaskCreatesAndSavesTask() {
        when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> invocation.getArgument(0));

        dashboardBean.quickAddTask("New task");

        verify(taskRepository).save(argThat(task -> "New task".equals(task.getTitle())));
    }

    @Test
    void quickAddTaskIgnoresBlankTitle() {
        dashboardBean.quickAddTask("   ");
        dashboardBean.quickAddTask(null);
        verify(taskRepository, never()).save(any());
    }

    @Test
    void completionRateZeroWhenNoTasks() {
        assertEquals("0%", dashboardBean.getCompletionRate());
    }

    @Test
    void completionRateCalculatesPercentage() {
        when(taskListRepository.findAllByOrderBySortOrderAsc()).thenReturn(List.of());
        when(taskRepository.findByPriorityAndStatusNotOrderByTargetDateAsc(Priority.P1_HIGH, Status.DONE))
                .thenReturn(List.of());
        when(taskRepository.findByTargetDateAndStatusNotOrderByPriorityDescTargetDateAsc(any(LocalDate.class), any(Status.class)))
                .thenReturn(List.of());
        when(taskRepository.findOverdueTasks(any(LocalDate.class), any(Status.class))).thenReturn(List.of());
        when(taskRepository.findByStatusOrderByUpdatedAtDesc(Status.IN_PROGRESS)).thenReturn(List.of());
        when(taskRepository.count()).thenReturn(10L);
        when(taskRepository.countByStatus(Status.DONE)).thenReturn(3L);

        dashboardBean.loadDashboardData();

        assertEquals("30%", dashboardBean.getCompletionRate());
    }
}
