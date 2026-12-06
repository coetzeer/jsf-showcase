package com.jsf.showcase.mojarra.bean;

import com.jsf.showcase.mojarra.entity.TaskList;
import com.jsf.showcase.mojarra.entity.Tag;
import com.jsf.showcase.mojarra.repository.TaskListRepository;
import com.jsf.showcase.mojarra.repository.TagRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SettingsBeanTest {

    @Mock
    private TaskListRepository taskListRepository;

    @Mock
    private TagRepository tagRepository;

    @InjectMocks
    private SettingsBean settingsBean;

    @Test
    void loadDataLoadsListsAndTags() {
        when(taskListRepository.findAllByOrderBySortOrderAsc()).thenReturn(List.of());
        when(tagRepository.findAllByOrderByNameAsc()).thenReturn(List.of());

        settingsBean.loadData();

        assertNotNull(settingsBean.getAllLists());
        assertNotNull(settingsBean.getAllTags());
    }

    @Test
    void savePreferencesDoesNotThrow() {
        assertDoesNotThrow(settingsBean::savePreferences);
    }

    @Test
    void editListSetsEditingAndCurrentList() {
        TaskList list = new TaskList("Work");
        list.setId(1L);

        settingsBean.editList(list);

        assertTrue(settingsBean.isEditingList());
        assertSame(list, settingsBean.getCurrentList());
    }

    @Test
    void prepareCreateListResetsState() {
        settingsBean.prepareCreateList();

        assertFalse(settingsBean.isEditingList());
        assertNotNull(settingsBean.getCurrentList());
        assertEquals("#00478d", settingsBean.getCurrentList().getThemeColor());
        assertEquals("folder", settingsBean.getCurrentList().getIcon());
    }

    @Test
    void saveListCreatesNewList() {
        when(taskListRepository.findAllByOrderBySortOrderAsc()).thenReturn(List.of());
        when(taskListRepository.save(any(TaskList.class))).thenAnswer(inv -> inv.getArgument(0));

        settingsBean.loadData();
        settingsBean.prepareCreateList();
        settingsBean.getCurrentList().setName("New List");
        settingsBean.saveList();

        verify(taskListRepository).save(argThat(l -> "New List".equals(l.getName())));
    }

    @Test
    void saveListIgnoresBlankName() {
        settingsBean.prepareCreateList();
        settingsBean.getCurrentList().setName("   ");
        settingsBean.saveList();
        verify(taskListRepository, never()).save(any());
    }

    @Test
    void deleteListRemovesList() {
        TaskList list = new TaskList("Work");
        list.setId(1L);
        when(taskListRepository.findAllByOrderBySortOrderAsc()).thenReturn(List.of());

        settingsBean.deleteList(list);

        verify(taskListRepository).delete(list);
    }

    @Test
    void editTagSetsEditingAndCurrentTag() {
        Tag tag = new Tag("Work");

        settingsBean.editTag(tag);

        assertTrue(settingsBean.isEditingTag());
        assertSame(tag, settingsBean.getCurrentTag());
    }

    @Test
    void prepareCreateTagResetsState() {
        settingsBean.prepareCreateTag();

        assertFalse(settingsBean.isEditingTag());
        assertNotNull(settingsBean.getCurrentTag());
    }

    @Test
    void saveTagSavesNewTag() {
        when(tagRepository.save(any(Tag.class))).thenAnswer(inv -> inv.getArgument(0));
        when(tagRepository.findAllByOrderByNameAsc()).thenReturn(List.of());

        settingsBean.prepareCreateTag();
        settingsBean.getCurrentTag().setName("New Tag");
        settingsBean.saveTag();

        verify(tagRepository).save(argThat(t -> "New Tag".equals(t.getName())));
    }

    @Test
    void saveTagIgnoresBlankName() {
        settingsBean.prepareCreateTag();
        settingsBean.getCurrentTag().setName("   ");
        settingsBean.saveTag();
        verify(tagRepository, never()).save(any());
    }

    @Test
    void deleteTagRemovesTag() {
        Tag tag = new Tag("Work");
        when(tagRepository.findAllByOrderByNameAsc()).thenReturn(List.of());

        settingsBean.deleteTag(tag);

        verify(tagRepository).delete(tag);
    }

    @Test
    void selectTagColorCalculatesTextColor() {
        Tag tag = new Tag("T");
        settingsBean.setCurrentTag(tag);
        settingsBean.selectTagColor("#000000");
        assertEquals("#000000", tag.getColor());
        assertEquals("#FFFFFF", tag.getTextColor());

        settingsBean.selectTagColor("#FFFFFF");
        assertEquals("#000000", tag.getTextColor());
    }

    @Test
    void resetToDefaultsResetsPreferencesAndNotifications() {
        settingsBean.resetToDefaults();
        assertNotNull(settingsBean.getUserPreferences());
        assertFalse(settingsBean.getNotificationTypes().isEmpty());
    }

    @Test
    void handleFileUploadSetsImportResult() {
        org.primefaces.event.FileUploadEvent event = mock(org.primefaces.event.FileUploadEvent.class);
        settingsBean.handleFileUpload(event);

        assertNotNull(settingsBean.getImportResult());
        assertTrue(settingsBean.getImportResult().isSuccess());
    }

    @Test
    void gettersReturnDefaults() {
        assertEquals("1.0.0", settingsBean.getAppVersion());
        assertEquals("20261205", settingsBean.getBuildNumber());
        assertEquals("Mojarra 4.1.1 / PrimeFaces 14", settingsBean.getJsfImplementation());
    }
}
