package com.jsf.showcase.mojarra.bean;

import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Named;
import java.io.Serializable;

@Named
@SessionScoped
public class NavigationBean implements Serializable {

    private String currentView = "dashboard";
    private String previousView = "dashboard";
    private boolean mobileMenuOpen = false;
    private boolean sideNavCollapsed = false;

    public String getCurrentView() {
        return currentView;
    }

    public void setCurrentView(String currentView) {
        this.previousView = this.currentView;
        this.currentView = currentView;
    }

    public String getPreviousView() {
        return previousView;
    }

    public boolean isMobileMenuOpen() {
        return mobileMenuOpen;
    }

    public void setMobileMenuOpen(boolean mobileMenuOpen) {
        this.mobileMenuOpen = mobileMenuOpen;
    }

    public void toggleMobileMenu() {
        this.mobileMenuOpen = !this.mobileMenuOpen;
    }

    public boolean isSideNavCollapsed() {
        return sideNavCollapsed;
    }

    public void setSideNavCollapsed(boolean sideNavCollapsed) {
        this.sideNavCollapsed = sideNavCollapsed;
    }

    public void toggleSideNav() {
        this.sideNavCollapsed = !this.sideNavCollapsed;
    }

    public String goToDashboard() {
        return "dashboard?faces-redirect=true";
    }

    public String goToKanban() {
        return "kanban?faces-redirect=true";
    }

    public String goToLists() {
        return "lists?faces-redirect=true";
    }

    public String goToFilters() {
        return "filters?faces-redirect=true";
    }

    public String goToDaily() {
        return "bujo/daily?faces-redirect=true";
    }

    public String goToMonthly() {
        return "bujo/monthly?faces-redirect=true";
    }

    public String goToSettings() {
        return "settings?faces-redirect=true";
    }

    public String goBack() {
        return previousView + "?faces-redirect=true";
    }

    public boolean isActive(String view) {
        return currentView != null && currentView.equals(view);
    }

    public boolean isActivePrefix(String prefix) {
        return currentView != null && currentView.startsWith(prefix);
    }
}