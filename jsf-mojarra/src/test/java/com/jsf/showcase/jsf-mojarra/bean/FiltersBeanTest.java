package com.jsf.showcase.mojarra.bean;

import com.jsf.showcase.mojarra.entity.EntryType;
import com.jsf.showcase.mojarra.entity.Priority;
import com.jsf.showcase.mojarra.entity.Status;
import com.jsf.showcase.mojarra.entity.EntryType;
import com.jsf.showcase.mojarra.entity.Priority;
import com.jsf.showcase.mojarra.entity.Status;
import com.jsf.showcase.mojarra.entity.Task;
import com.jsf.showcase.mojarra.entity.Tag;
import com.jsf.showcase.mojarra.repository.TagRepository;
import com.jsf.showcase.mojarra.repository.TaskRepository;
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
    void applyFilterHighPriority() {
        when(tagRepository.findAllByOrderByNameAsc()).thenReturn(List.of());
        when(taskRepository.findByPriorityAndStatusNotOrderByTargetDateAsc(Priority.P1_HIGH, Status.DONE))
                .thenReturn(List.of());

        filtersBean.applyFilter("high-priority");

        assertEquals("high-priority", filtersBean.getActiveFilter());
        assertNotNull(filtersBean.getFilteredTasks());
    }

    @Test
    void applyFilterDueThisWeek() {
        when(tagRepository.findAllByOrderByNameAsc()).thenReturn(List.of());
        when(taskRepository.findByTargetDateBetweenAndStatusNotOrderByTargetDateAsc(any(), any(), any(Status.class)))
                .thenReturn(List.of());

        filtersBean.applyFilter("due-this-week");

        assertEquals("due-this-week", filtersBean.getActiveFilter());
    }

    @Test
    void applyFilterBlocked() {
        when(tagRepository.findAllByOrderByNameAsc()).thenReturn(List.of());
        when(taskRepository.findByStatusOrderByTargetDateAsc(Status.BLOCKED)).thenReturn(List.of());

        filtersBean.applyFilter("blocked");

        assertEquals("blocked", filtersBean.getActiveFilter());
    }

    @Test
    void applyFilterCompleted() {
        when(tagRepository.findAllByOrderByNameAsc()).thenReturn(List.of());
        when(taskRepository.findByStatusOrderByUpdatedAtDesc(Status.DONE)).thenReturn(List.of());

        filtersBean.applyFilter("completed");

        assertEquals("completed", filtersBean.getActiveFilter());
    }

    @Test
    void toggleTagAddsAndRemoves() {
        filtersBean.toggleTag(1L);
        assertTrue(filtersBean.getSelectedTags().contains(1L));

        filtersBean.toggleTag(1L);
        assertFalse(filtersBean.getSelectedTags().contains(1L));
    }

    @Test
    void selectTagColorCalculatesTextColor() {
        filtersBean.selectTagColor("#000000");
        assertEquals("#000000", filtersBean.getNewTag().getColor());
        assertEquals("#FFFFFF", filtersBean.getNewTag().getTextColor());

        filtersBean.selectTagColor("#FFFFFF");
        assertEquals("#000000", filtersBean.getNewTag().getTextColor());
    }

    @Test
    void createTagSavesNewTag() {
        Tag tag = new Tag("NewTag");
        filtersBean.setNewTag(tag);
        when(tagRepository.save(any(Tag.class))).thenAnswer(inv -> inv.getArgument(0));
        when(tagRepository.findAllByOrderByNameAsc()).thenReturn(List.of(tag));

        filtersBean.createTag();

        verify(tagRepository).save(tag);
        assertNotNull(filtersBean.getNewTag().getName());
    }

    @Test
    void createTagIgnoresBlankName() {
        filtersBean.getNewTag().setName("   ");
        filtersBean.createTag();
        verify(tagRepository, never()).save(any());
    }

    @Test
    void countGettersDelegateToRepository() {
        when(taskRepository.countByPriorityAndStatusNot(Priority.P1_HIGH, Status.DONE)).thenReturn(5L);
        when(taskRepository.countByTargetDateBetweenAndStatusNot(any(LocalDate.class), any(LocalDate.class), any(Status.class)))
                .thenReturn(3L);
        when(taskRepository.countByAssigneeAndStatusNot("current-user", Status.DONE)).thenReturn(2L);
        when(taskRepository.countByStatus(Status.BLOCKED)).thenReturn(1L);
        when(taskRepository.countByTargetDateIsNullAndStatusNot(Status.DONE)).thenReturn(4L);
        when(taskRepository.countByStatus(Status.DONE)).thenReturn(6L);

        assertEquals(5L, filtersBean.getHighPriorityCount());
        assertEquals(3L, filtersBean.getDueThisWeekCount());
        assertEquals(2L, filtersBean.getAssignedToMeCount());
        assertEquals(1L, filtersBean.getBlockedCount());
        assertEquals(4L, filtersBean.getNoDueDateCount());
        assertEquals(6L, filtersBean.getCompletedCount());
    }

    @Test
    void activeFilterLabel() {
        filtersBean.setActiveFilter("high-priority");
        assertEquals("High Priority Bugs", filtersBean.getActiveFilterLabel());
        filtersBean.setActiveFilter("unknown");
        assertEquals("All Tasks", filtersBean.getActiveFilterLabel());
    }

    @Test
    void setSortOrderTriggersApplySort() {
        when(tagRepository.findAllByOrderByNameAsc()).thenReturn(List.of());
        when(taskRepository.findByStatusNotOrderByPriorityDescTargetDateAsc(any(Status.class))).thenReturn(List.of());

        filtersBean.setSortOrder("title-asc");

        assertEquals("title-asc", filtersBean.getSortOrder());
    }
}
