package com.jsf.showcase.butterfaces.bean;

import com.jsf.showcase.butterfaces.entity.Task;
import com.jsf.showcase.butterfaces.entity.Tag;
import com.jsf.showcase.butterfaces.entity.EntryType;
import com.jsf.showcase.butterfaces.entity.Status;
import com.jsf.showcase.butterfaces.repository.TaskRepository;
import javax.annotation.PostConstruct;
import javax.enterprise.context.RequestScoped;
import javax.inject.Inject;
import javax.inject.Named;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.stream.Collectors;

@Named
@RequestScoped
public class BujoBean {

    @Inject
    private TaskRepository taskRepository;

    private LocalDate selectedDate = LocalDate.now();
    private YearMonth selectedMonth = YearMonth.now();
    private List<Task> dailyEntries;
    private List<Task> monthlyEntries;
    private List<Task> futureEntries;

    @PostConstruct
    public void init() {
        loadDaily();
        loadMonthly();
    }

    public void loadDaily() {
        dailyEntries = taskRepository.findByTargetDateAndEntryTypeNotOrderByCreatedAtAsc(
                selectedDate, EntryType.NOTE);
    }

    public void loadMonthly() {
        LocalDate start = selectedMonth.atDay(1);
        LocalDate end = selectedMonth.atEndOfMonth();
        monthlyEntries = taskRepository.findByTargetDateBetweenAndEntryTypeNotOrderByTargetDateAscCreatedAtAsc(
                start, end, EntryType.NOTE);
    }

    public void loadFuture() {
        LocalDate start = selectedMonth.plusMonths(1).atDay(1);
        futureEntries = taskRepository.findByTargetDateAfterAndEntryTypeOrderByTargetDateAsc(
                selectedMonth.atEndOfMonth(), EntryType.NOTE);
    }

    public void previousDay() {
        selectedDate = selectedDate.minusDays(1);
        loadDaily();
    }

    public void nextDay() {
        selectedDate = selectedDate.plusDays(1);
        loadDaily();
    }

    public void previousMonth() {
        selectedMonth = selectedMonth.minusMonths(1);
        loadMonthly();
    }

    public void nextMonth() {
        selectedMonth = selectedMonth.plusMonths(1);
        loadMonthly();
    }

    public void today() {
        selectedDate = LocalDate.now();
        loadDaily();
    }

    public void thisMonth() {
        selectedMonth = YearMonth.now();
        loadMonthly();
    }

    public String getMonthName() {
        return selectedMonth.getMonth().toString().substring(0, 1) + 
               selectedMonth.getMonth().toString().substring(1).toLowerCase() + " " + 
               selectedMonth.getYear();
    }

    public List<Task> getTasksByType(EntryType type) {
        return dailyEntries.stream()
                .filter(t -> t.getEntryType() == type)
                .collect(Collectors.toList());
    }

    public int getTaskCount() { return (int) dailyEntries.stream().filter(t -> t.getEntryType() == EntryType.TASK).count(); }
    public int getEventCount() { return (int) dailyEntries.stream().filter(t -> t.getEntryType() == EntryType.EVENT).count(); }
    public int getNoteCount() { return (int) dailyEntries.stream().filter(t -> t.getEntryType() == EntryType.NOTE).count(); }
    public int getCompletedCount() { return (int) dailyEntries.stream().filter(t -> t.getStatus() == Status.DONE).count(); }

    public LocalDate getSelectedDate() { return selectedDate; }
    public void setSelectedDate(LocalDate selectedDate) { this.selectedDate = selectedDate; }
    public YearMonth getSelectedMonth() { return selectedMonth; }
    public void setSelectedMonth(YearMonth selectedMonth) { this.selectedMonth = selectedMonth; }
    public List<Task> getDailyEntries() { return dailyEntries; }
    public List<Task> getMonthlyEntries() { return monthlyEntries; }
    public List<Task> getFutureEntries() { return futureEntries; }
}