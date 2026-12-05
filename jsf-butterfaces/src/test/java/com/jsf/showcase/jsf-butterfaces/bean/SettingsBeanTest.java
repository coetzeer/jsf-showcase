package com.jsf.showcase.butterfaces.bean;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SettingsBeanTest {

    @Test
    void defaultValues() {
        SettingsBean settings = new SettingsBean();
        assertEquals("light", settings.getTheme());
        assertFalse(settings.isCompactMode());
        assertTrue(settings.isShowAnimations());
        assertEquals(20, settings.getPageSize());
        assertEquals("yyyy-MM-dd", settings.getDateFormat());
        assertEquals("HH:mm", settings.getTimeFormat());
        assertTrue(settings.isAutoSave());
        assertTrue(settings.isNotificationsEnabled());
        assertEquals("dashboard", settings.getDefaultView());
    }

    @Test
    void settersUpdateValues() {
        SettingsBean settings = new SettingsBean();
        settings.setTheme("dark");
        settings.setCompactMode(true);
        settings.setShowAnimations(false);
        settings.setPageSize(50);
        settings.setDateFormat("dd/MM/yyyy");
        settings.setTimeFormat("hh:mm a");
        settings.setAutoSave(false);
        settings.setNotificationsEnabled(false);
        settings.setDefaultView("kanban");

        assertEquals("dark", settings.getTheme());
        assertTrue(settings.isCompactMode());
        assertFalse(settings.isShowAnimations());
        assertEquals(50, settings.getPageSize());
        assertEquals("dd/MM/yyyy", settings.getDateFormat());
        assertEquals("hh:mm a", settings.getTimeFormat());
        assertFalse(settings.isAutoSave());
        assertFalse(settings.isNotificationsEnabled());
        assertEquals("kanban", settings.getDefaultView());
    }

    @Test
    void saveSettingsDoesNotThrow() {
        SettingsBean settings = new SettingsBean();
        assertDoesNotThrow(settings::saveSettings);
    }

    @Test
    void resetToDefaultsRestoresAllDefaults() {
        SettingsBean settings = new SettingsBean();
        settings.setTheme("dark");
        settings.setCompactMode(true);
        settings.setPageSize(99);
        settings.resetToDefaults();

        assertEquals("light", settings.getTheme());
        assertFalse(settings.isCompactMode());
        assertTrue(settings.isShowAnimations());
        assertEquals(20, settings.getPageSize());
        assertEquals("yyyy-MM-dd", settings.getDateFormat());
        assertEquals("HH:mm", settings.getTimeFormat());
        assertTrue(settings.isAutoSave());
        assertTrue(settings.isNotificationsEnabled());
        assertEquals("dashboard", settings.getDefaultView());
    }
}
