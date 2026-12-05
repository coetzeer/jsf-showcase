package com.jsf.showcase.butterfaces.reducedscope.model;

import java.io.Serializable;
import java.util.Date;

/**
 * Lightweight demo record used by the component gallery. This is deliberately
 * not a JPA entity: the reduced-scope galleries keep their backing data in
 * memory so the focus stays on the UI library.
 */
public class TaskItem implements Serializable {

    private static final long serialVersionUID = 1L;

    private long id;
    private String title;
    private String priority;
    private String status;
    private boolean important;
    private Date dueDate;
    private int estimate;
    private String notes;

    public TaskItem() {
    }

    public TaskItem(long id, String title, String priority, String status, boolean important,
                    Date dueDate, int estimate, String notes) {
        this.id = id;
        this.title = title;
        this.priority = priority;
        this.status = status;
        this.important = important;
        this.dueDate = dueDate;
        this.estimate = estimate;
        this.notes = notes;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public String getPriorityKey() {
        return priority == null ? "low" : priority.toLowerCase();
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public boolean isImportant() {
        return important;
    }

    public void setImportant(boolean important) {
        this.important = important;
    }

    public Date getDueDate() {
        return dueDate;
    }

    public void setDueDate(Date dueDate) {
        this.dueDate = dueDate;
    }

    public int getEstimate() {
        return estimate;
    }

    public void setEstimate(int estimate) {
        this.estimate = estimate;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
