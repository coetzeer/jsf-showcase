package com.jsf.showcase.icefaces.bean;

import com.jsf.showcase.icefaces.entity.TaskList;
import com.jsf.showcase.icefaces.entity.Task;
import com.jsf.showcase.icefaces.repository.TaskListRepository;
import com.jsf.showcase.icefaces.repository.TaskRepository;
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
    void loadListsLoadsAllLists() {
        when(taskListRepository.findAllByOrderBySortOrderAsc()).thenReturn(List.of());

        listBean.loadLists();

        assertNotNull(listBean.getAllLists());
    }

    @Test
    void selectListSetsSelectedAndLoadsTasks() {
        TaskList list = new TaskList("Work");
        list.setId(1L);
        when(taskRepository.findByTaskListOrderByPriorityDescTargetDateAsc(list)).thenReturn(List.of());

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
        listBean.prepareEdit(new TaskList("x"));
        listBean.prepareCreate();

        assertFalse(listBean.isEditing());
        assertTrue(listBean.isShowCreateDialog());
        assertEquals("", listBean.getNewListName());
        assertEquals("#00478d", listBean.getNewListColor());
        assertEquals("folder", listBean.getNewListIcon());
    }

    @Test
    void prepareEditPopulatesFromList() {
        TaskList list = new TaskList("Work");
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
        listBean.prepareCreate();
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
    void saveListEditsExistingList() {
        TaskList list = new TaskList("Old");
        list.setId(5L);
        when(taskListRepository.findAllByOrderBySortOrderAsc()).thenReturn(List.of());
        when(taskListRepository.save(any(TaskList.class))).thenAnswer(inv -> inv.getArgument(0));

        listBean.prepareEdit(list);
        listBean.setNewListName("Renamed");
        listBean.saveList();

        verify(taskListRepository).save(list);
        assertEquals("Renamed", list.getName());
    }

    @Test
    void deleteListRemovesList() {
        TaskList list = new TaskList("Work");
        list.setId(1L);
        list.setArchived(false);
        when(taskListRepository.findAllByOrderBySortOrderAsc()).thenReturn(List.of());

        listBean.deleteList(list);

        verify(taskListRepository).delete(list);
    }

    @Test
    void deleteListSkipsArchived() {
        TaskList list = new TaskList("Archived");
        list.setArchived(true);

        listBean.deleteList(list);

        verify(taskListRepository, never()).delete(list);
    }

    @Test
    void reorderListsSetsSequentialSortOrders() {
        TaskList l1 = new TaskList("A");
        TaskList l2 = new TaskList("B");
        when(taskListRepository.findAllByOrderBySortOrderAsc()).thenReturn(List.of(l1, l2));
        when(taskListRepository.saveAll(anyList())).thenAnswer(inv -> inv.getArgument(0));

        listBean.loadLists();
        listBean.reorderLists();

        assertEquals(0, l1.getSortOrder());
        assertEquals(1, l2.getSortOrder());
        verify(taskListRepository).saveAll(List.of(l1, l2));
    }
}
