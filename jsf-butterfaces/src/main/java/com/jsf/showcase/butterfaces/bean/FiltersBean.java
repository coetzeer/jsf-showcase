package com.jsf.showcase.butterfaces.bean;

import com.jsf.showcase.butterfaces.entity.Task;
import com.jsf.showcase.butterfaces.entity.Tag;
import com.jsf.showcase.butterfaces.entity.TaskList;
import com.jsf.showcase.butterfaces.entity.Status;
import com.jsf.showcase.butterfaces.entity.Priority;
import com.jsf.showcase.butterfaces.entity.EntryType;
import com.jsf.showcase.butterfaces.repository.TaskRepository;
import com.jsf.showcase.butterfaces.repository.TagRepository;
import com.jsf.showcase.butterfaces.repository.TaskListRepository;
import javax.annotation.PostConstruct;
import javax.enterprise.context.RequestScoped;
import javax.inject.Inject;
import javax.inject.Named;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@Named
@RequestScoped
public class FiltersBean {

    @Inject
    private TaskRepository taskRepository;

    @Inject
    private TagRepository tagRepository;

    @Inject
    private TaskListRepository taskListRepository;

    private Tag selectedTag;
    private TaskList selectedList;
    private Status selectedStatus;
    private Priority selectedPriority;
    private EntryType selectedEntryType;
    private LocalDate dateFrom;
    private LocalDate dateTo;
    private List<Task> filteredTasks;
    private List<Tag> allTags;
    private List<TaskList> allLists;

    @PostConstruct
    public void init() {
        allTags = tagRepository.findAllByOrderByNameAsc();
        allLists = taskListRepository.findAllByOrderBySortOrderAsc();
    }

    public void applyFilters() {
        filteredTasks = taskRepository.findAllFiltered(
                selectedTag != null ? selectedTag.getId() : null,
                selectedList != null ? selectedList.getId() : null,
                selectedStatus, 
                selectedPriority, selectedEntryType, dateFrom, dateTo);
    }

    public void clearFilters() {
        selectedTag = null;
        selectedList = null;
        selectedStatus = null;
        selectedPriority = null;
        selectedEntryType = null;
        dateFrom = null;
        dateTo = null;
        filteredTasks = null;
    }

    public Tag getSelectedTag() { return selectedTag; }
    public void setSelectedTag(Tag selectedTag) { this.selectedTag = selectedTag; }
    public TaskList getSelectedList() { return selectedList; }
    public void setSelectedList(TaskList selectedList) { this.selectedList = selectedList; }
    public Status getSelectedStatus() { return selectedStatus; }
    public void setSelectedStatus(Status selectedStatus) { this.selectedStatus = selectedStatus; }
    public Priority getSelectedPriority() { return selectedPriority; }
    public void setSelectedPriority(Priority selectedPriority) { this.selectedPriority = selectedPriority; }
    public EntryType getSelectedEntryType() { return selectedEntryType; }
    public void setSelectedEntryType(EntryType selectedEntryType) { this.selectedEntryType = selectedEntryType; }
    public LocalDate getDateFrom() { return dateFrom; }
    public void setDateFrom(LocalDate dateFrom) { this.dateFrom = dateFrom; }
    public LocalDate getDateTo() { return dateTo; }
    public void setDateTo(LocalDate dateTo) { this.dateTo = dateTo; }
    public List<Task> getFilteredTasks() { return filteredTasks; }
    public List<Tag> getAllTags() { return allTags; }
    public List<TaskList> getAllLists() { return allLists; }
    public Status[] getStatuses() { return Status.values(); }
    public Priority[] getPriorities() { return Priority.values(); }
    public EntryType[] getEntryTypes() { return EntryType.values(); }
}