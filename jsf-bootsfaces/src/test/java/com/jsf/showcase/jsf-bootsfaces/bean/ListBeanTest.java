package com.jsf.showcase.bootsfaces.bean;

import com.jsf.showcase.bootsfaces.entity.Task;
import com.jsf.showcase.bootsfaces.entity.TaskList;
import com.jsf.showcase.bootsfaces.repository.TaskListRepository;
import com.jsf.showcase.bootsfaces.repository.TaskRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ListBeanTest {

    @Mock
    private TaskListRepository taskListRepository;

    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private ListBean listBean;

    @Test
    void loadLists() {
        when(taskListRepository.findAllByOrderBySortOrderAsc()).thenReturn(List.of());
        listBean.loadLists();
        assertNotNull(listBean.getAllLists());
    }

    @Test
    void selectListLoadsTasksForList() {
        TaskList list = new TaskList("Work");
        list.setId(1L);
        when(taskListRepository.findAllByOrderBySortOrderAsc()).thenReturn(List.of(list));
        when(taskRepository.findByTaskListOrderByPriorityDescTargetDateAsc(list)).thenReturn(List.of());

        listBean.loadLists();
        listBean.selectList(list);

        assertSame(list, listBean.getSelectedList());
        assertNotNull(listBean.getListTasks());
    }

    @Test
    void selectListNullLoadsUnassignedTasks() {
        when(taskRepository.findByTaskListIsNullOrderByPriorityDescTargetDateAsc()).thenReturn(List.of());

        listBean.selectList(null);

        assertNull(listBean.getSelectedList());
        assertNotNull(listBean.getListTasks());
    }

    @Test
    void prepareCreateResetsState() {
        listBean.prepareCreate();

        assertFalse(listBean.isEditing());
        assertEquals("", listBean.getNewListName());
        assertTrue(listBean.isShowCreateDialog());
    }

    @Test
    void prepareEditPopulatesFields() {
        TaskList list = new TaskList("Work");
        list.setId(1L);
        list.setThemeColor("#ff0000");
        list.setIcon("star");

        listBean.prepareEdit(list);

        assertTrue(listBean.isEditing());
        assertSame(list, listBean.getSelectedList());
        assertEquals("Work", listBean.getNewListName());
        assertEquals("#ff0000", listBean.getNewListColor());
        assertEquals("star", listBean.getNewListIcon());
        assertTrue(listBean.isShowCreateDialog());
    }

    @Test
    void saveListCreatesNewList() {
        when(taskListRepository.findAllByOrderBySortOrderAsc()).thenReturn(List.of());
        when(taskListRepository.save(any(TaskList.class))).thenAnswer(inv -> inv.getArgument(0));

        listBean.loadLists();
        listBean.setNewListName("New List");
        listBean.saveList();

        verify(taskListRepository).save(argThat(l -> "New List".equals(l.getName())));
        assertFalse(listBean.isShowCreateDialog());
    }

    @Test
    void saveListIgnoresBlankName() {
        listBean.setNewListName("   ");
        listBean.saveList();
        verify(taskListRepository, never()).save(any());
    }

    @Test
    void deleteListArchivesRemovesAndClearsSelection() {
        TaskList list = new TaskList("Work");
        list.setId(1L);
        listBean.setSelectedList(list);
        when(taskListRepository.findAllByOrderBySortOrderAsc()).thenReturn(List.of(list));

        listBean.deleteList(list);

        verify(taskListRepository).delete(list);
        assertNull(listBean.getSelectedList());
    }

    @Test
    void reorderListsUpdatesSortOrder() {
        TaskList l1 = new TaskList("A");
        l1.setId(1L);
        TaskList l2 = new TaskList("B");
        l2.setId(2L);
        when(taskListRepository.findAllByOrderBySortOrderAsc()).thenReturn(List.of(l1, l2));
        when(taskListRepository.saveAll(anyList())).thenAnswer(inv -> inv.getArgument(0));

        listBean.loadLists();
        listBean.reorderLists();

        assertEquals(0, l1.getSortOrder());
        assertEquals(1, l2.getSortOrder());
        verify(taskListRepository).saveAll(List.of(l1, l2));
    }
}
