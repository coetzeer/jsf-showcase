package com.jsf.showcase.icefaces.bean;

import com.jsf.showcase.icefaces.entity.EntryType;
import com.jsf.showcase.icefaces.entity.Priority;
import com.jsf.showcase.icefaces.entity.Status;
import com.jsf.showcase.icefaces.entity.Tag;
import com.jsf.showcase.icefaces.entity.Task;
import com.jsf.showcase.icefaces.repository.TaskRepository;
import com.jsf.showcase.icefaces.repository.TagRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FiltersBeanTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private TagRepository tagRepository;

    @InjectMocks
    private FiltersBean filtersBean;

    @Test
    void initAppliesActiveFilter() {
        when(tagRepository.findAllByOrderByNameAsc()).thenReturn(List.of());
        when(taskRepository.findByPriorityAndStatusNotOrderByTargetDateAsc(any(Priority.class), any(Status.class)))
                .thenReturn(List.of());

        filtersBean.init();

        assertEquals("high-priority", filtersBean.getActiveFilter());
        assertNotNull(filtersBean.getFilteredTasks());
    }

    @Test
    void applyFilterHighPriority() {
        when(taskRepository.findByPriorityAndStatusNotOrderByTargetDateAsc(Priority.P1_HIGH, Status.DONE))
                .thenReturn(List.of());

        filtersBean.applyFilter("high-priority");

        assertEquals("high-priority", filtersBean.getActiveFilter());
        assertNotNull(filtersBean.getFilteredTasks());
    }

    @Test
    void applyFilterDueThisWeek() {
        when(taskRepository.findByTargetDateBetweenAndStatusNotOrderByTargetDateAsc(
                any(LocalDate.class), any(LocalDate.class), any(Status.class))).thenReturn(List.of());

        filtersBean.applyFilter("due-this-week");

        assertEquals("due-this-week", filtersBean.getActiveFilter());
    }

    @Test
    void applyFilterBlocked() {
        when(taskRepository.findByStatusOrderByTargetDateAsc(Status.BLOCKED)).thenReturn(List.of());

        filtersBean.applyFilter("blocked");

        assertEquals("blocked", filtersBean.getActiveFilter());
    }

    @Test
    void applyFilterCompleted() {
        when(taskRepository.findByStatusOrderByUpdatedAtDesc(Status.DONE)).thenReturn(List.of());

        filtersBean.applyFilter("completed");

        assertEquals("completed", filtersBean.getActiveFilter());
    }

    @Test
    void applyFilterDefault() {
        when(taskRepository.findByStatusNotOrderByPriorityDescTargetDateAsc(any(Status.class))).thenReturn(List.of());

        filtersBean.applyFilter("unknown-filter");

        assertEquals("unknown-filter", filtersBean.getActiveFilter());
    }

    @Test
    void toggleTagAddsAndRemoves() {
        filtersBean.toggleTag(1L);
        assertTrue(filtersBean.getSelectedTags().contains(1L));
        filtersBean.toggleTag(1L);
        assertFalse(filtersBean.getSelectedTags().contains(1L));
    }

    @Test
    void selectTagColorUpdatesNewTag() {
        filtersBean.selectTagColor("#ff0000");
        assertEquals("#ff0000", filtersBean.getNewTag().getColor());
        assertNotNull(filtersBean.getNewTag().getTextColor());
    }

    @Test
    void calculateTextColorReturnsBlackForLightBg() {
        FiltersBean bean = new FiltersBean();
        // use reflection-free approach via selectTagColor which calls calculateTextColor
        bean.selectTagColor("#ffffff");
        assertEquals("#000000", bean.getNewTag().getTextColor());
    }

    @Test
    void calculateTextColorReturnsWhiteForDarkBg() {
        FiltersBean bean = new FiltersBean();
        bean.selectTagColor("#000000");
        assertEquals("#FFFFFF", bean.getNewTag().getTextColor());
    }

    @Test
    void createTagIgnoresBlankName() {
        when(tagRepository.findAllByOrderByNameAsc()).thenReturn(List.of());
        filtersBean.getNewTag().setName("   ");
        filtersBean.createTag();
        verify(tagRepository, never()).save(any());
    }

    @Test
    void createTagSavesAndResets() {
        when(tagRepository.findAllByOrderByNameAsc()).thenReturn(List.of());
        when(tagRepository.save(any(Tag.class))).thenAnswer(inv -> inv.getArgument(0));
        filtersBean.getNewTag().setName("  New Tag  ");
        filtersBean.createTag();

        verify(tagRepository).save(argThat(t -> "New Tag".equals(t.getName())));
        assertNotNull(filtersBean.getNewTag().getName());
        assertTrue(filtersBean.getNewTag().getName().isEmpty());
    }

    @Test
    void countGettersDelegateToRepository() {
        when(taskRepository.countByPriorityAndStatusNot(Priority.P1_HIGH, Status.DONE)).thenReturn(5L);
        when(taskRepository.countByTargetDateBetweenAndStatusNot(any(LocalDate.class), any(LocalDate.class), any(Status.class)))
                .thenReturn(3L);
        when(taskRepository.countByAssigneeAndStatusNot("current-user", Status.DONE)).thenReturn(2L);
        when(taskRepository.countByStatus(Status.BLOCKED)).thenReturn(1L);
        when(taskRepository.countByTargetDateIsNullAndStatusNot(Status.DONE)).thenReturn(4L);
        when(taskRepository.countByStatus(Status.DONE)).thenReturn(7L);

        assertEquals(5, filtersBean.getHighPriorityCount());
        assertEquals(3, filtersBean.getDueThisWeekCount());
        assertEquals(2, filtersBean.getAssignedToMeCount());
        assertEquals(1, filtersBean.getBlockedCount());
        assertEquals(4, filtersBean.getNoDueDateCount());
        assertEquals(7, filtersBean.getCompletedCount());
    }

    @Test
    void activeFilterLabelReturnsLabels() {
        filtersBean.setActiveFilter("high-priority");
        assertEquals("High Priority Bugs", filtersBean.getActiveFilterLabel());
        filtersBean.setActiveFilter("due-this-week");
        assertEquals("Due This Week", filtersBean.getActiveFilterLabel());
        filtersBean.setActiveFilter("assigned-to-me");
        assertEquals("Assigned to Me", filtersBean.getActiveFilterLabel());
        filtersBean.setActiveFilter("blocked");
        assertEquals("Blocked Tasks", filtersBean.getActiveFilterLabel());
        filtersBean.setActiveFilter("no-due-date");
        assertEquals("No Due Date", filtersBean.getActiveFilterLabel());
        filtersBean.setActiveFilter("completed");
        assertEquals("Completed", filtersBean.getActiveFilterLabel());
        filtersBean.setActiveFilter("other");
        assertEquals("All Tasks", filtersBean.getActiveFilterLabel());
    }

    @Test
    void tagColorsReturnsTenColors() {
        assertEquals(10, filtersBean.getTagColors().size());
    }

    @Test
    void getFilteredTaskCountReturnsSize() {
        filtersBean.applyFilter("high-priority");
        when(taskRepository.findByPriorityAndStatusNotOrderByTargetDateAsc(any(Priority.class), any(Status.class)))
                .thenReturn(List.of(new Task(), new Task()));
        filtersBean.applyFilter("high-priority");
        assertEquals(2, filtersBean.getFilteredTaskCount());
    }

    @Test
    void setSortOrderCallsApplySort() {
        when(taskRepository.findByPriorityAndStatusNotOrderByTargetDateAsc(any(Priority.class), any(Status.class)))
                .thenReturn(List.of(new Task("A"), new Task("B")));
        filtersBean.init();
        filtersBean.setSortOrder("title-asc");
        assertEquals("title-asc", filtersBean.getSortOrder());
    }
}
