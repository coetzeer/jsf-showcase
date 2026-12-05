package com.jsf.showcase.butterfaces.bean;

import com.jsf.showcase.butterfaces.entity.EntryType;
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
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DashboardBeanTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private TaskListRepository taskListRepository;

    @Mock
    private TagRepository tagRepository;

    @InjectMocks
    private DashboardBean dashboardBean;

    @Test
    void loadDashboardPopulatesAllSections() {
        when(taskRepository.findByTargetDateAndEntryTypeAndStatusNotOrderByPriorityDesc(any(), any(), any(Status.class)))
                .thenReturn(List.of());
        when(taskRepository.findByTargetDateAndEntryTypeAndStatusNotOrderByStartDateAsc(any(), any(), any(Status.class)))
                .thenReturn(List.of());

        dashboardBean.loadDashboard();

        assertNotNull(dashboardBean.getHighPriorityTasks());
        assertNotNull(dashboardBean.getMediumPriorityTasks());
        assertNotNull(dashboardBean.getLowPriorityTasks());
        assertNotNull(dashboardBean.getTomorrowTasks());
    }

    @Test
    void countGettersDelegateToRepository() {
        when(taskRepository.countByTargetDateAndEntryTypeAndStatusNot(any(LocalDate.class), any(EntryType.class), any(Status.class)))
                .thenReturn(7L);
        when(taskRepository.countByPriorityAndStatusNot(Priority.P1_HIGH, Status.DONE)).thenReturn(3L);
        when(taskRepository.countByPriorityAndStatusNot(Priority.P2_MEDIUM, Status.DONE)).thenReturn(2L);
        when(taskRepository.countByPriorityAndStatusNot(Priority.P3_LOW, Status.DONE)).thenReturn(1L);

        assertEquals(7, dashboardBean.getTodayTaskCount());
        assertEquals(7, dashboardBean.getTomorrowTaskCount());
        assertEquals(3, dashboardBean.getHighPriorityCount());
        assertEquals(2, dashboardBean.getMediumPriorityCount());
        assertEquals(1, dashboardBean.getLowPriorityCount());
    }

    @Test
    void quickAddTaskAndExpandCollapseAreNoOps() {
        assertDoesNotThrow(dashboardBean::quickAddTask);
        assertDoesNotThrow(() -> dashboardBean.expandCollapse("high-priority"));
    }
}
