package com.jsf.showcase.bootsfaces.bean;

import com.jsf.showcase.bootsfaces.entity.Task;
import com.jsf.showcase.bootsfaces.entity.TaskList;
import com.jsf.showcase.bootsfaces.entity.Tag;
import com.jsf.showcase.bootsfaces.entity.Status;
import com.jsf.showcase.bootsfaces.entity.EntryType;
import com.jsf.showcase.bootsfaces.repository.TaskRepository;
import com.jsf.showcase.bootsfaces.repository.TaskListRepository;
import com.jsf.showcase.bootsfaces.repository.TagRepository;
import javax.annotation.PostConstruct;
import javax.enterprise.context.RequestScoped;
import javax.inject.Inject;
import javax.inject.Named;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Named
@RequestScoped
public class BujoBean {

    @Inject
    private TaskRepository taskRepository;

    @Inject
    private TaskListRepository taskListRepository;

    @Inject
    private TagRepository tagRepository;

    private LocalDate currentDate = LocalDate.now();
    private LocalDate currentMonth = YearMonth.now().atDay(1);
    private List<Task> todayTasks;
    private List<Task> todayEvents;
    private List<Task> todayNotes;
    private List<Task> migratedTasks;
    private List<Task> incompleteTasks;
    private List<Task> futureTasks;
    private List<Task> monthlyTasks;
    private List<CalendarDay> calendarDays;
    private List<String> dayHeaders;
    private List<TaskList> allLists;
    private List<Tag> allTags;
    private Task newMonthlyTask = new Task();
    private boolean showListView = false;

    @PostConstruct
    public void init() {
        allLists = taskListRepository.findAllByOrderBySortOrderAsc();
        allTags = tagRepository.findAllByOrderByNameAsc();
        loadDaily();
        loadMonthly();
    }

    public void loadDaily() {
        todayTasks = taskRepository.findByTargetDateAndEntryTypeAndStatusNotOrderByPriorityDesc(
                currentDate, EntryType.TASK, Status.DONE);
        todayEvents = taskRepository.findByTargetDateAndEntryTypeAndStatusNotOrderByStartDateAsc(
                currentDate, EntryType.EVENT, Status.DONE);
        todayNotes = taskRepository.findByTargetDateAndEntryTypeAndStatusNotOrderByCreatedAtDesc(
                currentDate, EntryType.NOTE, Status.DONE);
        migratedTasks = taskRepository.findByTargetDateAndStatusOrderByCreatedAtDesc(
                currentDate, Status.MIGRATED);
        incompleteTasks = taskRepository.findByTargetDateAndStatusInOrderByPriorityDesc(
                currentDate, List.of(Status.OPEN, Status.IN_PROGRESS, Status.BLOCKED));
    }

    public void loadMonthly() {
        YearMonth ym = YearMonth.from(currentMonth);
        LocalDate startOfMonth = ym.atDay(1);
        LocalDate endOfMonth = ym.atEndOfMonth();

        monthlyTasks = taskRepository.findByTargetDateBetweenOrderByPriorityDescTargetDateAsc(
                startOfMonth, endOfMonth);

        futureTasks = taskRepository.findByTargetDateAfterOrderByTargetDateAsc(endOfMonth);

        buildCalendar();
    }

    private void buildCalendar() {
        YearMonth ym = YearMonth.from(currentMonth);
        LocalDate firstOfMonth = ym.atDay(1);
        int dayOfWeek = firstOfMonth.getDayOfWeek().getValue(); // 1=Monday
        int daysInMonth = ym.lengthOfMonth();

        dayHeaders = List.of("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun");

        calendarDays = new ArrayList<>();

        // Previous month days
        LocalDate prevMonthDate = firstOfMonth.minusDays(dayOfWeek - 1);
        for (int i = 0; i < dayOfWeek - 1; i++) {
            calendarDays.add(new CalendarDay(prevMonthDate.plusDays(i), false));
        }

        // Current month days
        for (int day = 1; day <= daysInMonth; day++) {
            LocalDate date = firstOfMonth.plusDays(day - 1);
            List<Task> dayTasks = monthlyTasks.stream()
                    .filter(t -> t.getTargetDate() != null && t.getTargetDate().equals(date))
                    .sorted(Comparator.comparing(Task::getPriority).reversed())
                    .limit(3)
                    .collect(Collectors.toList());
            calendarDays.add(new CalendarDay(date, true, dayTasks));
        }

        // Next month days to fill grid
        while (calendarDays.size() % 7 != 0) {
            LocalDate nextDate = firstOfMonth.plusDays(daysInMonth + (calendarDays.size() % 7));
            calendarDays.add(new CalendarDay(nextDate, false));
        }
    }

    public void previousMonth() {
        currentMonth = currentMonth.minusMonths(1);
        loadMonthly();
    }

    public void nextMonth() {
        currentMonth = currentMonth.plusMonths(1);
        loadMonthly();
    }

    public void toggleView() {
        showListView = !showListView;
    }

    public void selectDay(LocalDate date) {
        currentDate = date;
        loadDaily();
    }

    public void addTask() {
        // Navigate to task edit
    }

    public void addEvent() {
        // Navigate to task edit with type EVENT
    }

    public void addNote() {
        // Navigate to task edit with type NOTE
    }

    public void toggleTaskComplete(Task task) {
        if (task.getStatus() == Status.DONE) {
            task.setStatus(Status.OPEN);
        } else {
            task.setStatus(Status.DONE);
        }
        taskRepository.save(task);
        loadDaily();
    }

    public void editTask(String id) {
        // Navigate to edit
    }

    public void editEvent(String id) {
        // Navigate to edit
    }

    public void editNote(String id) {
        // Navigate to edit
    }

    public void migrateTask(Task task) {
        task.setStatus(Status.MIGRATED);
        task.setTargetDate(currentDate.plusDays(1));
        taskRepository.save(task);
        loadDaily();
    }

    public void migrateToTomorrow(Task task) {
        task.setTargetDate(currentDate.plusDays(1));
        task.setStatus(Status.OPEN);
        taskRepository.save(task);
    }

    public void promoteToMonthly(Task task) {
        task.setStatus(Status.OPEN);
        task.setTargetDate(null); // Will be set in monthly view
        taskRepository.save(task);
    }

    public void discardTask(Task task) {
        taskRepository.delete(task);
    }

    public void completeCloseDay() {
        // Process all incomplete tasks - they've been handled individually
        // Just refresh
        loadDaily();
    }

    public void saveMonthlyTask() {
        if (newMonthlyTask.getTargetDate() == null) {
            newMonthlyTask.setTargetDate(currentMonth);
        }
        newMonthlyTask.setEntryType(EntryType.TASK);
        newMonthlyTask.setStatus(Status.OPEN);
        taskRepository.save(newMonthlyTask);
        newMonthlyTask = new Task();
        loadMonthly();
    }

    public void moveToMonthly(Task task) {
        // Already in future, just ensure it's in monthly range
        loadMonthly();
    }

    public void viewTask(String id) {
        // Navigate to task detail
    }

    public List<Tag> completeTags(String query) {
        if (allTags == null) {
            allTags = tagRepository.findAllByOrderByNameAsc();
        }
        return allTags.stream()
                .filter(t -> t.getName().toLowerCase().contains(query.toLowerCase()))
                .collect(Collectors.toList());
    }

    public void navigateToDaily() {
        // Navigation handled by NavigationBean
    }

    // Getters
    public String getTodayDayOfWeek() {
        return currentDate.getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.getDefault());
    }

    public String getTodayDate() {
        return currentDate.format(java.time.format.DateTimeFormatter.ofPattern("MMMM d, yyyy"));
    }

    public int getTodayTaskCount() { return todayTasks != null ? todayTasks.size() : 0; }
    public int getTodayEventCount() { return todayEvents != null ? todayEvents.size() : 0; }
    public int getTodayNoteCount() { return todayNotes != null ? todayNotes.size() : 0; }

    public List<Task> getTodayTasks() { return todayTasks; }
    public List<Task> getTodayEvents() { return todayEvents; }
    public List<Task> getTodayNotes() { return todayNotes; }
    public List<Task> getMigratedTasks() { return migratedTasks; }
    public List<Task> getIncompleteTasks() { return incompleteTasks; }
    public List<Task> getFutureTasks() { return futureTasks; }
    public List<Task> getMonthlyTasks() { return monthlyTasks; }
    public List<CalendarDay> getCalendarDays() { return calendarDays; }
    public List<String> getDayHeaders() { return dayHeaders; }
    public List<TaskList> getAllLists() { return allLists; }
    public Task getNewMonthlyTask() { return newMonthlyTask; }
    public void setNewMonthlyTask(Task newMonthlyTask) { this.newMonthlyTask = newMonthlyTask; }
    public boolean isShowListView() { return showListView; }
    public String getCurrentMonthName() {
        return currentMonth.getMonth().getDisplayName(TextStyle.FULL, Locale.getDefault());
    }
    public String getCurrentMonthYear() {
        return String.valueOf(currentMonth.getYear());
    }

    public static class CalendarDay {
        private LocalDate date;
        private boolean isCurrentMonth;
        private boolean isToday;
        private List<Task> tasks;

        public CalendarDay(LocalDate date, boolean isCurrentMonth) {
            this(date, isCurrentMonth, List.of());
        }

        public CalendarDay(LocalDate date, boolean isCurrentMonth, List<Task> tasks) {
            this.date = date;
            this.isCurrentMonth = isCurrentMonth;
            this.isToday = date.equals(LocalDate.now());
            this.tasks = tasks;
        }

        public int getDayOfMonth() { return date.getDayOfMonth(); }
        public boolean isCurrentMonth() { return isCurrentMonth; }
        public boolean isToday() { return isToday; }
        public List<Task> getTasks() { return tasks; }
        public int getTaskCount() { return tasks != null ? tasks.size() : 0; }
        public boolean hasTasks() { return tasks != null && !tasks.isEmpty(); }
        public LocalDate getDate() { return date; }
    }
}