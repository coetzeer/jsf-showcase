package com.jsf.showcase.butterfaces.bean;

import com.jsf.showcase.butterfaces.entity.Task;
import com.jsf.showcase.butterfaces.entity.TaskList;
import com.jsf.showcase.butterfaces.entity.Tag;
import com.jsf.showcase.butterfaces.entity.Status;
import com.jsf.showcase.butterfaces.entity.EntryType;
import com.jsf.showcase.butterfaces.repository.TaskRepository;
import com.jsf.showcase.butterfaces.repository.TaskListRepository;
import com.jsf.showcase.butterfaces.repository.TagRepository;
import javax.annotation.PostConstruct;
import javax.enterprise.context.RequestScoped;
import javax.inject.Inject;
import javax.inject.Named;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Named
@RequestScoped
public class DashboardBean {

    @Inject
    private TaskRepository taskRepository;

    @Inject
    private TaskListRepository taskListRepository;

    private List<Task> highPriorityTasks;
    private List<Task> mediumPriorityTasks;
    private List<Task> lowPriorityTasks;
    private List<Task> tomorrowTasks;

    @PostConstruct
    public void init() {
        loadDashboard();
    }

    public void loadDashboard() {
        LocalDate today = LocalDate.now();
        LocalDate tomorrow = today.plusDays(1);

        highPriorityTasks = taskRepository.findByTargetDateAndEntryTypeAndStatusNotOrderByPriorityDesc(
                today, EntryType.TASK, Status.DONE);
        mediumPriorityTasks = taskRepository.findByTargetDateAndEntryTypeAndStatusNotOrderByPriorityDesc(
                today, EntryType.TASK, Status.DONE);
        lowPriorityTasks = taskRepository.findByTargetDateAndEntryTypeAndStatusNotOrderByPriorityDesc(
                today, EntryType.TASK, Status.DONE);
        tomorrowTasks = taskRepository.findByTargetDateAndEntryTypeAndStatusNotOrderByStartDateAsc(
                tomorrow, EntryType.TASK, Status.DONE);
    }

    public List<Task> getHighPriorityTasks() {
        return highPriorityTasks;
    }

    public List<Task> getMediumPriorityTasks() {
        return mediumPriorityTasks;
    }

    public List<Task> getLowPriorityTasks() {
        return lowPriorityTasks;
    }

    public List<Task> getTomorrowTasks() {
        return tomorrowTasks;
    }

    public int getTodayTaskCount() {
        return (int) taskRepository.countByTargetDateAndEntryTypeAndStatusNot(today(), EntryType.TASK, Status.DONE);
    }

    public int getTomorrowTaskCount() {
        return (int) taskRepository.countByTargetDateAndEntryTypeAndStatusNot(tomorrow(), EntryType.TASK, Status.DONE);
    }

    public int getHighPriorityCount() {
        return (int) taskRepository.countByPriorityAndStatusNot(com.jsf.showcase.butterfaces.entity.Priority.P1_HIGH, Status.DONE);
    }

    public int getMediumPriorityCount() {
        return (int) taskRepository.countByPriorityAndStatusNot(com.jsf.showcase.butterfaces.entity.Priority.P2_MEDIUM, Status.DONE);
    }

    public int getLowPriorityCount() {
        return (int) taskRepository.countByPriorityAndStatusNot(com.jsf.showcase.butterfaces.entity.Priority.P3_LOW, Status.DONE);
    }

    public void quickAddTask() {
        // Implemented via remoteCommand
    }

    public void expandCollapse(String section) {
        // Client-side only
    }

    private LocalDate today() {
        return LocalDate.now();
    }

    private LocalDate tomorrow() {
        return LocalDate.now().plusDays(1);
    }
}