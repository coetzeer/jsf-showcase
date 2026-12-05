package com.jsf.showcase.butterfaces.bean;

import com.jsf.showcase.butterfaces.entity.EntryType;
import com.jsf.showcase.butterfaces.entity.Status;
import com.jsf.showcase.butterfaces.entity.Task;
import com.jsf.showcase.butterfaces.repository.TaskRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BujoBeanTest {

    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private BujoBean bujoBean;

    @Test
    void loadDailyQueriesByEntryType() {
        when(taskRepository.findByTargetDateAndEntryTypeNotOrderByCreatedAtAsc(any(LocalDate.class), any(EntryType.class)))
                .thenReturn(List.of());

        bujoBean.loadDaily();

        assertNotNull(bujoBean.getDailyEntries());
    }

    @Test
    void loadMonthlyQueriesByDateRange() {
        when(taskRepository.findByTargetDateBetweenAndEntryTypeNotOrderByTargetDateAscCreatedAtAsc(
                any(LocalDate.class), any(LocalDate.class), any(EntryType.class))).thenReturn(List.of());

        bujoBean.loadMonthly();

        assertNotNull(bujoBean.getMonthlyEntries());
    }

    @Test
    void loadFutureQueriesAfterMonth() {
        when(taskRepository.findByTargetDateAfterAndEntryTypeOrderByTargetDateAsc(
                any(LocalDate.class), any(EntryType.class))).thenReturn(List.of());

        bujoBean.loadFuture();

        assertNotNull(bujoBean.getFutureEntries());
    }

    @Test
    void previousDayAndNextDayShiftDate() {
        when(taskRepository.findByTargetDateAndEntryTypeNotOrderByCreatedAtAsc(any(LocalDate.class), any(EntryType.class)))
                .thenReturn(List.of());

        LocalDate original = bujoBean.getSelectedDate();
        bujoBean.previousDay();
        assertEquals(original.minusDays(1), bujoBean.getSelectedDate());
        bujoBean.nextDay();
        assertEquals(original, bujoBean.getSelectedDate());
    }

    @Test
    void previousMonthAndNextMonthShiftMonth() {
        when(taskRepository.findByTargetDateBetweenAndEntryTypeNotOrderByTargetDateAscCreatedAtAsc(
                any(LocalDate.class), any(LocalDate.class), any(EntryType.class))).thenReturn(List.of());

        YearMonth original = bujoBean.getSelectedMonth();
        bujoBean.previousMonth();
        assertEquals(original.minusMonths(1), bujoBean.getSelectedMonth());
        bujoBean.nextMonth();
        assertEquals(original, bujoBean.getSelectedMonth());
    }

    @Test
    void todayAndThisMonthResetToNow() {
        when(taskRepository.findByTargetDateAndEntryTypeNotOrderByCreatedAtAsc(any(LocalDate.class), any(EntryType.class)))
                .thenReturn(List.of());
        when(taskRepository.findByTargetDateBetweenAndEntryTypeNotOrderByTargetDateAscCreatedAtAsc(
                any(LocalDate.class), any(LocalDate.class), any(EntryType.class))).thenReturn(List.of());

        bujoBean.previousDay();
        bujoBean.today();
        assertEquals(LocalDate.now(), bujoBean.getSelectedDate());

        bujoBean.previousMonth();
        bujoBean.thisMonth();
        assertEquals(YearMonth.now(), bujoBean.getSelectedMonth());
    }

    @Test
    void getMonthNameReturnsFormattedName() {
        bujoBean.setSelectedMonth(YearMonth.of(2026, 12));
        assertEquals("December 2026", bujoBean.getMonthName());
    }

    @Test
    void getTasksByTypeFiltersDailyEntries() {
        Task task = new Task("T");
        task.setEntryType(EntryType.TASK);
        when(taskRepository.findByTargetDateAndEntryTypeNotOrderByCreatedAtAsc(any(LocalDate.class), any(EntryType.class)))
                .thenReturn(List.of(task));
        bujoBean.loadDaily();

        assertEquals(1, bujoBean.getTasksByType(EntryType.TASK).size());
        assertEquals(0, bujoBean.getTasksByType(EntryType.EVENT).size());
    }

    @Test
    void countGettersFilterDailyEntries() {
        Task task = new Task("T");
        task.setEntryType(EntryType.TASK);
        task.setStatus(Status.DONE);
        when(taskRepository.findByTargetDateAndEntryTypeNotOrderByCreatedAtAsc(any(LocalDate.class), any(EntryType.class)))
                .thenReturn(List.of(task));
        bujoBean.loadDaily();

        assertEquals(1, bujoBean.getTaskCount());
        assertEquals(0, bujoBean.getEventCount());
        assertEquals(0, bujoBean.getNoteCount());
        assertEquals(1, bujoBean.getCompletedCount());
    }
}
