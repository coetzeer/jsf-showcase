package com.jsf.showcase.myfaces.bean;

import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Named;
import java.io.Serializable;

@Named
@SessionScoped
public class SettingsBean implements Serializable {

    private String theme = "light";
    private boolean compactMode = false;
    private boolean showAnimations = true;
    private int pageSize = 20;
    private String dateFormat = "yyyy-MM-dd";
    private String timeFormat = "HH:mm";
    private boolean autoSave = true;
    private boolean notificationsEnabled = true;
    private String defaultView = "dashboard";

    public String getTheme() { return theme; }
    public void setTheme(String theme) { this.theme = theme; }
    public boolean isCompactMode() { return compactMode; }
    public void setCompactMode(boolean compactMode) { this.compactMode = compactMode; }
    public boolean isShowAnimations() { return showAnimations; }
    public void setShowAnimations(boolean showAnimations) { this.showAnimations = showAnimations; }
    public int getPageSize() { return pageSize; }
    public void setPageSize(int pageSize) { this.pageSize = pageSize; }
    public String getDateFormat() { return dateFormat; }
    public void setDateFormat(String dateFormat) { this.dateFormat = dateFormat; }
    public String getTimeFormat() { return timeFormat; }
    public void setTimeFormat(String timeFormat) { this.timeFormat = timeFormat; }
    public boolean isAutoSave() { return autoSave; }
    public void setAutoSave(boolean autoSave) { this.autoSave = autoSave; }
    public boolean isNotificationsEnabled() { return notificationsEnabled; }
    public void setNotificationsEnabled(boolean notificationsEnabled) { this.notificationsEnabled = notificationsEnabled; }
    public String getDefaultView() { return defaultView; }
    public void setDefaultView(String defaultView) { this.defaultView = defaultView; }

    public void saveSettings() {
        // Settings saved in session scope automatically
    }

    public void resetToDefaults() {
        theme = "light";
        compactMode = false;
        showAnimations = true;
        pageSize = 20;
        dateFormat = "yyyy-MM-dd";
        timeFormat = "HH:mm";
        autoSave = true;
        notificationsEnabled = true;
        defaultView = "dashboard";
    }
}