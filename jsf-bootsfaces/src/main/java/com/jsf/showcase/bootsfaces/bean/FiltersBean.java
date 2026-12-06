package com.jsf.showcase.bootsfaces.bean;

import com.jsf.showcase.bootsfaces.entity.Task;
import com.jsf.showcase.bootsfaces.entity.Tag;
import com.jsf.showcase.bootsfaces.entity.Priority;
import com.jsf.showcase.bootsfaces.entity.Status;
import com.jsf.showcase.bootsfaces.repository.TaskRepository;
import com.jsf.showcase.bootsfaces.repository.TagRepository;
import javax.annotation.PostConstruct;
import javax.enterprise.context.RequestScoped;
import javax.inject.Inject;
import javax.inject.Named;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Named
@RequestScoped
public class FiltersBean {

    @Inject
    private TaskRepository taskRepository;

    @Inject
    private TagRepository tagRepository;

    private String activeFilter = "high-priority";
    private String sortOrder = "priority-desc";
    private List<Task> filteredTasks;
    private List<Tag> allTags;
    private Set<Long> selectedTags = new java.util.HashSet<>();
    private Tag newTag = new Tag();
    private List<String> tagColors = List.of(
            "#00478d", "#006e54", "#7b5c00", "#663900", "#4a005e",
            "#002f6c", "#003d3d", "#5c006e", "#6e001e", "#3e0000"
    );

    @PostConstruct
    public void init() {
        allTags = tagRepository.findAllByOrderByNameAsc();
        applyFilter(activeFilter);
    }

    public void applyFilter(String filter) {
        this.activeFilter = filter;
        LocalDate today = LocalDate.now();
        LocalDate weekEnd = today.plusDays(7);

        switch (filter) {
            case "high-priority":
                filteredTasks = taskRepository.findByPriorityAndStatusNotOrderByTargetDateAsc(
                        Priority.P1_HIGH, Status.DONE);
                break;
            case "due-this-week":
                filteredTasks = taskRepository.findByTargetDateBetweenAndStatusNotOrderByTargetDateAsc(
                        today, weekEnd, Status.DONE);
                break;
            case "assigned-to-me":
                filteredTasks = taskRepository.findByAssigneeAndStatusNotOrderByPriorityDescTargetDateAsc(
                        "current-user", Status.DONE);
                break;
            case "blocked":
                filteredTasks = taskRepository.findByStatusOrderByTargetDateAsc(Status.BLOCKED);
                break;
            case "no-due-date":
                filteredTasks = taskRepository.findByTargetDateIsNullAndStatusNotOrderByPriorityDescCreatedAtDesc(
                        Status.DONE);
                break;
            case "completed":
                filteredTasks = taskRepository.findByStatusOrderByUpdatedAtDesc(Status.DONE);
                break;
            default:
                filteredTasks = taskRepository.findByStatusNotOrderByPriorityDescTargetDateAsc(Status.DONE);
        }

        // Apply tag filter
        if (!selectedTags.isEmpty()) {
            filteredTasks = filteredTasks.stream()
                    .filter(t -> t.getTags().stream().anyMatch(tag -> selectedTags.contains(tag.getId())))
                    .collect(Collectors.toList());
        }

        // Apply sort
        applySort();
    }

    private void applySort() {
        if (filteredTasks == null) return;
        filteredTasks = new ArrayList<>(filteredTasks);

        switch (sortOrder) {
            case "due-date-asc":
                filteredTasks.sort((a, b) -> {
                    if (a.getTargetDate() == null && b.getTargetDate() == null) return 0;
                    if (a.getTargetDate() == null) return 1;
                    if (b.getTargetDate() == null) return -1;
                    return a.getTargetDate().compareTo(b.getTargetDate());
                });
                break;
            case "due-date-desc":
                filteredTasks.sort((a, b) -> {
                    if (a.getTargetDate() == null && b.getTargetDate() == null) return 0;
                    if (a.getTargetDate() == null) return 1;
                    if (b.getTargetDate() == null) return -1;
                    return b.getTargetDate().compareTo(a.getTargetDate());
                });
                break;
            case "created-desc":
                filteredTasks.sort((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()));
                break;
            case "title-asc":
                filteredTasks.sort((a, b) -> a.getTitle().compareToIgnoreCase(b.getTitle()));
                break;
            case "priority-desc":
            default:
                filteredTasks.sort((a, b) -> b.getPriority().ordinal() - a.getPriority().ordinal());
        }
    }

    public void toggleTag(Long tagId) {
        if (selectedTags.contains(tagId)) {
            selectedTags.remove(tagId);
        } else {
            selectedTags.add(tagId);
        }
        applyFilter(activeFilter);
    }

    public void selectTagColor(String color) {
        newTag.setColor(color);
        // Calculate text color based on background
        newTag.setTextColor(calculateTextColor(color));
    }

    private String calculateTextColor(String bgColor) {
        // Simple luminance calculation
        String hex = bgColor.replace("#", "");
        int r = Integer.parseInt(hex.substring(0, 2), 16);
        int g = Integer.parseInt(hex.substring(2, 4), 16);
        int b = Integer.parseInt(hex.substring(4, 6), 16);
        double luminance = (0.299 * r + 0.587 * g + 0.114 * b) / 255;
        return luminance > 0.5 ? "#000000" : "#FFFFFF";
    }

    public void createTag() {
        if (newTag.getName() != null && !newTag.getName().trim().isEmpty()) {
            newTag.setName(newTag.getName().trim());
            tagRepository.save(newTag);
            allTags = tagRepository.findAllByOrderByNameAsc();
            newTag = new Tag();
        }
    }

    // Count getters
    public long getHighPriorityCount() {
        return taskRepository.countByPriorityAndStatusNot(Priority.P1_HIGH, Status.DONE);
    }

    public long getDueThisWeekCount() {
        LocalDate today = LocalDate.now();
        return taskRepository.countByTargetDateBetweenAndStatusNot(today, today.plusDays(7), Status.DONE);
    }

    public long getAssignedToMeCount() {
        return taskRepository.countByAssigneeAndStatusNot("current-user", Status.DONE);
    }

    public long getBlockedCount() {
        return taskRepository.countByStatus(Status.BLOCKED);
    }

    public long getNoDueDateCount() {
        return taskRepository.countByTargetDateIsNullAndStatusNot(Status.DONE);
    }

    public long getCompletedCount() {
        return taskRepository.countByStatus(Status.DONE);
    }

    // Getters
    public String getActiveFilter() { return activeFilter; }
    public void setActiveFilter(String activeFilter) { this.activeFilter = activeFilter; }
    public String getSortOrder() { return sortOrder; }
    public void setSortOrder(String sortOrder) { this.sortOrder = sortOrder; applySort(); }
    public List<Task> getFilteredTasks() { return filteredTasks; }
    public List<Tag> getAllTags() { return allTags; }
    public Set<Long> getSelectedTags() { return selectedTags; }
    public Tag getNewTag() { return newTag; }
    public void setNewTag(Tag newTag) { this.newTag = newTag; }
    public List<String> getTagColors() { return tagColors; }
    public int getFilteredTaskCount() { return filteredTasks != null ? filteredTasks.size() : 0; }
    public String getActiveFilterLabel() {
        return switch (activeFilter) {
            case "high-priority" -> "High Priority Bugs";
            case "due-this-week" -> "Due This Week";
            case "assigned-to-me" -> "Assigned to Me";
            case "blocked" -> "Blocked Tasks";
            case "no-due-date" -> "No Due Date";
            case "completed" -> "Completed";
            default -> "All Tasks";
        };
    }
}