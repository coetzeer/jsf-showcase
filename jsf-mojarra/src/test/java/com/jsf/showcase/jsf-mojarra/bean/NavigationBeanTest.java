package com.jsf.showcase.mojarra.bean;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class NavigationBeanTest {

    @Test
    void initialViewIsDashboard() {
        NavigationBean nav = new NavigationBean();
        assertEquals("dashboard", nav.getCurrentView());
        assertEquals("dashboard", nav.getPreviousView());
        assertFalse(nav.isMobileMenuOpen());
        assertFalse(nav.isSideNavCollapsed());
    }

    @Test
    void setCurrentViewTracksPrevious() {
        NavigationBean nav = new NavigationBean();
        nav.setCurrentView("kanban");
        assertEquals("kanban", nav.getCurrentView());
        assertEquals("dashboard", nav.getPreviousView());
    }

    @Test
    void toggleMobileMenuFlipsState() {
        NavigationBean nav = new NavigationBean();
        nav.toggleMobileMenu();
        assertTrue(nav.isMobileMenuOpen());
        nav.toggleMobileMenu();
        assertFalse(nav.isMobileMenuOpen());
    }

    @Test
    void toggleSideNavFlipsState() {
        NavigationBean nav = new NavigationBean();
        nav.toggleSideNav();
        assertTrue(nav.isSideNavCollapsed());
        nav.toggleSideNav();
        assertFalse(nav.isSideNavCollapsed());
    }

    @ParameterizedTest
    @ValueSource(strings = {"dashboard", "kanban", "lists", "filters", "bujo/daily", "bujo/monthly", "settings"})
    void goToMethodsReturnCorrectNavigation(String expected) {
        NavigationBean nav = new NavigationBean();
        String result = null;
        switch (expected) {
            case "dashboard" -> result = nav.goToDashboard();
            case "kanban" -> result = nav.goToKanban();
            case "lists" -> result = nav.goToLists();
            case "filters" -> result = nav.goToFilters();
            case "bujo/daily" -> result = nav.goToDaily();
            case "bujo/monthly" -> result = nav.goToMonthly();
            case "settings" -> result = nav.goToSettings();
            default -> fail("unexpected");
        }
        assertEquals(expected + "?faces-redirect=true", result);
    }

    @Test
    void goBackReturnsPreviousView() {
        NavigationBean nav = new NavigationBean();
        nav.setCurrentView("kanban");
        String result = nav.goBack();
        assertEquals("dashboard?faces-redirect=true", result);
    }

    @Test
    void isActiveAndIsActivePrefix() {
        NavigationBean nav = new NavigationBean();
        nav.setCurrentView("bujo/daily");
        assertTrue(nav.isActive("bujo/daily"));
        assertFalse(nav.isActive("bujo/monthly"));
        assertTrue(nav.isActivePrefix("bujo"));
        assertFalse(nav.isActivePrefix("kanban"));
    }
}
