package com.jsf.showcase.bootsfaces.bean;

import com.jsf.showcase.bootsfaces.entity.Task;
import com.jsf.showcase.bootsfaces.entity.Status;
import com.jsf.showcase.bootsfaces.repository.TaskRepository;
import javax.annotation.PostConstruct;
import javax.enterprise.context.RequestScoped;
import javax.inject.Inject;
import javax.inject.Named;
import java.util.List;

@Named
@RequestScoped
public class KanbanBean {

    @Inject
    private TaskRepository taskRepository;

    private List<Task> openTasks;
    private List<Task> inProgressTasks;
    private List<Task> blockedTasks;
    private List<Task> doneTasks;
    private Task selectedTask;
    private String sourceColumn;

    @PostConstruct
    public void init() {
        loadColumns();
    }

    public void loadColumns() {
        openTasks = taskRepository.findByStatusOrderByPositionAsc(Status.OPEN);
        inProgressTasks = taskRepository.findByStatusOrderByPositionAsc(Status.IN_PROGRESS);
        blockedTasks = taskRepository.findByStatusOrderByPositionAsc(Status.BLOCKED);
        doneTasks = taskRepository.findByStatusOrderByPositionAsc(Status.DONE);
    }

    public void selectTask(Task task) {
        this.selectedTask = task;
    }

    public void moveTask(Task task, Status newStatus, int newPosition) {
        task.setStatus(newStatus);
        task.setPosition(newPosition);
        taskRepository.save(task);
        loadColumns();
    }

    public void onTaskDrop(Long taskId, String targetColumn, int targetIndex) {
        Task task = taskRepository.findById(taskId).orElse(null);
        if (task != null) {
            Status newStatus = Status.valueOf(targetColumn.toUpperCase());
            task.setStatus(newStatus);
            task.setPosition(targetIndex);
            taskRepository.save(task);
            loadColumns();
        }
    }

    public void updateTaskPositions(List<Task> tasks) {
        for (int i = 0; i < tasks.size(); i++) {
            tasks.get(i).setPosition(i);
        }
        taskRepository.saveAll(tasks);
    }

    // Getters and Setters
    public List<Task> getOpenTasks() { return openTasks; }
    public List<Task> getInProgressTasks() { return inProgressTasks; }
    public List<Task> getBlockedTasks() { return blockedTasks; }
    public List<Task> getDoneTasks() { return doneTasks; }
    public Task getSelectedTask() { return selectedTask; }
    public void setSelectedTask(Task selectedTask) { this.selectedTask = selectedTask; }
    public String getSourceColumn() { return sourceColumn; }
    public void setSourceColumn(String sourceColumn) { this.sourceColumn = sourceColumn; }
}