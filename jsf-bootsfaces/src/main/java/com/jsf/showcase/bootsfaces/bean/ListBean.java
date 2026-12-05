package com.jsf.showcase.bootsfaces.bean;

import com.jsf.showcase.bootsfaces.entity.Task;
import com.jsf.showcase.bootsfaces.entity.TaskList;
import com.jsf.showcase.bootsfaces.repository.TaskListRepository;
import com.jsf.showcase.bootsfaces.repository.TaskRepository;
import javax.annotation.PostConstruct;
import javax.enterprise.context.RequestScoped;
import javax.inject.Inject;
import javax.inject.Named;
import java.util.List;

@Named
@RequestScoped
public class ListBean {

    @Inject
    private TaskListRepository taskListRepository;

    @Inject
    private TaskRepository taskRepository;

    private List<TaskList> allLists;
    private TaskList selectedList;
    private List<Task> listTasks;
    private String newListName;
    private String newListColor = "#00478d";
    private String newListIcon = "folder";
    private boolean showCreateDialog = false;
    private boolean editing = false;

    @PostConstruct
    public void init() {
        loadLists();
    }

    public void loadLists() {
        allLists = taskListRepository.findAllByOrderBySortOrderAsc();
    }

    public void selectList(TaskList list) {
        this.selectedList = list;
        if (list != null) {
            listTasks = taskRepository.findByTaskListOrderByPriorityDescTargetDateAsc(list);
        } else {
            listTasks = taskRepository.findByTaskListIsNullOrderByPriorityDescTargetDateAsc();
        }
    }

    public void prepareCreate() {
        this.editing = false;
        this.newListName = "";
        this.newListColor = "#00478d";
        this.newListIcon = "folder";
        this.showCreateDialog = true;
    }

    public void prepareEdit(TaskList list) {
        this.editing = true;
        this.selectedList = list;
        this.newListName = list.getName();
        this.newListColor = list.getThemeColor();
        this.newListIcon = list.getIcon();
        this.showCreateDialog = true;
    }

    public void saveList() {
        if (newListName != null && !newListName.trim().isEmpty()) {
            TaskList list;
            if (editing && selectedList != null) {
                list = selectedList;
            } else {
                list = new TaskList();
                list.setSortOrder(allLists.size());
            }
            list.setName(newListName.trim());
            list.setThemeColor(newListColor);
            list.setIcon(newListIcon);
            taskListRepository.save(list);
            loadLists();
            showCreateDialog = false;
        }
    }

    public void deleteList(TaskList list) {
        if (list != null && !list.isArchived()) {
            taskListRepository.delete(list);
            loadLists();
            if (selectedList != null && selectedList.getId().equals(list.getId())) {
                selectedList = null;
                listTasks = null;
            }
        }
    }

    public void reorderLists() {
        for (int i = 0; i < allLists.size(); i++) {
            allLists.get(i).setSortOrder(i);
        }
        taskListRepository.saveAll(allLists);
    }

    // Getters and Setters
    public List<TaskList> getAllLists() { return allLists; }
    public TaskList getSelectedList() { return selectedList; }
    public void setSelectedList(TaskList selectedList) { this.selectedList = selectedList; }
    public List<Task> getListTasks() { return listTasks; }
    public String getNewListName() { return newListName; }
    public void setNewListName(String newListName) { this.newListName = newListName; }
    public String getNewListColor() { return newListColor; }
    public void setNewListColor(String newListColor) { this.newListColor = newListColor; }
    public String getNewListIcon() { return newListIcon; }
    public void setNewListIcon(String newListIcon) { this.newListIcon = newListIcon; }
    public boolean isShowCreateDialog() { return showCreateDialog; }
    public void setShowCreateDialog(boolean showCreateDialog) { this.showCreateDialog = showCreateDialog; }
    public boolean isEditing() { return editing; }
}