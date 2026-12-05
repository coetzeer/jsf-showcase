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
import java.time.LocalDate;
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

    private Task task;
    private Long taskId;
    private List<TaskList> allLists;
    private List<Tag> allTags;

    @PostConstruct
    public void init() {
        allLists = taskListRepository.findAllByOrderBySortOrderAsc();
        allTags = tagRepository.findAllByOrderByNameAsc();
    }

    public String viewTask(Long id) {
        return "task-detail?faces-redirect=true&id=" + id;
    }

    public String editTask(Long id) {
        return "task-edit?faces-redirect=true&id=" + id;
    }

    public String createTask() {
        return "task-edit?faces-redirect=true";
    }

    public void loadTask(Long id) {
        this.taskId = id;
        if (id != null) {
            Optional<Task> found = taskRepository.findById(id);
            found.ifPresent(this::setTask);
        }
    }

    public String saveTask() {
        if (task != null) {
            if (task.getId() == null) {
                task.setStatus(Status.OPEN);
                task.setPosition(0);
            }
            taskRepository.save(task);
            return "task-detail?faces-redirect=true&id=" + task.getId();
        }
        return null;
    }

    public String deleteTask(Task task) {
        if (task != null && task.getId() != null) {
            taskRepository.delete(task);
            return "dashboard?faces-redirect=true";
        }
        return null;
    }

    public String toggleComplete(Task task) {
        if (task != null) {
            if (task.getStatus() == Status.DONE) {
                task.setStatus(Status.OPEN);
            } else {
                task.setStatus(Status.DONE);
            }
            taskRepository.save(task);
            loadTask(task.getId());
        }
        return null;
    }

    public String startProgress(Task task) {
        if (task != null) {
            task.setStatus(Status.IN_PROGRESS);
            taskRepository.save(task);
            loadTask(task.getId());
        }
        return null;
    }

    public String markBlocked(Task task) {
        if (task != null) {
            task.setStatus(Status.BLOCKED);
            taskRepository.save(task);
            loadTask(task.getId());
        }
        return null;
    }

    public String migrateTask(Task task) {
        if (task != null) {
            task.setStatus(Status.MIGRATED);
            task.setTargetDate(LocalDate.now().plusDays(1));
            taskRepository.save(task);
            return "bujo/daily?faces-redirect=true";
        }
        return null;
    }

    public String duplicateTask(Task task) {
        if (task != null) {
            Task copy = new Task();
            copy.setTitle(task.getTitle() + " (Copy)");
            copy.setDescription(task.getDescription());
            copy.setPriority(task.getPriority());
            copy.setStatus(Status.OPEN);
            copy.setEntryType(task.getEntryType());
            copy.setTargetDate(task.getTargetDate());
            copy.setStartDate(task.getStartDate());
            copy.setEndDate(task.getEndDate());
            copy.setTaskList(task.getTaskList());
            copy.setTags(task.getTags());
            copy.setAssignee(task.getAssignee());
            taskRepository.save(copy);
            return "task-detail?faces-redirect=true&id=" + copy.getId();
        }
        return null;
    }

    public String goBack() {
        return "dashboard?faces-redirect=true";
    }

    // Getters and Setters
    public Task getTask() { return task; }
    public void setTask(Task task) { this.task = task; }
    public Long getTaskId() { return taskId; }
    public void setTaskId(Long taskId) { this.taskId = taskId; }
    public List<TaskList> getAllLists() { return allLists; }
    public List<Tag> getAllTags() { return allTags; }
}