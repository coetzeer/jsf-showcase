package com.jsf.showcase.icefaces.bean;

import com.jsf.showcase.icefaces.entity.EntryType;
import com.jsf.showcase.icefaces.entity.Priority;
import com.jsf.showcase.icefaces.entity.Status;
import com.jsf.showcase.icefaces.entity.Task;
import com.jsf.showcase.icefaces.entity.TaskList;
import com.jsf.showcase.icefaces.repository.TaskListRepository;
import com.jsf.showcase.icefaces.repository.TaskRepository;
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
        when(taskRepository.findByPriorityAndStatusNotOrderByTargetDateAsc(any(Priority.class), any(Status.class)))
                .thenReturn(List.of());
        when(taskRepository.findByTargetDateAndStatusNotOrderByPriorityDescTargetDateAsc(any(LocalDate.class), any(Status.class)))
                .thenReturn(List.of());
        when(taskRepository.findOverdueTasks(any(LocalDate.class), any(Status.class))).thenReturn(List.of());
        when(taskRepository.findByStatusOrderByUpdatedAtDesc(any(Status.class))).thenReturn(List.of());
        when(taskRepository.count()).thenReturn(10L);
        when(taskRepository.countByStatus(any(Status.class))).thenReturn(4L);

        dashboardBean.loadDashboardData();

        assertNotNull(dashboardBean.getHighPriorityTasks());
        assertNotNull(dashboardBean.getDueTodayTasks());
        assertNotNull(dashboardBean.getOverdueTasks());
        assertNotNull(dashboardBean.getInProgressTasks());
        assertNotNull(dashboardBean.getTomorrowTasks());
        assertNotNull(dashboardBean.getAllLists());
        assertEquals(10, dashboardBean.getTotalTasks());
        assertEquals(4, dashboardBean.getCompletedTasks());
        assertEquals(6, dashboardBean.getActiveTasksCount());
    }

    @Test
    void getCompletionRateReturnsZeroWhenNoTasks() {
        when(taskRepository.count()).thenReturn(0L);
        dashboardBean.loadDashboardData();
        assertEquals("0%", dashboardBean.getCompletionRate());
    }

    @Test
    void getCompletionRateCalculatesPercentage() {
        when(taskRepository.count()).thenReturn(10L);
        when(taskRepository.countByStatus(any(Status.class))).thenReturn(7L);
        dashboardBean.loadDashboardData();
        assertEquals("70%", dashboardBean.getCompletionRate());
    }

    @Test
    void quickAddTaskIgnoresBlankTitle() {
        dashboardBean.quickAddTask("   ");
        verify(taskRepository, never()).save(any());
    }

    @Test
    void quickAddTaskCreatesAndSavesTask() {
        dashboardBean.quickAddTask("  New Task  ");
        verify(taskRepository).save(argThat(t -> "New Task".equals(t.getTitle())
                && Priority.P3_LOW == t.getPriority()
                && Status.OPEN == t.getStatus()));
    }

    @Test
    void initCallsLoadDashboardData() {
        when(taskListRepository.findAllByOrderBySortOrderAsc()).thenReturn(List.of());
        when(taskRepository.findByPriorityAndStatusNotOrderByTargetDateAsc(any(Priority.class), any(Status.class)))
                .thenReturn(List.of());
        when(taskRepository.findByTargetDateAndStatusNotOrderByPriorityDescTargetDateAsc(any(LocalDate.class), any(Status.class)))
                .thenReturn(List.of());
        when(taskRepository.findOverdueTasks(any(LocalDate.class), any(Status.class))).thenReturn(List.of());
        when(taskRepository.findByStatusOrderByUpdatedAtDesc(any(Status.class))).thenReturn(List.of());
        when(taskRepository.count()).thenReturn(0L);
        when(taskRepository.countByStatus(any(Status.class))).thenReturn(0L);

        dashboardBean.init();

        assertNotNull(dashboardBean.getAllLists());
    }
}
