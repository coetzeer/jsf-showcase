package com.jsf.showcase.icefaces.reducedscope.bean;

import com.jsf.showcase.icefaces.reducedscope.model.TaskItem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GalleryBeanTest {

    private GalleryBean bean;

    @BeforeEach
    void setUp() {
        bean = new GalleryBean();
        bean.init();
    }

    @Test
    void initPopulatesThreeTasks() {
        List<TaskItem> tasks = bean.getTasks();
        assertEquals(3, tasks.size());
        assertEquals("Draft the weekly review", tasks.get(0).getTitle());
        assertEquals("Book the design critique", tasks.get(1).getTitle());
        assertEquals("Archive completed lists", tasks.get(2).getTitle());
    }

    @Test
    void addTaskWithBlankTitleDoesNothing() {
        try (MockedStatic<FacesContext> fc = mockStatic(FacesContext.class)) {
            FacesContext ctx = mock(FacesContext.class);
            fc.when(FacesContext::getCurrentInstance).thenReturn(ctx);
            bean.setNewTitle("   ");
            bean.addTask();
            assertEquals(3, bean.getTasks().size());
            verify(ctx, never()).addMessage(any(), any());
        }
    }

    @Test
    void addTaskAddsTaskAtTop() {
        try (MockedStatic<FacesContext> fc = mockStatic(FacesContext.class)) {
            FacesContext ctx = mock(FacesContext.class);
            fc.when(FacesContext::getCurrentInstance).thenReturn(ctx);
            bean.setNewTitle("New task");
            bean.setNewPriority("High");
            bean.setNewEstimate(5);
            bean.addTask();
            assertEquals(4, bean.getTasks().size());
            assertEquals("New task", bean.getTasks().get(0).getTitle());
            assertEquals("High", bean.getTasks().get(0).getPriority());
            assertEquals("Open", bean.getTasks().get(0).getStatus());
            assertEquals(5, bean.getTasks().get(0).getEstimate());
            verify(ctx).addMessage(any(), argThat(m -> m.getSummary().equals("Task added")));
        }
    }

    @Test
    void addTaskResetsFields() {
        try (MockedStatic<FacesContext> fc = mockStatic(FacesContext.class)) {
            FacesContext ctx = mock(FacesContext.class);
            fc.when(FacesContext::getCurrentInstance).thenReturn(ctx);
            bean.setNewTitle("Task");
            bean.setNewImportant(true);
            bean.addTask();
            assertNull(bean.getNewTitle());
            assertNull(bean.getNewNotes());
            assertFalse(bean.isNewImportant());
        }
    }

    @Test
    void toggleDoneFlipsStatus() {
        try (MockedStatic<FacesContext> fc = mockStatic(FacesContext.class)) {
            FacesContext ctx = mock(FacesContext.class);
            fc.when(FacesContext::getCurrentInstance).thenReturn(ctx);
            TaskItem task = bean.getTasks().get(0);
            assertEquals("Open", task.getStatus());
            bean.toggleDone(task);
            assertEquals("Done", task.getStatus());
            bean.toggleDone(task);
            assertEquals("Open", task.getStatus());
            verify(ctx, times(2)).addMessage(any(), any());
        }
    }

    @Test
    void toggleDoneIgnoresNull() {
        try (MockedStatic<FacesContext> fc = mockStatic(FacesContext.class)) {
            FacesContext ctx = mock(FacesContext.class);
            fc.when(FacesContext::getCurrentInstance).thenReturn(ctx);
            bean.toggleDone(null);
            assertEquals(3, bean.getTasks().size());
        }
    }

    @Test
    void deleteTaskRemovesTask() {
        try (MockedStatic<FacesContext> fc = mockStatic(FacesContext.class)) {
            FacesContext ctx = mock(FacesContext.class);
            fc.when(FacesContext::getCurrentInstance).thenReturn(ctx);
            TaskItem task = bean.getTasks().get(0);
            bean.deleteTask(task);
            assertEquals(2, bean.getTasks().size());
            assertFalse(bean.getTasks().contains(task));
            verify(ctx).addMessage(any(), argThat(m -> m.getSummary().equals("Task removed")));
        }
    }

    @Test
    void deleteTaskIgnoresNull() {
        try (MockedStatic<FacesContext> fc = mockStatic(FacesContext.class)) {
            FacesContext ctx = mock(FacesContext.class);
            fc.when(FacesContext::getCurrentInstance).thenReturn(ctx);
            bean.deleteTask(null);
            assertEquals(3, bean.getTasks().size());
        }
    }

    @Test
    void selectTaskSetsSelectedAndDetailsVisible() {
        TaskItem task = bean.getTasks().get(0);
        bean.selectTask(task);
        assertSame(task, bean.getSelectedTask());
        assertTrue(bean.isDetailsVisible());
    }

    @Test
    void selectTaskNullHidesDetails() {
        bean.selectTask(null);
        assertNull(bean.getSelectedTask());
        assertFalse(bean.isDetailsVisible());
    }

    @Test
    void openAndCloseDetailsToggleVisibility() {
        bean.openDetails();
        assertTrue(bean.isDetailsVisible());
        bean.closeDetails();
        assertFalse(bean.isDetailsVisible());
    }

    @Test
    void refreshIsNoOp() {
        assertDoesNotThrow(bean::refresh);
    }

    @Test
    void getVisibleTasksReturnsAllWhenSearchEmpty() {
        bean.setSearch("");
        assertEquals(3, bean.getVisibleTasks().size());
        bean.setSearch(null);
        assertEquals(3, bean.getVisibleTasks().size());
        bean.setSearch("   ");
        assertEquals(3, bean.getVisibleTasks().size());
    }

    @Test
    void getVisibleTasksFiltersByTitle() {
        bean.setSearch("weekly");
        List<TaskItem> result = bean.getVisibleTasks();
        assertEquals(1, result.size());
        assertEquals("Draft the weekly review", result.get(0).getTitle());
    }

    @Test
    void getVisibleTasksFiltersByNotes() {
        bean.setSearch("blockers");
        assertEquals(1, bean.getVisibleTasks().size());
        bean.setSearch("Weekly Review");
        assertEquals(1, bean.getVisibleTasks().size());
        bean.setSearch("nonexistent");
        assertEquals(0, bean.getVisibleTasks().size());
    }

    @Test
    void getCompletedAndOpenCounts() {
        assertEquals(1, bean.getCompletedCount());
        assertEquals(2, bean.getOpenCount());
        assertEquals(3, bean.getTasks().size());
    }

    @Test
    void getCompletionPercent() {
        assertEquals(33, bean.getCompletionPercent());
    }

    @Test
    void getCompletionPercentZeroWhenEmpty() {
        bean.getTasks().clear();
        assertEquals(0, bean.getCompletionPercent());
    }

    @Test
    void getPriorityOptions() {
        assertEquals(List.of("High", "Medium", "Low"), bean.getPriorityOptions());
    }

    @Test
    void gettersAndSetters() {
        bean.setNewTitle("t");
        bean.setNewPriority("High");
        bean.setNewImportant(true);
        bean.setNewEstimate(4);
        bean.setNewNotes("n");
        bean.setSearch("s");
        bean.setActiveTab(2);

        assertEquals("t", bean.getNewTitle());
        assertEquals("High", bean.getNewPriority());
        assertTrue(bean.isNewImportant());
        assertEquals(4, bean.getNewEstimate());
        assertEquals("n", bean.getNewNotes());
        assertEquals("s", bean.getSearch());
        assertEquals(2, bean.getActiveTab());
        assertNotNull(bean.getNewDueDate());
    }

    @Test
    void newDueDateDefaultsToTomorrow() {
        assertNotNull(bean.getNewDueDate());
        assertTrue(bean.getNewDueDate().after(new Date()));
    }
}
