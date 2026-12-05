package com.jsf.showcase.butterfaces.bean;

import com.jsf.showcase.butterfaces.entity.Task;
import com.jsf.showcase.butterfaces.entity.TaskList;
import com.jsf.showcase.butterfaces.entity.Tag;
import com.jsf.showcase.butterfaces.entity.Status;
import com.jsf.showcase.butterfaces.entity.Priority;
import com.jsf.showcase.butterfaces.entity.EntryType;
import com.jsf.showcase.butterfaces.entity.Horizon;
import com.jsf.showcase.butterfaces.repository.TaskRepository;
import com.jsf.showcase.butterfaces.repository.TaskListRepository;
import com.jsf.showcase.butterfaces.repository.TagRepository;
import javax.annotation.PostConstruct;
import javax.enterprise.context.RequestScoped;
import javax.inject.Inject;
import javax.inject.Named;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Named
@RequestScoped
public class TaskBean {

    @Inject
    private TaskRepository taskRepository;

    @Inject
    private TaskListRepository taskListRepository;

    @Inject
    private TagRepository tagRepository;

    private Task currentTask = new Task();
    private boolean editingTask = false;
    private List<TaskList> allLists;
    private List<Tag> allTags;

    @PostConstruct
    public void init() {
        allLists = taskListRepository.findAllByOrderBySortOrderAsc();
        allTags = tagRepository.findAllByOrderByNameAsc();
    }

    public void prepareCreateTask() {
        this.editingTask = false;
        this.currentTask = new Task();
        this.currentTask.setStatus(Status.OPEN);
        this.currentTask.setPriority(Priority.P3_LOW);
        this.currentTask.setEntryType(EntryType.TASK);
        this.currentTask.setTargetDate(LocalDate.now());
    }

    public void editTask(Task task) {
        this.editingTask = true;
        this.currentTask = task;
    }

    public void viewTask(Long taskId) {
        Optional<Task> taskOpt = taskRepository.findById(taskId);
        if (taskOpt.isPresent()) {
            this.currentTask = taskOpt.get();
            this.editingTask = false;
        }
    }

    public void saveTask() {
        if (currentTask.getTitle() != null && !currentTask.getTitle().trim().isEmpty()) {
            currentTask.setTitle(currentTask.getTitle().trim());
            if (!editingTask) {
                currentTask.setCreatedAt(LocalDateTime.now());
            }
            currentTask.setUpdatedAt(LocalDateTime.now());
            taskRepository.save(currentTask);
            prepareCreateTask();
        }
    }

    public void deleteTask(Task task) {
        if (task != null && task.getId() != null) {
            taskRepository.delete(task);
        }
    }

    public void completeTask(Task task) {
        task.setStatus(Status.DONE);
        task.setCompletedAt(LocalDateTime.now());
        taskRepository.save(task);
    }

    public void reopenTask(Task task) {
        task.setStatus(Status.OPEN);
        task.setCompletedAt(null);
        taskRepository.save(task);
    }

    public void setHorizon(Task task, Horizon horizon) {
        task.setHorizon(horizon);
        taskRepository.save(task);
    }

    public void addTag(Tag tag) {
        if (tag != null && currentTask != null) {
            currentTask.addTag(tag);
            taskRepository.save(currentTask);
        }
    }

    public void removeTag(Tag tag) {
        if (tag != null && currentTask != null) {
            currentTask.removeTag(tag);
            taskRepository.save(currentTask);
        }
    }

    public Task getCurrentTask() { return currentTask; }
    public void setCurrentTask(Task currentTask) { this.currentTask = currentTask; }
    public boolean isEditingTask() { return editingTask; }
    public void setEditingTask(boolean editingTask) { this.editingTask = editingTask; }
    public List<TaskList> getAllLists() { return allLists; }
    public List<Tag> getAllTags() { return allTags; }
    public Status[] getStatuses() { return Status.values(); }
    public Priority[] getPriorities() { return Priority.values(); }
    public EntryType[] getEntryTypes() { return EntryType.values(); }
    public Horizon[] getHorizons() { return Horizon.values(); }
}