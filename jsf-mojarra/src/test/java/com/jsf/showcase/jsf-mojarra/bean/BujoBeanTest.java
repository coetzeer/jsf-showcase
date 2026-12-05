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
    void loadDailyQueriesByEntryType() {
        LocalDate today = LocalDate.now();
        when(taskRepository.findByTargetDateAndEntryTypeAndStatusNotOrderByPriorityDesc(
                any(LocalDate.class), eq(EntryType.TASK), any(Status.class))).thenReturn(List.of());
        when(taskRepository.findByTargetDateAndEntryTypeAndStatusNotOrderByStartDateAsc(
                any(LocalDate.class), eq(EntryType.EVENT), any(Status.class))).thenReturn(List.of());
        when(taskRepository.findByTargetDateAndEntryTypeAndStatusNotOrderByCreatedAtDesc(
                any(LocalDate.class), eq(EntryType.NOTE), any(Status.class))).thenReturn(List.of());
        when(taskRepository.findByTargetDateAndStatusOrderByCreatedAtDesc(any(LocalDate.class), any(Status.class)))
                .thenReturn(List.of());
        when(taskRepository.findByTargetDateAndStatusInOrderByPriorityDesc(any(LocalDate.class), any(List.class)))
                .thenReturn(List.of());

        bujoBean.loadDaily();

        assertNotNull(bujoBean.getTodayTasks());
        assertNotNull(bujoBean.getTodayEvents());
        assertNotNull(bujoBean.getTodayNotes());
        assertNotNull(bujoBean.getMigratedTasks());
        assertNotNull(bujoBean.getIncompleteTasks());
    }

    @Test
    void previousMonthAndNextMonthShiftMonth() {
        when(taskListRepository.findAllByOrderBySortOrderAsc()).thenReturn(List.of());
        when(tagRepository.findAllByOrderByNameAsc()).thenReturn(List.of());
        when(taskRepository.findByTargetDateBetweenOrderByPriorityDescTargetDateAsc(any(), any())).thenReturn(List.of());
        when(taskRepository.findByTargetDateAfterOrderByTargetDateAsc(any())).thenReturn(List.of());

        bujoBean.loadMonthly();
        bujoBean.previousMonth();
        bujoBean.nextMonth();

        assertNotNull(bujoBean.getCurrentMonthName());
        assertNotNull(bujoBean.getCurrentMonthYear());
    }

    @Test
    void selectDayLoadsDailyForDate() {
        LocalDate date = LocalDate.of(2026, 12, 25);
        when(taskListRepository.findAllByOrderBySortOrderAsc()).thenReturn(List.of());
        when(tagRepository.findAllByOrderByNameAsc()).thenReturn(List.of());
        when(taskRepository.findByTargetDateAndEntryTypeAndStatusNotOrderByPriorityDesc(
                eq(date), any(EntryType.class), any(Status.class))).thenReturn(List.of());
        when(taskRepository.findByTargetDateAndEntryTypeAndStatusNotOrderByStartDateAsc(
                eq(date), any(EntryType.class), any(Status.class))).thenReturn(List.of());
        when(taskRepository.findByTargetDateAndEntryTypeAndStatusNotOrderByCreatedAtDesc(
                eq(date), any(EntryType.class), any(Status.class))).thenReturn(List.of());
        when(taskRepository.findByTargetDateAndStatusOrderByCreatedAtDesc(eq(date), any(Status.class)))
                .thenReturn(List.of());
        when(taskRepository.findByTargetDateAndStatusInOrderByPriorityDesc(eq(date), any(List.class)))
                .thenReturn(List.of());

        bujoBean.selectDay(date);

        assertEquals(date, bujoBean.getTodayTasks() == null ? null : date);
    }

    @Test
    void toggleTaskCompleteSwitchesStatus() {
        Task task = new Task("T");
        task.setStatus(Status.OPEN);
        when(taskRepository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));
        when(taskListRepository.findAllByOrderBySortOrderAsc()).thenReturn(List.of());
        when(tagRepository.findAllByOrderByNameAsc()).thenReturn(List.of());

        bujoBean.toggleTaskComplete(task);

        assertEquals(Status.DONE, task.getStatus());
        verify(taskRepository).save(task);
    }

    @Test
    void migrateTaskSetsMigratedAndTomorrow() {
        Task task = new Task("T");
        when(taskRepository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));
        when(taskListRepository.findAllByOrderBySortOrderAsc()).thenReturn(List.of());
        when(tagRepository.findAllByOrderByNameAsc()).thenReturn(List.of());

        bujoBean.migrateTask(task);

        assertEquals(Status.MIGRATED, task.getStatus());
        assertEquals(LocalDate.now().plusDays(1), task.getTargetDate());
    }

    @Test
    void migrateToTomorrowSetsOpenAndTomorrow() {
        Task task = new Task("T");
        when(taskRepository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));
        when(taskListRepository.findAllByOrderBySortOrderAsc()).thenReturn(List.of());
        when(tagRepository.findAllByOrderByNameAsc()).thenReturn(List.of());

        bujoBean.migrateToTomorrow(task);

        assertEquals(LocalDate.now().plusDays(1), task.getTargetDate());
        assertEquals(Status.OPEN, task.getStatus());
    }

    @Test
    void promoteToMonthlySetsOpenAndNullDate() {
        Task task = new Task("T");
        task.setStatus(Status.DONE);
        task.setTargetDate(LocalDate.of(2026, 12, 1));
        when(taskRepository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));
        when(taskListRepository.findAllByOrderBySortOrderAsc()).thenReturn(List.of());
        when(tagRepository.findAllByOrderByNameAsc()).thenReturn(List.of());

        bujoBean.promoteToMonthly(task);

        assertEquals(Status.OPEN, task.getStatus());
        assertNull(task.getTargetDate());
    }

    @Test
    void discardTaskDeletesTask() {
        Task task = new Task("T");
        when(taskRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(taskListRepository.findAllByOrderBySortOrderAsc()).thenReturn(List.of());
        when(tagRepository.findAllByOrderByNameAsc()).thenReturn(List.of());

        bujoBean.discardTask(task);

        verify(taskRepository).delete(task);
    }

    @Test
    void completeTagsFiltersByQuery() {
        Tag tag1 = new Tag("Work");
        Tag tag2 = new Tag("Personal");
        when(taskListRepository.findAllByOrderBySortOrderAsc()).thenReturn(List.of());
        when(tagRepository.findAllByOrderByNameAsc()).thenReturn(List.of(tag1, tag2));

        bujoBean.loadDaily();

        List<Tag> result = bujoBean.completeTags("work");

        assertEquals(1, result.size());
        assertEquals("Work", result.get(0).getName());
    }
}
