package com.jsf.showcase.icefaces.bean;

import com.jsf.showcase.icefaces.entity.TaskList;
import com.jsf.showcase.icefaces.entity.Tag;
import com.jsf.showcase.icefaces.repository.TaskListRepository;
import com.jsf.showcase.icefaces.repository.TagRepository;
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
    void defaultUserPreferences() {
        SettingsBean.UserPreferences prefs = settingsBean.getUserPreferences();
        assertNotNull(prefs);
    }

    @Test
    void userPreferencesIsSerializable() {
        assertTrue(settingsBean.getUserPreferences() instanceof java.io.Serializable);
    }

    @Test
    void initLoadsDataAndNotifications() {
        when(taskListRepository.findAllByOrderBySortOrderAsc()).thenReturn(List.of());
        when(tagRepository.findAllByOrderByNameAsc()).thenReturn(List.of());

        settingsBean.init();

        assertNotNull(settingsBean.getAllLists());
        assertNotNull(settingsBean.getAllTags());
        assertNotNull(settingsBean.getNotificationTypes());
        assertEquals(7, settingsBean.getNotificationTypes().size());
    }

    @Test
    void notificationTypesHaveExpectedIds() {
        settingsBean.init();
        List<String> ids = settingsBean.getNotificationTypes().stream()
                .map(SettingsBean.NotificationType::getId).toList();
        assertTrue(ids.contains("task-assigned"));
        assertTrue(ids.contains("task-overdue"));
        assertTrue(ids.contains("weekly-report"));
    }

    @Test
    void editListSetsEditingAndCurrentList() {
        TaskList list = new TaskList("Work");
        settingsBean.editList(list);
        assertTrue(settingsBean.isEditingList());
        assertSame(list, settingsBean.getCurrentList());
    }

    @Test
    void prepareCreateListResetsState() {
        settingsBean.editList(new TaskList("x"));
        settingsBean.prepareCreateList();
        assertFalse(settingsBean.isEditingList());
        assertNotNull(settingsBean.getCurrentList());
        assertEquals("#00478d", settingsBean.getCurrentList().getThemeColor());
        assertEquals("folder", settingsBean.getCurrentList().getIcon());
    }

    @Test
    void saveListIgnoresBlankName() {
        when(taskListRepository.findAllByOrderBySortOrderAsc()).thenReturn(List.of());
        settingsBean.getCurrentList().setName("   ");
        settingsBean.saveList();
        verify(taskListRepository, never()).save(any());
    }

    @Test
    void saveListSavesAndReloads() {
        when(taskListRepository.findAllByOrderBySortOrderAsc()).thenReturn(List.of());
        when(taskListRepository.save(any(TaskList.class))).thenAnswer(inv -> inv.getArgument(0));
        settingsBean.prepareCreateList();
        settingsBean.getCurrentList().setName("New List");
        settingsBean.saveList();
        verify(taskListRepository).save(settingsBean.getCurrentList());
    }

    @Test
    void deleteListRemovesList() {
        when(taskListRepository.findAllByOrderBySortOrderAsc()).thenReturn(List.of());
        TaskList list = new TaskList("Work");
        list.setArchived(false);
        settingsBean.deleteList(list);
        verify(taskListRepository).delete(list);
    }

    @Test
    void editTagSetsEditingAndCurrentTag() {
        Tag tag = new Tag("urgent");
        settingsBean.editTag(tag);
        assertTrue(settingsBean.isEditingTag());
        assertSame(tag, settingsBean.getCurrentTag());
    }

    @Test
    void prepareCreateTagResetsState() {
        settingsBean.editTag(new Tag("x"));
        settingsBean.prepareCreateTag();
        assertFalse(settingsBean.isEditingTag());
        assertNotNull(settingsBean.getCurrentTag());
    }

    @Test
    void saveTagIgnoresBlankName() {
        settingsBean.getCurrentTag().setName("   ");
        settingsBean.saveTag();
        verify(tagRepository, never()).save(any());
    }

    @Test
    void saveTagSavesAndReloads() {
        when(tagRepository.findAllByOrderByNameAsc()).thenReturn(List.of());
        when(tagRepository.save(any(Tag.class))).thenAnswer(inv -> inv.getArgument(0));
        settingsBean.prepareCreateTag();
        settingsBean.getCurrentTag().setName("New Tag");
        settingsBean.saveTag();
        verify(tagRepository).save(settingsBean.getCurrentTag());
    }

    @Test
    void selectListColorUpdatesCurrentList() {
        settingsBean.selectListColor("#ff0000");
        assertEquals("#ff0000", settingsBean.getCurrentList().getThemeColor());
    }

    @Test
    void selectTagColorUpdatesCurrentTag() {
        settingsBean.selectTagColor("#ff0000");
        assertEquals("#ff0000", settingsBean.getCurrentTag().getColor());
        assertNotNull(settingsBean.getCurrentTag().getTextColor());
    }

    @Test
    void resetToDefaultsResetsPreferencesAndNotifications() {
        settingsBean.init();
        settingsBean.resetToDefaults();
        assertNotNull(settingsBean.getUserPreferences());
        assertEquals(7, settingsBean.getNotificationTypes().size());
    }

    @Test
    void appVersionInfo() {
        assertEquals("1.0.0", settingsBean.getAppVersion());
        assertEquals("20261205", settingsBean.getBuildNumber());
        assertEquals("Mojarra 4.1.1 / PrimeFaces 14", settingsBean.getJsfImplementation());
    }

    @Test
    void importResultDefault() {
        SettingsBean.ImportResult result = new SettingsBean.ImportResult();
        assertFalse(result.isSuccess());
        assertNull(result.getMessage());
        assertEquals(0, result.getTasksImported());
    }

    @Test
    void importResultConstructorSetsValues() {
        SettingsBean.ImportResult result = new SettingsBean.ImportResult(true, "OK", 10, 2, 3);
        assertTrue(result.isSuccess());
        assertEquals("OK", result.getMessage());
        assertEquals(10, result.getTasksImported());
        assertEquals(2, result.getListsCreated());
        assertEquals(3, result.getTagsCreated());
    }

    @Test
    void notificationTypeGetterSetter() {
        SettingsBean.NotificationType nt = new SettingsBean.NotificationType("x", "X", "desc", true);
        assertEquals("x", nt.getId());
        assertEquals("X", nt.getLabel());
        assertEquals("desc", nt.getDescription());
        assertTrue(nt.isEnabled());
        nt.setEnabled(false);
        assertFalse(nt.isEnabled());
    }

    @Test
    void activeTabIndexGetterSetter() {
        settingsBean.setActiveTabIndex(2);
        assertEquals(2, settingsBean.getActiveTabIndex());
    }

    @Test
    void listColorsAndTagColorsReturnTenColors() {
        assertEquals(10, settingsBean.getListColors().size());
        assertEquals(10, settingsBean.getTagColors().size());
    }
}
