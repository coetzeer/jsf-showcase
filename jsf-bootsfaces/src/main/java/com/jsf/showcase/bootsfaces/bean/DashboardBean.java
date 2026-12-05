package com.jsf.showcase.bootsfaces.bean;

import com.jsf.showcase.bootsfaces.entity.Task;
import com.jsf.showcase.bootsfaces.entity.TaskList;
import com.jsf.showcase.bootsfaces.entity.Priority;
import com.jsf.showcase.bootsfaces.entity.Status;
import com.jsf.showcase.bootsfaces.repository.TaskRepository;
import com.jsf.showcase.bootsfaces.repository.TaskListRepository;
import javax.annotation.PostConstruct;
import javax.enterprise.context.RequestScoped;
import javax.inject.Inject;
import javax.inject.Named;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Named
@RequestScoped
public class DashboardBean {

    @Inject
    private TaskRepository taskRepository;

    @Inject
    private TaskListRepository taskListRepository;

    private List<Task> highPriorityTasks;
    private List<Task> dueTodayTasks;
    private List<Task> overdueTasks;
    private List<Task> inProgressTasks;
    private List<Task> tomorrowTasks;
    private List<TaskList> allLists;
    private long totalTasks;
    private long completedTasks;
    private long overdueCount;

    @PostConstruct
    public void init() {
        loadDashboardData();
    }

    public void loadDashboardData() {
        LocalDate today = LocalDate.now();
        LocalDate tomorrow = today.plusDays(1);

        allLists = taskListRepository.findAllByOrderBySortOrderAsc();

        highPriorityTasks = taskRepository.findByPriorityAndStatusNotOrderByTargetDateAsc(
                Priority.P1_HIGH, Status.DONE);

        dueTodayTasks = taskRepository.findByTargetDateAndStatusNotOrderByPriorityDescTargetDateAsc(
                today, Status.DONE);

        overdueTasks = taskRepository.findOverdueTasks(today, Status.DONE);

        inProgressTasks = taskRepository.findByStatusOrderByUpdatedAtDesc(Status.IN_PROGRESS);

        tomorrowTasks = taskRepository.findByTargetDateAndStatusNotOrderByPriorityDescTargetDateAsc(
                tomorrow, Status.DONE);

        totalTasks = taskRepository.count();
        completedTasks = taskRepository.countByStatus(Status.DONE);
        overdueCount = overdueTasks.size();
    }

    public String getCompletionRate() {
        if (totalTasks == 0) return "0%";
        return Math.round((double) completedTasks / totalTasks * 100) + "%";
    }

    public void quickAddTask(String title) {
        if (title != null && !title.trim().isEmpty()) {
            Task task = new Task();
            task.setTitle(title.trim());
            task.setPriority(Priority.P3_LOW);
            task.setStatus(Status.OPEN);
            task.setTargetDate(LocalDate.now());
            taskRepository.save(task);
            loadDashboardData();
        }
    }

    // Getters
    public List<Task> getHighPriorityTasks() { return highPriorityTasks; }
    public List<Task> getDueTodayTasks() { return dueTodayTasks; }
    public List<Task> getOverdueTasks() { return overdueTasks; }
    public List<Task> getInProgressTasks() { return inProgressTasks; }
    public List<Task> getTomorrowTasks() { return tomorrowTasks; }
    public List<TaskList> getAllLists() { return allLists; }
    public long getTotalTasks() { return totalTasks; }
    public long getCompletedTasks() { return completedTasks; }
    public long getOverdueCount() { return overdueCount; }
    public int getActiveTasksCount() { return (int) (totalTasks - completedTasks); }
}