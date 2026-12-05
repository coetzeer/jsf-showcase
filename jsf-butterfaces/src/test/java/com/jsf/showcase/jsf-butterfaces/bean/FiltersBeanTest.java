package com.jsf.showcase.butterfaces.bean;

import com.jsf.showcase.butterfaces.entity.EntryType;
import com.jsf.showcase.butterfaces.entity.Priority;
import com.jsf.showcase.butterfaces.entity.Status;
import com.jsf.showcase.butterfaces.entity.Task;
import com.jsf.showcase.butterfaces.entity.TaskList;
import com.jsf.showcase.butterfaces.entity.Tag;
import com.jsf.showcase.butterfaces.repository.TaskListRepository;
import com.jsf.showcase.butterfaces.repository.TaskRepository;
import com.jsf.showcase.butterfaces.repository.TagRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FiltersBeanTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private TagRepository tagRepository;

    @Mock
    private TaskListRepository taskListRepository;

    @InjectMocks
    private FiltersBean filtersBean;

    @Test
    void applyFiltersCallsRepository() {
        when(tagRepository.findAllByOrderByNameAsc()).thenReturn(List.of());
        when(taskListRepository.findAllByOrderBySortOrderAsc()).thenReturn(List.of());
        when(taskRepository.findAllFiltered(null, null, null, null, null, null, null)).thenReturn(List.of());

        filtersBean.applyFilters();

        assertNotNull(filtersBean.getFilteredTasks());
    }

    @Test
    void applyFiltersWithTagAndStatus() {
        when(tagRepository.findAllByOrderByNameAsc()).thenReturn(List.of());
        when(taskListRepository.findAllByOrderBySortOrderAsc()).thenReturn(List.of());
        when(taskRepository.findAllFiltered(1L, null, Status.DONE, null, null, null, null)).thenReturn(List.of());

        Tag tag = new Tag("Work");
        tag.setId(1L);
        filtersBean.setSelectedTag(tag);
        filtersBean.setSelectedStatus(Status.DONE);
        filtersBean.applyFilters();

        assertNotNull(filtersBean.getFilteredTasks());
    }

    @Test
    void clearFiltersResetsAllFields() {
        filtersBean.setSelectedTag(new Tag("x"));
        filtersBean.setSelectedStatus(Status.DONE);
        filtersBean.setDateFrom(LocalDate.of(2026, 12, 1));
        filtersBean.applyFilters();

        filtersBean.clearFilters();

        assertNull(filtersBean.getSelectedTag());
        assertNull(filtersBean.getSelectedStatus());
        assertNull(filtersBean.getDateFrom());
        assertNull(filtersBean.getDateTo());
        assertNull(filtersBean.getFilteredTasks());
    }

    @Test
    void enumGettersReturnAllValues() {
        assertEquals(5, filtersBean.getStatuses().length);
        assertEquals(3, filtersBean.getPriorities().length);
        assertEquals(3, filtersBean.getEntryTypes().length);
    }
}
