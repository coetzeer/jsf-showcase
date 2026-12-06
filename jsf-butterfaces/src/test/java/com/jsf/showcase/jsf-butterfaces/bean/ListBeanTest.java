package com.jsf.showcase.butterfaces.bean;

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

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ListBeanTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private TaskListRepository taskListRepository;

    @Mock
    private TagRepository tagRepository;

    @InjectMocks
    private ListBean listBean;

    @Test
    void loadDataLoadsListsAndTags() {
        when(taskListRepository.findAllByOrderBySortOrderAsc()).thenReturn(List.of());
        when(tagRepository.findAllByOrderByNameAsc()).thenReturn(List.of());

        listBean.loadData();

        assertNotNull(listBean.getAllLists());
        assertNotNull(listBean.getAllTags());
    }

    @Test
    void editListSetsEditingAndCurrentList() {
        TaskList list = new TaskList("Work");
        list.setId(1L);

        listBean.editList(list);

        assertTrue(listBean.isEditingList());
        assertSame(list, listBean.getCurrentList());
    }

    @Test
    void prepareCreateListResetsState() {
        listBean.prepareCreateList();

        assertFalse(listBean.isEditingList());
        assertNotNull(listBean.getCurrentList());
        assertEquals("#00478d", listBean.getCurrentList().getThemeColor());
        assertEquals("folder", listBean.getCurrentList().getIcon());
    }

    @Test
    void saveListCreatesNewList() {
        when(taskListRepository.findAllByOrderBySortOrderAsc()).thenReturn(List.of());
        when(taskListRepository.save(any(TaskList.class))).thenAnswer(inv -> inv.getArgument(0));

        listBean.loadData();
        listBean.prepareCreateList();
        listBean.getCurrentList().setName("New List");
        listBean.saveList();

        verify(taskListRepository).save(argThat(l -> "New List".equals(l.getName())));
    }

    @Test
    void saveListIgnoresBlankName() {
        listBean.prepareCreateList();
        listBean.getCurrentList().setName("   ");
        listBean.saveList();
        verify(taskListRepository, never()).save(any());
    }

    @Test
    void deleteListRemovesList() {
        TaskList list = new TaskList("Work");
        list.setId(1L);
        when(taskListRepository.findAllByOrderBySortOrderAsc()).thenReturn(List.of());

        listBean.deleteList(list);

        verify(taskListRepository).delete(list);
    }

    @Test
    void selectListColorUpdatesCurrentList() {
        listBean.prepareCreateList();
        listBean.selectListColor("#ff0000");
        assertEquals("#ff0000", listBean.getCurrentList().getThemeColor());
    }
}
