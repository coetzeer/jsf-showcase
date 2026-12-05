package com.jsf.showcase.bootsfaces.reducedscope.bean;

import com.jsf.showcase.bootsfaces.reducedscope.model.TaskItem;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Backing bean for the BootsFaces gallery. Spring-managed on purpose: the
 * reduced-scope modules isolate the UI library, so they all use Spring DI even
 * when the corresponding full module uses Weld.
 */
@Component
@SessionScope
public class GalleryBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private final List<TaskItem> tasks = new ArrayList<>();
    private long nextId = 4L;

    private String newTitle;
    private String newPriority = "Medium";
    private boolean newImportant;
    private Date newDueDate = tomorrow();
    private int newEstimate = 2;
    private String newNotes;

    private String search = "";
    private TaskItem selectedTask;
    private boolean detailsVisible;

    @PostConstruct
    public void init() {
        tasks.add(new TaskItem(1L, "Draft the weekly review", "High", "Open", true,
                tomorrow(), 3, "Capture wins, blockers, and next steps."));
        tasks.add(new TaskItem(2L, "Book the design critique", "Medium", "In progress", false,
                plusDays(2), 2, "Confirm a room and invite the team."));
        tasks.add(new TaskItem(3L, "Archive completed lists", "Low", "Done", false,
                yesterday(), 1, "Keep the sidebar focused."));
    }

    public void addTask() {
        if (newTitle == null || newTitle.trim().isEmpty()) {
            addMessage(FacesMessage.SEVERITY_WARN, "Title required",
                    "Give the task a short, action-oriented title.");
            return;
        }
        TaskItem task = new TaskItem(nextId++, newTitle.trim(), newPriority, "Open",
                newImportant, newDueDate, newEstimate, newNotes);
        tasks.add(0, task);
        addMessage(FacesMessage.SEVERITY_INFO, "Task added", task.getTitle());
        newTitle = null;
        newNotes = null;
        newImportant = false;
    }

    public void toggleDone(TaskItem task) {
        if (task == null) {
            return;
        }
        task.setStatus("Done".equalsIgnoreCase(task.getStatus()) ? "Open" : "Done");
        addMessage(FacesMessage.SEVERITY_INFO, "Task updated",
                task.getTitle() + " is now " + task.getStatus().toLowerCase() + ".");
    }

    public void deleteTask(TaskItem task) {
        if (task != null) {
            tasks.remove(task);
            addMessage(FacesMessage.SEVERITY_INFO, "Task removed", task.getTitle());
        }
    }

    public void selectTask(TaskItem task) {
        this.selectedTask = task;
        this.detailsVisible = task != null;
    }

    public void openDetails() {
        this.detailsVisible = true;
    }

    public void closeDetails() {
        this.detailsVisible = false;
    }

    /** No-op used by the filter button to trigger a re-render. */
    public void refresh() {
        // intentionally empty
    }

    public List<TaskItem> getVisibleTasks() {
        if (search == null || search.trim().isEmpty()) {
            return tasks;
        }
        String needle = search.trim().toLowerCase();
        return tasks.stream()
                .filter(task -> contains(task.getTitle(), needle) || contains(task.getNotes(), needle))
                .collect(Collectors.toList());
    }

    public int getCompletedCount() {
        return (int) tasks.stream().filter(task -> "Done".equalsIgnoreCase(task.getStatus())).count();
    }

    public int getOpenCount() {
        return tasks.size() - getCompletedCount();
    }

    public int getCompletionPercent() {
        if (tasks.isEmpty()) {
            return 0;
        }
        return Math.round(getCompletedCount() * 100f / tasks.size());
    }

    /** BootsFaces' progress bar and badge components expect a String value. */
    public String getCompletionPercentText() {
        return String.valueOf(getCompletionPercent());
    }

    public List<String> getPriorityOptions() {
        return Arrays.asList("High", "Medium", "Low");
    }

    private void addMessage(FacesMessage.Severity severity, String summary, String detail) {
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(severity, summary, detail));
    }

    private static boolean contains(String value, String needle) {
        return value != null && value.toLowerCase().contains(needle);
    }

    private static Date tomorrow() {
        return plusDays(1);
    }

    private static Date yesterday() {
        return plusDays(-1);
    }

    private static Date plusDays(int days) {
        return Date.from(LocalDate.now().plusDays(days)
                .atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    public List<TaskItem> getTasks() {
        return tasks;
    }

    public String getNewTitle() {
        return newTitle;
    }

    public void setNewTitle(String newTitle) {
        this.newTitle = newTitle;
    }

    public String getNewPriority() {
        return newPriority;
    }

    public void setNewPriority(String newPriority) {
        this.newPriority = newPriority;
    }

    public boolean isNewImportant() {
        return newImportant;
    }

    public void setNewImportant(boolean newImportant) {
        this.newImportant = newImportant;
    }

    public Date getNewDueDate() {
        return newDueDate;
    }

    public void setNewDueDate(Date newDueDate) {
        this.newDueDate = newDueDate;
    }

    public int getNewEstimate() {
        return newEstimate;
    }

    public void setNewEstimate(int newEstimate) {
        this.newEstimate = newEstimate;
    }

    public String getNewNotes() {
        return newNotes;
    }

    public void setNewNotes(String newNotes) {
        this.newNotes = newNotes;
    }

    public String getSearch() {
        return search;
    }

    public void setSearch(String search) {
        this.search = search;
    }

    public TaskItem getSelectedTask() {
        return selectedTask;
    }

    public boolean isDetailsVisible() {
        return detailsVisible;
    }
}
