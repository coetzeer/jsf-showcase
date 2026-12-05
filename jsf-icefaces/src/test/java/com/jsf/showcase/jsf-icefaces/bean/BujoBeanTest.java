package com.jsf.showcase.icefaces.bean;

import com.jsf.showcase.icefaces.entity.EntryType;
import com.jsf.showcase.icefaces.entity.Status;
import com.jsf.showcase.icefaces.entity.Task;
import com.jsf.showcase.icefaces.entity.TaskList;
import com.jsf.showcase.icefaces.entity.Tag;
import com.jsf.showcase.icefaces.repository.TaskRepository;
import com.jsf.showcase.icefaces.repository.TaskListRepository;
import com.jsf.showcase.icefaces.repository.TagRepository;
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
class BujoBeanTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private TaskListRepository taskListRepository;

    @Mock
    private TagRepository tagRepository;

    @InjectMocks
    private BujoBean bujoBean;

    @Test
    void initLoadsDailyAndMonthly() {
        when(taskRepository.findByTargetDateAndEntryTypeAndStatusNotOrderByPriorityDesc(
                any(LocalDate.class), any(EntryType.class), any(Status.class))).thenReturn(List.of());
        when(taskRepository.findByTargetDateAndEntryTypeAndStatusNotOrderByStartDateAsc(
                any(LocalDate.class), any(EntryType.class), any(Status.class))).thenReturn(List.of());
        when(taskRepository.findByTargetDateAndEntryTypeAndStatusNotOrderByCreatedAtDesc(
                any(LocalDate.class), any(EntryType.class), any(Status.class))).thenReturn(List.of());
        when(taskRepository.findByTargetDateAndStatusOrderByCreatedAtDesc(any(LocalDate.class), any(Status.class)))
                .thenReturn(List.of());
        when(taskRepository.findByTargetDateAndStatusInOrderByPriorityDesc(any(LocalDate.class), anyList()))
                .thenReturn(List.of());
        when(taskRepository.findByTargetDateBetweenOrderByPriorityDescTargetDateAsc(any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(List.of());
        when(taskRepository.findByTargetDateAfterOrderByTargetDateAsc(any(LocalDate.class))).thenReturn(List.of());
        when(taskListRepository.findAllByOrderBySortOrderAsc()).thenReturn(List.of());
        when(tagRepository.findAllByOrderByNameAsc()).thenReturn(List.of());

        bujoBean.init();

        assertNotNull(bujoBean.getTodayTasks());
        assertNotNull(bujoBean.getMonthlyTasks());
        assertNotNull(bujoBean.getCalendarDays());
    }

    @Test
    void loadDailyPopulatesAllLists() {
        when(taskRepository.findByTargetDateAndEntryTypeAndStatusNotOrderByPriorityDesc(
                any(LocalDate.class), any(EntryType.class), any(Status.class))).thenReturn(List.of());
        when(taskRepository.findByTargetDateAndEntryTypeAndStatusNotOrderByStartDateAsc(
                any(LocalDate.class), any(EntryType.class), any(Status.class))).thenReturn(List.of());
        when(taskRepository.findByTargetDateAndEntryTypeAndStatusNotOrderByCreatedAtDesc(
                any(LocalDate.class), any(EntryType.class), any(Status.class))).thenReturn(List.of());
        when(taskRepository.findByTargetDateAndStatusOrderByCreatedAtDesc(any(LocalDate.class), any(Status.class)))
                .thenReturn(List.of());
        when(taskRepository.findByTargetDateAndStatusInOrderByPriorityDesc(any(LocalDate.class), anyList()))
                .thenReturn(List.of());

        bujoBean.loadDaily();

        assertNotNull(bujoBean.getTodayTasks());
        assertNotNull(bujoBean.getTodayEvents());
        assertNotNull(bujoBean.getTodayNotes());
        assertNotNull(bujoBean.getMigratedTasks());
        assertNotNull(bujoBean.getIncompleteTasks());
    }

    @Test
    void loadMonthlyPopulatesMonthlyAndFuture() {
        when(taskRepository.findByTargetDateBetweenOrderByPriorityDescTargetDateAsc(any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(List.of());
        when(taskRepository.findByTargetDateAfterOrderByTargetDateAsc(any(LocalDate.class))).thenReturn(List.of());

        bujoBean.loadMonthly();

        assertNotNull(bujoBean.getMonthlyTasks());
        assertNotNull(bujoBean.getFutureTasks());
        assertNotNull(bujoBean.getCalendarDays());
        assertNotNull(bujoBean.getDayHeaders());
    }

    @Test
    void toggleViewFlipsShowListView() {
        assertFalse(bujoBean.isShowListView());
        bujoBean.toggleView();
        assertTrue(bujoBean.isShowListView());
        bujoBean.toggleView();
        assertFalse(bujoBean.isShowListView());
    }

    @Test
    void toggleTaskCompleteFlipsStatus() {
        Task task = new Task("T");
        task.setStatus(Status.OPEN);
        when(taskRepository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));
        when(taskRepository.findByTargetDateAndEntryTypeAndStatusNotOrderByPriorityDesc(
                any(LocalDate.class), any(EntryType.class), any(Status.class))).thenReturn(List.of());
        when(taskRepository.findByTargetDateAndEntryTypeAndStatusNotOrderByStartDateAsc(
                any(LocalDate.class), any(EntryType.class), any(Status.class))).thenReturn(List.of());
        when(taskRepository.findByTargetDateAndEntryTypeAndStatusNotOrderByCreatedAtDesc(
                any(LocalDate.class), any(EntryType.class), any(Status.class))).thenReturn(List.of());
        when(taskRepository.findByTargetDateAndStatusOrderByCreatedAtDesc(any(LocalDate.class), any(Status.class)))
                .thenReturn(List.of());
        when(taskRepository.findByTargetDateAndStatusInOrderByPriorityDesc(any(LocalDate.class), anyList()))
                .thenReturn(List.of());

        bujoBean.toggleTaskComplete(task);

        assertEquals(Status.DONE, task.getStatus());
        verify(taskRepository).save(task);
    }

    @Test
    void migrateTaskSetsMigratedAndTomorrow() {
        Task task = new Task("T");
        when(taskRepository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));
        when(taskRepository.findByTargetDateAndEntryTypeAndStatusNotOrderByPriorityDesc(
                any(LocalDate.class), any(EntryType.class), any(Status.class))).thenReturn(List.of());
        when(taskRepository.findByTargetDateAndEntryTypeAndStatusNotOrderByStartDateAsc(
                any(LocalDate.class), any(EntryType.class), any(Status.class))).thenReturn(List.of());
        when(taskRepository.findByTargetDateAndEntryTypeAndStatusNotOrderByCreatedAtDesc(
                any(LocalDate.class), any(EntryType.class), any(Status.class))).thenReturn(List.of());
        when(taskRepository.findByTargetDateAndStatusOrderByCreatedAtDesc(any(LocalDate.class), any(Status.class)))
                .thenReturn(List.of());
        when(taskRepository.findByTargetDateAndStatusInOrderByPriorityDesc(any(LocalDate.class), anyList()))
                .thenReturn(List.of());

        bujoBean.migrateTask(task);

        assertEquals(Status.MIGRATED, task.getStatus());
        assertEquals(LocalDate.now().plusDays(1), task.getTargetDate());
        verify(taskRepository).save(task);
    }

    @Test
    void migrateToTomorrowSetsOpenAndTomorrow() {
        Task task = new Task("T");
        task.setStatus(Status.DONE);
        when(taskRepository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));

        bujoBean.migrateToTomorrow(task);

        assertEquals(LocalDate.now().plusDays(1), task.getTargetDate());
        assertEquals(Status.OPEN, task.getStatus());
        verify(taskRepository).save(task);
    }

    @Test
    void promoteToMonthlySetsOpenAndNullTargetDate() {
        Task task = new Task("T");
        task.setTargetDate(LocalDate.now());
        when(taskRepository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));

        bujoBean.promoteToMonthly(task);

        assertEquals(Status.OPEN, task.getStatus());
        assertNull(task.getTargetDate());
        verify(taskRepository).save(task);
    }

    @Test
    void discardTaskDeletesTask() {
        Task task = new Task("T");

        bujoBean.discardTask(task);

        verify(taskRepository).delete(task);
    }

    @Test
    void saveMonthlyTaskSavesNewTask() {
        Task newTask = new Task("Monthly");
        bujoBean.setNewMonthlyTask(newTask);
        when(taskRepository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));
        when(taskRepository.findByTargetDateBetweenOrderByPriorityDescTargetDateAsc(any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(List.of());
        when(taskRepository.findByTargetDateAfterOrderByTargetDateAsc(any(LocalDate.class))).thenReturn(List.of());

        bujoBean.saveMonthlyTask();

        assertEquals(EntryType.TASK, newTask.getEntryType());
        assertEquals(Status.OPEN, newTask.getStatus());
        verify(taskRepository).save(newTask);
    }

    @Test
    void completeCloseDayReloadsDaily() {
        when(taskRepository.findByTargetDateAndEntryTypeAndStatusNotOrderByPriorityDesc(
                any(LocalDate.class), any(EntryType.class), any(Status.class))).thenReturn(List.of());
        when(taskRepository.findByTargetDateAndEntryTypeAndStatusNotOrderByStartDateAsc(
                any(LocalDate.class), any(EntryType.class), any(Status.class))).thenReturn(List.of());
        when(taskRepository.findByTargetDateAndEntryTypeAndStatusNotOrderByCreatedAtDesc(
                any(LocalDate.class), any(EntryType.class), any(Status.class))).thenReturn(List.of());
        when(taskRepository.findByTargetDateAndStatusOrderByCreatedAtDesc(any(LocalDate.class), any(Status.class)))
                .thenReturn(List.of());
        when(taskRepository.findByTargetDateAndStatusInOrderByPriorityDesc(any(LocalDate.class), anyList()))
                .thenReturn(List.of());

        assertDoesNotThrow(bujoBean::completeCloseDay);
    }

    @Test
    void calendarDayHasTasks() {
        Task task = new Task("T");
        BujoBean.CalendarDay day = new BujoBean.CalendarDay(LocalDate.of(2026, 12, 5), true, List.of(task));
        assertEquals(5, day.getDayOfMonth());
        assertTrue(day.isCurrentMonth());
        assertTrue(day.hasTasks());
        assertEquals(1, day.getTaskCount());
    }

    @Test
    void calendarDayNoTasks() {
        BujoBean.CalendarDay day = new BujoBean.CalendarDay(LocalDate.of(2026, 12, 5), false);
        assertFalse(day.hasTasks());
        assertEquals(0, day.getTaskCount());
    }

    @Test
    void todayTaskCountReturnsZeroWhenNull() {
        assertEquals(0, bujoBean.getTodayTaskCount());
        assertEquals(0, bujoBean.getTodayEventCount());
        assertEquals(0, bujoBean.getTodayNoteCount());
    }

    @Test
    void getTodayDateFormatted() {
        String today = bujoBean.getTodayDate();
        assertTrue(today.contains(String.valueOf(LocalDate.now().getYear())));
    }

    @Test
    void getCurrentMonthNameAndYear() {
        assertNotNull(bujoBean.getCurrentMonthName());
        assertNotNull(bujoBean.getCurrentMonthYear());
    }

    @Test
    void newMonthlyTaskGetterSetter() {
        Task task = new Task("New");
        bujoBean.setNewMonthlyTask(task);
        assertSame(task, bujoBean.getNewMonthlyTask());
    }
}
