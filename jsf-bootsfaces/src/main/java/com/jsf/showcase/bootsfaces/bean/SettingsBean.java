package com.jsf.showcase.bootsfaces.bean;

import com.jsf.showcase.bootsfaces.entity.TaskList;
import com.jsf.showcase.bootsfaces.entity.Tag;
import com.jsf.showcase.bootsfaces.repository.TaskListRepository;
import com.jsf.showcase.bootsfaces.repository.TagRepository;
import javax.annotation.PostConstruct;
import javax.enterprise.context.SessionScoped;
import javax.inject.Inject;
import javax.inject.Named;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Named
@SessionScoped
public class SettingsBean implements Serializable {

    @Inject
    private TaskListRepository taskListRepository;

    @Inject
    private TagRepository tagRepository;

    private UserPreferences userPreferences = new UserPreferences();
    private List<TaskList> allLists;
    private List<Tag> allTags;
    private List<NotificationType> notificationTypes;
    private int activeTabIndex = 0;
    private TaskList currentList = new TaskList();
    private Tag currentTag = new Tag();
    private boolean editingList = false;
    private boolean editingTag = false;
    private List<String> listColors = List.of(
            "#00478d", "#006e54", "#7b5c00", "#663900", "#4a005e",
            "#002f6c", "#003d3d", "#5c006e", "#6e001e", "#3e0000"
    );
    private List<String> tagColors = List.of(
            "#00478d", "#006e54", "#7b5c00", "#663900", "#4a005e",
            "#002f6c", "#003d3d", "#5c006e", "#6e001e", "#3e0000"
    );
    private ImportResult importResult = new ImportResult();

    @PostConstruct
    public void init() {
        loadData();
        initNotifications();
    }

    public void loadData() {
        allLists = taskListRepository.findAllByOrderBySortOrderAsc();
        allTags = tagRepository.findAllByOrderByNameAsc();
    }

    private void initNotifications() {
        notificationTypes = new ArrayList<>();
        notificationTypes.add(new NotificationType("task-assigned", "Task Assigned", "When a task is assigned to you", true));
        notificationTypes.add(new NotificationType("task-due-soon", "Task Due Soon", "Reminder 24 hours before due date", true));
        notificationTypes.add(new NotificationType("task-overdue", "Task Overdue", "When a task becomes overdue", true));
        notificationTypes.add(new NotificationType("task-completed", "Task Completed", "When a task you created is completed", false));
        notificationTypes.add(new NotificationType("mention", "Mentions", "When you're mentioned in a comment", true));
        notificationTypes.add(new NotificationType("daily-summary", "Daily Summary", "Morning summary of today's tasks", false));
        notificationTypes.add(new NotificationType("weekly-report", "Weekly Report", "Weekly productivity report", false));
    }

    public void savePreferences() {
        // Persist to database/localStorage
    }

    public void updateNotification(NotificationType notif) {
        // Persist notification preference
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

    public void editTag(Tag tag) {
        this.editingTag = true;
        this.currentTag = tag;
    }

    public void prepareCreateTag() {
        this.editingTag = false;
        this.currentTag = new Tag();
    }

    public void saveTag() {
        if (currentTag.getName() != null && !currentTag.getName().trim().isEmpty()) {
            currentTag.setName(currentTag.getName().trim());
            tagRepository.save(currentTag);
            loadData();
        }
    }

    public void deleteTag(Tag tag) {
        if (tag != null) {
            tagRepository.delete(tag);
            loadData();
        }
    }

    public void selectTagColor(String color) {
        currentTag.setColor(color);
        currentTag.setTextColor(calculateTextColor(color));
    }

    private String calculateTextColor(String bgColor) {
        String hex = bgColor.replace("#", "");
        int r = Integer.parseInt(hex.substring(0, 2), 16);
        int g = Integer.parseInt(hex.substring(2, 4), 16);
        int b = Integer.parseInt(hex.substring(4, 6), 16);
        double luminance = (0.299 * r + 0.587 * g + 0.114 * b) / 255;
        return luminance > 0.5 ? "#000000" : "#FFFFFF";
    }

    public void exportJSON() {
        // Trigger download
    }

    public void exportCSV() {
        // Trigger download
    }

    // File upload not available in BootsFaces (no PrimeFaces)
    // public void handleFileUpload(org.primefaces.event.FileUploadEvent event) {
    //     importResult = new ImportResult(true, "Import completed successfully", 42, 3, 5);
    // }

    public void deleteAllCompleted() {
        // Delete all completed tasks
    }

    public void resetToDefaults() {
        userPreferences = new UserPreferences();
        initNotifications();
    }

    public void deleteAccount() {
        // Delete account
    }

    // Getters and Setters
    public UserPreferences getUserPreferences() { return userPreferences; }
    public void setUserPreferences(UserPreferences userPreferences) { this.userPreferences = userPreferences; }
    public List<TaskList> getAllLists() { return allLists; }
    public List<Tag> getAllTags() { return allTags; }
    public List<NotificationType> getNotificationTypes() { return notificationTypes; }
    public int getActiveTabIndex() { return activeTabIndex; }
    public void setActiveTabIndex(int activeTabIndex) { this.activeTabIndex = activeTabIndex; }
    public TaskList getCurrentList() { return currentList; }
    public void setCurrentList(TaskList currentList) { this.currentList = currentList; }
    public Tag getCurrentTag() { return currentTag; }
    public void setCurrentTag(Tag currentTag) { this.currentTag = currentTag; }
    public boolean isEditingList() { return editingList; }
    public void setEditingList(boolean editingList) { this.editingList = editingList; }
    public boolean isEditingTag() { return editingTag; }
    public void setEditingTag(boolean editingTag) { this.editingTag = editingTag; }
    public List<String> getListColors() { return listColors; }
    public List<String> getTagColors() { return tagColors; }
    public ImportResult getImportResult() { return importResult; }
    public String getAppVersion() { return "1.0.0"; }
    public String getBuildNumber() { return "20261205"; }
    public String getJsfImplementation() { return "Mojarra 4.1.1 / PrimeFaces 14"; }

    public static class UserPreferences implements Serializable {
        private String theme = "system";
        private String density = "comfortable";
        private boolean animationsEnabled = true;
        private String startupView = "dashboard";
        private String defaultTaskListId = "";
        private String defaultPriority = "P3_LOW";
        private boolean autoSaveDrafts = true;
        private boolean confirmDelete = true;
        private boolean showCompleted = false;
        private String weekStartDay = "MONDAY";
        private boolean inAppNotificationsEnabled = true;
        private boolean notificationSound = false;
        private int notificationDuration = 5;
    }

    public static class NotificationType implements Serializable {
        private String id;
        private String label;
        private String description;
        private boolean enabled;

        public NotificationType(String id, String label, String description, boolean enabled) {
            this.id = id;
            this.label = label;
            this.description = description;
            this.enabled = enabled;
        }

        public String getId() { return id; }
        public String getLabel() { return label; }
        public String getDescription() { return description; }
        public boolean isEnabled() { return enabled; }
        public void setEnabled(boolean enabled) { this.enabled = enabled; }
    }

    public static class ImportResult implements Serializable {
        private boolean success;
        private String message;
        private int tasksImported;
        private int listsCreated;
        private int tagsCreated;

        public ImportResult() {}

        public ImportResult(boolean success, String message, int tasksImported, int listsCreated, int tagsCreated) {
            this.success = success;
            this.message = message;
            this.tasksImported = tasksImported;
            this.listsCreated = listsCreated;
            this.tagsCreated = tagsCreated;
        }

        public boolean isSuccess() { return success; }
        public String getMessage() { return message; }
        public int getTasksImported() { return tasksImported; }
        public int getListsCreated() { return listsCreated; }
        public int getTagsCreated() { return tagsCreated; }
    }
}