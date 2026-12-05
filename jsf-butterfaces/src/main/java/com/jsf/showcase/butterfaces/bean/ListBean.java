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

@Named
@RequestScoped
public class ListBean {

    @Inject
    private TaskRepository taskRepository;

    @Inject
    private TaskListRepository taskListRepository;

    @Inject
    private TagRepository tagRepository;

    private List<TaskList> allLists;
    private List<Tag> allTags;
    private TaskList currentList = new TaskList();
    private boolean editingList = false;
    private List<String> listColors = List.of(
            "#00478d", "#006e54", "#7b5c00", "#663900", "#4a005e",
            "#002f6c", "#003d3d", "#5c006e", "#6e001e", "#3e0000"
    );

    @PostConstruct
    public void init() {
        loadData();
    }

    public void loadData() {
        allLists = taskListRepository.findAllByOrderBySortOrderAsc();
        allTags = tagRepository.findAllByOrderByNameAsc();
    }

    public void editList(TaskList list) {
        this.editingList = true;
        this.currentList = list;
    }

    public void prepareCreateList() {
        this.editingList = false;
        this.currentList = new TaskList();
        this.currentList.setThemeColor("#00478d");
        this.currentList.setIcon("folder");
    }

    public void saveList() {
        if (currentList.getName() != null && !currentList.getName().trim().isEmpty()) {
            currentList.setName(currentList.getName().trim());
            if (!editingList) {
                currentList.setSortOrder(allLists.size());
            }
            taskListRepository.save(currentList);
            loadData();
        }
    }

    public void deleteList(TaskList list) {
        if (list != null && !list.isArchived()) {
            taskListRepository.delete(list);
            loadData();
        }
    }

    public void selectListColor(String color) {
        currentList.setThemeColor(color);
    }

    public List<TaskList> getAllLists() { return allLists; }
    public List<Tag> getAllTags() { return allTags; }
    public TaskList getCurrentList() { return currentList; }
    public void setCurrentList(TaskList currentList) { this.currentList = currentList; }
    public boolean isEditingList() { return editingList; }
    public void setEditingList(boolean editingList) { this.editingList = editingList; }
    public List<String> getListColors() { return listColors; }
}