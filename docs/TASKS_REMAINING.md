# JSF Showcase - Remaining Tasks with Full Context

**Project:** Multi-module Maven Spring Boot JSF Showcase  
**Application:** "Orchestra" - Hybrid Task Management + Bullet Journal  
**Date:** 2026-12-05  
**Status:** All 8 modules build; reduced-scope galleries run for BootsFaces, ButterFaces and ICEfaces

> **⚠️ Superseded guidance (2026-12-05):** Sections 1–3 below describe a bulk
> conversion of the full Orchestra views in `jsf-bootsfaces`, `jsf-butterfaces`
> and `jsf-icefaces`. **Do not execute those sections as written.** Several of
> the proposed tag mappings are wrong (for example BootsFaces has no
> `dataList`/`modalPanel`/`fileUpload`, ButterFaces has no
> `commandButton`/`dataTable`/`tabView`, and ICEfaces has no
> `dataList`/`commandLink`/`checkBox`), and the copied views are JSF 2.3/javax
> rather than Jakarta. The agreed replacement is a set of native, reduced-scope
> component galleries — see
> [ADR 0006](adr/0006-reduced-scope-gallery-modules.md) and the
> "Full Application vs. Reduced-Scope Galleries" section of
> [DESIGN.md](DESIGN.md). Sections 1–3 are retained only as historical context
> for a future deliberate conversion of the original modules.

---

## Project Overview

This project demonstrates the same "Orchestra" application implemented across **5 different JSF implementations**, each in its own independent module with zero code sharing:

| Module | JSF Implementation | Spring Boot | DI Framework | Port | Build Status |
|--------|-------------------|-------------|--------------|------|--------------|
| `jsf-mojarra` | Mojarra 4.1.1 + PrimeFaces 14 | 4.0.0 | Weld CDI (@Named) | 9090 | ✅ Verified working |
| `jsf-myfaces` | MyFaces (JoinFaces 5.4.2) + PrimeFaces 14 | 3.4.3 | Spring DI (@Component) | 9091 | ✅ Builds |
| `jsf-bootsfaces` | Mojarra (JoinFaces 4.7.12) + BootsFaces | 2.7.18 | Weld CDI (@Named) | 9092 | ✅ Builds |
| `jsf-butterfaces` | MyFaces (JoinFaces 4.7.12) + ButterFaces | 2.7.18 | Spring DI (@Component) | 9093 | ✅ Builds |
| `jsf-icefaces` | Mojarra 2.3.19 + ICEfaces ACE 4.3.0 | 2.7.18 | Weld CDI (@Named) | 9094 | ✅ Builds |

**Common Stack:**
- Java 27 (enforced via maven-enforcer-plugin)
- H2 in-memory database (dev/test) - PostgreSQL/Testcontainers removed
- Spring Data JPA repositories
- Tailwind CSS via CDN + custom `main.css` with design tokens
- Design System: "Editorial Efficiency" - Manrope/Inter fonts, #00478d primary, tonal surfaces, no borders, glassmorphism, ambient shadows

---

## What's Already Complete

### Infrastructure & Build
- ✅ Parent POM with dependency management, profiles, Java 27 enforcer
- ✅ 5 module POMs with correct Spring Boot/JSF/CDI dependencies per module
- ✅ Entity classes (Task, TaskList, Tag, ActivityLog + enums) for all 5 modules
- ✅ Spring Data JPA repositories with all required query methods for all modules
- ✅ Application classes, faces-config.xml, web.xml, application.properties per module
- ✅ Documentation: README.md, GLOSSARY.md, DESIGN.md, DESIGN_SYSTEM.md, 5 ADRs in docs/adr/
- ✅ Tailwind CSS config (tailwind.config.js) and main.css with design tokens
- ✅ Base Facelets template (template.xhtml) with TopNavBar, SideNavBar, mobile responsive
- ✅ Dashboard view (dashboard.xhtml) with quick-add, priority sections, tomorrow preview
- ✅ Lists view (lists.xhtml) with grid, dialog for CRUD
- ✅ Kanban view (kanban.xhtml) with 4 columns, drag-drop, task detail dialog
- ✅ Task row include (views/taskRow.xhtml)
- ✅ Mojarra module: All remaining views - filters.xhtml, bujo/daily.xhtml, bujo/monthly.xhtml, task-detail.xhtml, settings.xhtml, views/kanbanTaskCard.xhtml
- ✅ Mojarra module: All managed beans - NavigationBean, DashboardBean, ListBean, KanbanBean, TaskBean, BujoBean, FiltersBean, SettingsBean (Weld CDI @Named @RequestScoped/@SessionScoped)
- ✅ MyFaces module: All managed beans (Spring DI @Component/@ViewScoped)
- ✅ BootsFaces module: All managed beans (Weld CDI @Named/@ViewScoped)
- ✅ ButterFaces module: All managed beans (Spring DI @Component/@ViewScoped)
- ✅ ICEfaces module: All managed beans (Weld CDI @Named/@ViewScoped)
- ✅ Entity fixes: position, startDate, endDate on Task; textColor on Tag
- ✅ Repository methods added for all bean queries
- ✅ Fixed enum references (Priority/Status/EntryType are separate classes)
- ✅ All 5 modules build successfully (`mvn clean package spring-boot:repackage -DskipTests -Pall-modules`)
- ✅ Fixed PrimeFaces jakarta classifier for Mojarra module (resolved javax.faces.event.FacesEvent NoClassDefFoundError)
- ✅ Mojarra module verified working - starts on port 19090, dashboard.xhtml returns 200
- ✅ Testcontainers PostgreSQL removed - H2 in-memory used exclusively
- ✅ Makefile with start/stop/test targets per module and all-modules
- ✅ GitHub Actions workflow (.github/workflows/build-test.yml) with build matrix (JDK 21/27), code quality, Docker jobs
- ✅ Dockerfiles for all 5 modules (Eclipse Temurin 27 JRE Alpine)
- ✅ Copied Mojarra views to MyFaces, BootsFaces, ButterFaces, ICEfaces modules
- ✅ Updated Facelets namespaces in template.xhtml for each module

---

## Namespace Configuration (Already Done)

Each module's `template.xhtml` has been updated with the correct namespace:

| Module | Namespace | PrimeFaces Equivalent |
|--------|-----------|----------------------|
| `jsf-myfaces` | `xmlns:p="http://primefaces.org/ui"` | Keeps PrimeFaces (p:) |
| `jsf-bootsfaces` | `xmlns:b="http://bootsfaces.net/ui"` | Uses BootsFaces (b:) |
| `jsf-butterfaces` | `xmlns:b="http://butterfaces.org/ui"` | Uses ButterFaces (b:) |
| `jsf-icefaces` | `xmlns:ace="http://www.icefaces.org/icefaces/components"` | Uses ICEfaces (ace:) |

**Problem:** All view files (dashboard.xhtml, filters.xhtml, settings.xhtml, kanban.xhtml, task-detail.xhtml, lists.xhtml, bujo/daily.xhtml, bujo/monthly.xhtml, views/taskRow.xhtml, views/kanbanTaskCard.xhtml) still contain **PrimeFaces component tags** (`p:dataTable`, `p:dialog`, `p:commandButton`, etc.) that need to be converted to each framework's equivalents.

---

## HIGH PRIORITY: Component Conversion Tasks

> **Status: superseded — see the notice at the top of this file.** These three
> sections are kept for historical context. The current runnable vendor
> demonstrations are the reduced-scope gallery modules described in
> [ADR 0006](adr/0006-reduced-scope-gallery-modules.md).

### 1. BootsFaces Component Conversion (jsf-bootsfaces)

**Context:** BootsFaces is a JSF component library built on Bootstrap. It provides Bootstrap-styled components with the `b:` namespace. Most PrimeFaces components have direct BootsFaces equivalents, but some APIs differ (e.g., widgetVar handling).

**Files to Modify:** All `.xhtml` files in `jsf-bootsfaces/src/main/webapp/` and subdirectories.

#### 1.1 Convert `p:dataList` → `b:dataList` in dashboard.xhtml
- **Locations:** Lines 48, 77, 106, 133 (4 occurrences for high/medium/low/tomorrow priority sections)
- **Current:** `<p:dataList value="#{dashboardBean.highPriorityTasks}" var="task" itemType="none">`
- **Target:** `<b:dataList value="#{dashboardBean.highPriorityTasks}" var="task" itemType="none">`
- **Notes:** BootsFaces dataList supports same attributes. The `itemType="none"` works identically. The `<f:facet name="item">` wrapper remains unchanged.

#### 1.2 Convert `p:dataTable` → `b:dataTable` in filters.xhtml and settings.xhtml
- **filters.xhtml:** Lines 107-174 (main task table with sorting, filtering, pagination)
- **settings.xhtml:** Lines 211-247 (list management table), Lines 245-247 (tag management table)
- **Current:** `<p:dataTable value="#{filtersBean.filteredTasks}" var="task" ...>`
- **Target:** `<b:dataTable value="#{filtersBean.filteredTasks}" var="task" ...>`
- **Attribute Mapping:**
  - `p:dataTable paginator="true" rows="20"` → `b:dataTable paginated="true" rows="20"`
  - `p:dataTable sortBy="#{task.title}"` → `b:dataTable sortColumn="title"` (different API)
  - `p:column` → `b:column` (see 1.3)
  - `p:dataTable emptyMessage="..."` → `b:dataTable emptyMessage="..."`

#### 1.3 Convert `p:column` → `b:column` in filters.xhtml and settings.xhtml
- **filters.xhtml:** Lines 115-173 (6 columns: Task, Priority, Status, Due Date, List, Actions)
- **settings.xhtml:** List table (3 columns), Tag table (4 columns)
- **Current:** `<p:column headerText="Task" style="width: 40%;" sortBy="#{task.title}">`
- **Target:** `<b:column headerText="Task" style="width: 40%;" sortColumn="title">`
- **Notes:** BootsFaces uses `sortColumn` attribute on the column itself, not `sortBy` EL expression. For complex rendering (Priority badges, Status badges, Action buttons), the column body content remains the same.

#### 1.4 Convert `p:tabView`/`p:tab` → `b:tabView`/`b:tab` in settings.xhtml
- **Lines:** 14-414 (6 tabs: General, Notifications, Lists & Tags, Data & Sync, About, plus dynamic dialogs)
- **Current:** `<p:tabView styleClass="settings-tabs" activeIndex="#{settingsBean.activeTabIndex}">`
- **Target:** `<b:tabView styleClass="settings-tabs" activeIndex="#{settingsBean.activeTabIndex}">`
- **Tabs:** `<p:tab title="General" titleStyleClass="settings-tab-title">` → `<b:tab title="General" titleStyleClass="settings-tab-title">`
- **Notes:** BootsFaces tabView supports `activeIndex` binding. The `titleStyleClass` works identically.

#### 1.5 Convert `p:selectOneMenu` → `b:selectOneMenu` in settings.xhtml
- **Occurrences:** 8 locations (theme, density, startupView, defaultTaskList, defaultPriority, weekStartDay, plus 2 in dialogs)
- **Current:** `<p:selectOneMenu value="#{settingsBean.userPreferences.theme}" styleClass="input-field" onchange="settingsBean.savePreferences()">`
- **Target:** `<b:selectOneMenu value="#{settingsBean.userPreferences.theme}" styleClass="input-field" onchange="settingsBean.savePreferences()">`
- **Items:** `<f:selectItem itemLabel="Light" itemValue="light" />` → `<f:selectItem itemLabel="Light" itemValue="light" />` (unchanged)
- **Notes:** BootsFaces selectOneMenu renders as Bootstrap dropdown. The `styleClass="input-field"` applies to the rendered input.

#### 1.6 Convert `p:selectBooleanCheckbox` → `b:selectBooleanCheckbox` in settings.xhtml
- **Occurrences:** 6 locations (animationsEnabled, autoSaveDrafts, confirmDelete, showCompleted, inAppNotificationsEnabled, notificationSound)
- **Current:** `<p:selectBooleanCheckbox value="#{settingsBean.userPreferences.animationsEnabled}" styleClass="form-check-input" onchange="settingsBean.savePreferences()" />`
- **Target:** `<b:selectBooleanCheckbox value="#{settingsBean.userPreferences.animationsEnabled}" styleClass="form-check-input" onchange="settingsBean.savePreferences()" />`
- **Notes:** BootsFaces renders as Bootstrap-styled checkbox. The `itemLabel` attribute can be used for inline label.

#### 1.7 Convert `p:inputNumber` → `b:inputNumber` in settings.xhtml
- **Location:** Line 176 (notificationDuration)
- **Current:** `<p:inputNumber value="#{settingsBean.userPreferences.notificationDuration}" min="3" max="30" styleClass="input-field w-auto" onchange="settingsBean.savePreferences()"/>`
- **Target:** `<b:inputNumber value="#{settingsBean.userPreferences.notificationDuration}" min="3" max="30" styleClass="input-field w-auto" onchange="settingsBean.savePreferences()"/>`
- **Notes:** Direct equivalent exists.

#### 1.8 Convert `p:commandButton` → `b:commandButton` in ALL views
- **Estimated:** 20+ occurrences across all views
- **Current:** `<p:commandButton value="Save" action="#{settingsBean.saveList}" update="@form" styleClass="btn-primary" icon="save"/>`
- **Target:** `<b:commandButton value="Save" action="#{settingsBean.saveList}" update="@form" styleClass="btn-primary" icon="save"/>`
- **Attribute Mapping:**
  - `icon="save"` → `icon="save"` (BootsFaces uses same FontAwesome/Material icons)
  - `update="@form"` → `update="@form"` (same AJAX update)
  - `process="@this"` → `process="@this"` (same)
  - `oncomplete="..."` → `oncomplete="..."` (same)
  - `disabled="#{...}"` → `disabled="#{...}"` (same)
- **Notes:** BootsFaces commandButton renders as `<button class="btn">`. The `styleClass="btn-primary"` maps to Bootstrap classes directly.

#### 1.9 Convert `p:commandLink` → `b:commandLink` in task-detail.xhtml, filters.xhtml, settings.xhtml
- **Estimated:** 15+ occurrences
- **Current:** `<p:commandLink action="#{taskBean.viewTask(task.id)}" styleClass="p-1 rounded hover:bg-[var(--color-surface-container-high)]">`
- **Target:** `<b:commandLink action="#{taskBean.viewTask(task.id)}" styleClass="p-1 rounded hover:bg-[var(--color-surface-container-high)]">`
- **Notes:** BootsFaces commandLink renders as `<a>` with AJAX. The `styleClass` applies directly.

#### 1.10 Convert `p:dialog` → `b:modalPanel` in settings.xhtml
- **Occurrences:** 3 dialogs (listDialog, tagDialog, importDialog) - Lines 418-533
- **Current:** `<p:dialog widgetVar="listDialog" header="#{settingsBean.editingList ? 'Edit List' : 'Create List'}" modal="true" resizable="false" draggable="false" styleClass="settings-dialog">`
- **Target:** `<b:modalPanel widgetVar="listDialog" header="#{settingsBean.editingList ? 'Edit List' : 'Create List'}" modal="true" styleClass="settings-dialog">`
- **Key Differences:**
  - `resizable="false"` → not needed (BootsFaces modalPanel not resizable by default)
  - `draggable="false"` → not needed
  - `widgetVar` works identically for JavaScript access: `PF('listDialog').show()`
  - `visible` attribute replaces `show()`/`hide()` - but widgetVar approach still works

#### 1.11 Convert `p:fileUpload` → `b:fileUpload` in settings.xhtml
- **Location:** Line 303 (Data & Sync tab, import section)
- **Current:** `<p:fileUpload mode="advanced" accept=".json" auto="true" oncomplete="PF('importDialog').show()" styleClass="file-upload" />`
- **Target:** `<b:fileUpload mode="advanced" accept=".json" auto="true" oncomplete="PF('importDialog').show()" styleClass="file-upload" />`
- **Notes:** BootsFaces fileUpload has similar API. The `fileUploadListener` binding works the same way.

#### 1.12 Convert `p:remoteCommand` → `b:remoteCommand` in dashboard.xhtml
- **Location:** Line 169 (quick add functionality)
- **Current:** `<p:remoteCommand name="quickAddRC" action="#{dashboardBean.quickAddTask}" update="@form" oncomplete="console.log('Task added')" process="@this"/>`
- **Target:** `<b:remoteCommand name="quickAddRC" action="#{dashboardBean.quickAddTask}" update="@form" oncomplete="console.log('Task added')" process="@this"/>`
- **Notes:** Direct equivalent. The JavaScript call `PF('quickAddRC')([{name: 'taskTitle', value: title}])` works identically.

#### 1.13 Convert Kanban Drag-Drop in kanban.xhtml
- **Current Implementation:** Uses `p:dataTable` with `draggable="true"` and JavaScript drag-drop handlers
- **BootsFaces Approach:** BootsFaces doesn't have built-in drag-drop for dataTable. Options:
  1. Use native HTML5 drag-drop API with `b:commandLink` for drop zones
  2. Integrate SortableJS library (already in Tailwind build)
  3. Use `b:dataTable` with custom `onRowDrag`/`onRowDrop` attributes if available
- **Recommended:** Keep the existing HTML5 drag-drop implementation in the view (it's mostly JavaScript/CSS), just change the table component to `b:dataTable`. The drag handlers (`dragstart`, `dragover`, `drop`) are on `<tr>` elements and don't depend on PrimeFaces.

#### 1.14 Update PF('widgetVar') JavaScript Calls
- **Locations:** dashboard.xhtml (PF('quickAddRC')), settings.xhtml (PF('listDialog'), PF('tagDialog'), PF('importDialog'))
- **BootsFaces:** WidgetVar mechanism works identically. `PF('widgetVar')` returns the component's JavaScript widget.
- **Action:** No changes needed to JavaScript calls. Verify each widgetVar exists on the converted component.

#### 1.15 Build & Test BootsFaces Module
- **Command:** `cd jsf-bootsfaces && mvn clean package spring-boot:repackage -DskipTests`
- **Verify:** Start with `java -jar target/jsf-bootsfaces-1.0.0-SNAPSHOT.war` on port 9092
- **Test:** Navigate to each view, verify components render, AJAX works, dialogs open/close

---

### 2. ButterFaces Component Conversion (jsf-butterfaces)

**Context:** ButterFaces is a lightweight JSF component library focused on Bootstrap 5 integration. It uses the `b:` namespace (same as BootsFaces but different components). Many components are simpler wrappers around Bootstrap HTML.

**Files to Modify:** All `.xhtml` files in `jsf-butterfaces/src/main/webapp/` and subdirectories.

#### 2.1 Convert `p:dataList` → `b:dataList` in dashboard.xhtml
- **Locations:** Same 4 occurrences as BootsFaces
- **Current:** `<p:dataList value="#{dashboardBean.highPriorityTasks}" var="task" itemType="none">`
- **Target:** `<b:dataList value="#{dashboardBean.highPriorityTasks}" var="task" itemType="none">`
- **Notes:** ButterFaces dataList is a simple iterator. The `itemType="none"` works. The `<f:facet name="item">` pattern is identical.

#### 2.2 Convert `p:dataTable` → `b:dataTable` in filters.xhtml and settings.xhtml
- **ButterFaces dataTable:** Simpler than PrimeFaces. Supports `value`, `var`, `paginated`, `rows`, `sortable`.
- **Attribute Mapping:**
  - `p:dataTable paginator="true" rows="20" sortBy="..."` → `b:dataTable paginated="true" rows="20" sortable="true"`
  - Sorting: ButterFaces uses column-level `sortable="true"` and `sortProperty="title"`
  - No built-in filter row - implement manually or use external library

#### 2.3 Convert `p:column` → `b:column` in filters.xhtml and settings.xhtml
- **ButterFaces column:** `<b:column headerText="Task" sortable="true" sortProperty="title">`
- **Current:** `<p:column headerText="Task" style="width: 40%;" sortBy="#{task.title}">`
- **Target:** `<b:column headerText="Task" style="width: 40%;" sortable="true" sortProperty="title">`

#### 2.4 Convert `p:tabView`/`p:tab` → `b:tabView`/`b:tab` in settings.xhtml
- **ButterFaces:** Uses `<b:tabView>` and `<b:tab>` with similar API
- **Current:** `<p:tabView styleClass="settings-tabs" activeIndex="#{settingsBean.activeTabIndex}">`
- **Target:** `<b:tabView styleClass="settings-tabs" activeIndex="#{settingsBean.activeTabIndex}">`
- **Notes:** Verify `activeIndex` binding works. ButterFaces may use `selectedIndex` instead.

#### 2.5 Convert `p:selectOneMenu` → `b:selectOneMenu` in settings.xhtml
- **ButterFaces:** `<b:selectOneMenu>` renders as native `<select>` with Bootstrap styling
- **Current:** `<p:selectOneMenu value="#{settingsBean.userPreferences.theme}" styleClass="input-field">`
- **Target:** `<b:selectOneMenu value="#{settingsBean.userPreferences.theme}" styleClass="input-field">`
- **Items:** `<f:selectItems value="#{settingsBean.themeOptions}" />` or individual `<f:selectItem>`

#### 2.6 Convert `p:selectBooleanCheckbox` → `b:selectBooleanCheckbox` in settings.xhtml
- **ButterFaces:** `<b:selectBooleanCheckbox>` renders as Bootstrap 5 checkbox
- **Current:** `<p:selectBooleanCheckbox value="#{settingsBean.userPreferences.animationsEnabled}" styleClass="form-check-input">`
- **Target:** `<b:selectBooleanCheckbox value="#{settingsBean.userPreferences.animationsEnabled}" styleClass="form-check-input">`

#### 2.7 Convert `p:inputNumber` → `b:inputNumber` in settings.xhtml
- **ButterFaces:** `<b:inputNumber>` for numeric input with spinner
- **Current:** `<p:inputNumber value="#{settingsBean.userPreferences.notificationDuration}" min="3" max="30" styleClass="input-field w-auto">`
- **Target:** `<b:inputNumber value="#{settingsBean.userPreferences.notificationDuration}" min="3" max="30" styleClass="input-field w-auto">`

#### 2.8 Convert `p:commandButton` → `b:commandButton` in ALL views
- **ButterFaces:** `<b:commandButton>` renders as `<button class="btn">`
- **Current:** `<p:commandButton value="Save" action="#{settingsBean.saveList}" update="@form" styleClass="btn-primary" icon="save"/>`
- **Target:** `<b:commandButton value="Save" action="#{settingsBean.saveList}" update="@form" styleClass="btn-primary" icon="save"/>`
- **Notes:** ButterFaces uses `icon` for FontAwesome icons. The `styleClass` maps to Bootstrap button classes.

#### 2.9 Convert `p:commandLink` → `b:commandLink` in task-detail.xhtml, filters.xhtml, settings.xhtml
- **ButterFaces:** `<b:commandLink>` renders as `<a>` with AJAX
- **Current:** `<p:commandLink action="#{taskBean.viewTask(task.id)}" styleClass="...">`
- **Target:** `<b:commandLink action="#{taskBean.viewTask(task.id)}" styleClass="...">`

#### 2.10 Convert `p:dialog` → `b:modalPanel` in settings.xhtml
- **ButterFaces:** `<b:modalPanel>` for Bootstrap 5 modals
- **Current:** `<p:dialog widgetVar="listDialog" header="..." modal="true" resizable="false" draggable="false">`
- **Target:** `<b:modalPanel widgetVar="listDialog" header="..." modal="true">`
- **JavaScript:** `PF('listDialog').show()` works identically

#### 2.11 Convert `p:fileUpload` → `b:fileUpload` in settings.xhtml
- **ButterFaces:** `<b:fileUpload>` with Bootstrap styling
- **Current:** `<p:fileUpload mode="advanced" accept=".json" auto="true" oncomplete="PF('importDialog').show()">`
- **Target:** `<b:fileUpload mode="advanced" accept=".json" auto="true" oncomplete="PF('importDialog').show()">`

#### 2.12 Convert `p:remoteCommand` → `b:remoteCommand` in dashboard.xhtml
- **ButterFaces:** `<b:remoteCommand>` direct equivalent
- **Current:** `<p:remoteCommand name="quickAddRC" action="#{dashboardBean.quickAddTask}" update="@form">`
- **Target:** `<b:remoteCommand name="quickAddRC" action="#{dashboardBean.quickAddTask}" update="@form">`

#### 2.13 Convert Kanban Drag-Drop in kanban.xhtml
- **Same as BootsFaces:** Keep HTML5 drag-drop, change table to `b:dataTable`
- **ButterFaces dataTable:** Supports `rowStyleClass` for drag-handle styling

#### 2.14 Update PF('widgetVar') JavaScript Calls
- **Same as BootsFaces:** WidgetVar mechanism identical. No JS changes needed.

#### 2.15 Build & Test ButterFaces Module
- **Command:** `cd jsf-butterfaces && mvn clean package spring-boot:repackage -DskipTests`
- **Verify:** Start on port 9093, test all views

---

### 3. ICEfaces Component Conversion (jsf-icefaces)

**Context:** ICEfaces ACE (Advanced Component Environment) uses the `ace:` namespace. It has a **completely different component model** from PrimeFaces. Many components have different names, attributes, and behaviors. This is the most complex conversion.

**Files to Modify:** All `.xhtml` files in `jsf-icefaces/src/main/webapp/` and subdirectories.

#### 3.1 Convert `p:dataList` → `ace:dataList` in dashboard.xhtml
- **ICEfaces:** `<ace:dataList>` exists but with different attributes
- **Current:** `<p:dataList value="#{dashboardBean.highPriorityTasks}" var="task" itemType="none">`
- **Target:** `<ace:dataList value="#{dashboardBean.highPriorityTasks}" var="task" renderAs="ul">`
- **Notes:** `itemType="none"` → `renderAs="ul"` (or "ol", "div"). The `<f:facet name="item">` pattern may not work - ICEfaces uses `<ace:dataListEntry>` or direct child content.

#### 3.2 Convert `p:dataTable` → `ace:dataTable` in filters.xhtml and settings.xhtml
- **ICEfaces dataTable:** `<ace:dataTable>` with extensive features
- **Attribute Mapping:**
  - `p:dataTable paginator="true" rows="20"` → `ace:dataTable paginate="true" pageSize="20"`
  - `sortBy="#{task.title}"` → `ace:column sortColumn="title"` on column
  - `filterBy="..."` → `ace:column filterable="true" filterMatchMode="contains"`
  - `emptyMessage="..."` → `ace:dataTable emptyMessage="..."`
  - `selection="#{bean.selectedTask}"` → `ace:dataTable rowSelector="#{bean.selectedTask}"`
  - `var="task"` → same

#### 3.3 Convert `p:column` → `ace:column` in filters.xhtml and settings.xhtml
- **ICEfaces column:** `<ace:column>` with rich attributes
- **Current:** `<p:column headerText="Task" style="width: 40%;" sortBy="#{task.title}">`
- **Target:** `<ace:column headerText="Task" width="40%" sortColumn="title" sortable="true">`
- **Complex Content:** For Priority/Status badges and Action buttons, use `<ace:column>` with child components or `<h:outputText>` with conditional styling

#### 3.4 Convert `p:tabView`/`p:tab` → `ace:tabSet`/`ace:tabPane` in settings.xhtml
- **ICEfaces:** Uses `<ace:tabSet>` and `<ace:tabPane>` (different names!)
- **Current:** `<p:tabView styleClass="settings-tabs" activeIndex="#{settingsBean.activeTabIndex}">`
- **Target:** `<ace:tabSet styleClass="settings-tabs" selectedIndex="#{settingsBean.activeTabIndex}">`
- **Tabs:** `<p:tab title="General">` → `<ace:tabPane label="General">`
- **Key Differences:**
  - `activeIndex` → `selectedIndex`
  - `title` → `label`
  - `titleStyleClass` → `tabLabelStyleClass` on tabSet or `styleClass` on tabPane

#### 3.5 Convert `p:selectOneMenu` → `ace:comboBox` in settings.xhtml
- **ICEfaces:** `<ace:comboBox>` for dropdown selection (not selectOneMenu)
- **Current:** `<p:selectOneMenu value="#{settingsBean.userPreferences.theme}" styleClass="input-field">`
- **Target:** `<ace:comboBox value="#{settingsBean.userPreferences.theme}" styleClass="input-field">`
- **Items:** `<f:selectItems value="#{settingsBean.themeOptions}" />` or `<f:selectItem itemLabel="Light" itemValue="light" />`
- **Notes:** `onchange` → `valueChangeListener` with `<ace:ajax>` or `onchange` attribute

#### 3.6 Convert `p:selectBooleanCheckbox` → `ace:checkBox` in settings.xhtml
- **ICEfaces:** `<ace:checkBox>` for boolean toggle
- **Current:** `<p:selectBooleanCheckbox value="#{settingsBean.userPreferences.animationsEnabled}" styleClass="form-check-input">`
- **Target:** `<ace:checkBox value="#{settingsBean.userPreferences.animationsEnabled}" styleClass="form-check-input">`
- **Notes:** Can use `label` attribute for inline label: `<ace:checkBox value="..." label="Enable Animations" />`

#### 3.7 Convert `p:inputNumber` → `ace:sliderEntry` or `ace:textEntry` in settings.xhtml
- **ICEfaces:** No direct `inputNumber`. Options:
  1. `<ace:sliderEntry>` for range slider (min/max)
  2. `<ace:textEntry>` with `type="number"` and converter
- **Current:** `<p:inputNumber value="#{settingsBean.userPreferences.notificationDuration}" min="3" max="30" styleClass="input-field w-auto">`
- **Option A (Slider):** `<ace:sliderEntry value="#{settingsBean.userPreferences.notificationDuration}" min="3" max="30" styleClass="input-field w-auto">`
- **Option B (Text):** `<ace:textEntry value="#{settingsBean.userPreferences.notificationDuration}" type="number" styleClass="input-field w-auto">`
- **Recommendation:** Use `ace:textEntry` with `type="number"` for consistency with number input UX

#### 3.8 Convert `p:commandButton` → `ace:pushButton` in ALL views
- **ICEfaces:** `<ace:pushButton>` for AJAX buttons
- **Current:** `<p:commandButton value="Save" action="#{settingsBean.saveList}" update="@form" styleClass="btn-primary" icon="save"/>`
- **Target:** `<ace:pushButton value="Save" actionListener="#{settingsBean.saveList}" render="@form" styleClass="btn-primary">`
- **Key Differences:**
  - `action` → `actionListener` (or `action` for navigation)
  - `update` → `render` (ICEfaces uses `render` for AJAX update)
  - `process` → `execute` (ICEfaces uses `execute` for AJAX process)
  - `icon` → Not directly supported; use `<span class="material-symbols-outlined">save</span>` inside button or `icon` attribute if available
  - `oncomplete` → `oncomplete` (same)
  - `disabled` → `disabled` (same)

#### 3.9 Convert `p:commandLink` → `ace:link` in task-detail.xhtml, filters.xhtml, settings.xhtml
- **ICEfaces:** `<ace:link>` for AJAX links
- **Current:** `<p:commandLink action="#{taskBean.viewTask(task.id)}" styleClass="...">`
- **Target:** `<ace:link actionListener="#{taskBean.viewTask(task.id)}" render="@form" styleClass="...">`
- **Key Differences:**
  - `action` → `actionListener` (or `action` for navigation)
  - `update` → `render`

#### 3.10 Convert `p:dialog` → `ace:dialog` in settings.xhtml
- **ICEfaces:** `<ace:dialog>` for modal dialogs
- **Current:** `<p:dialog widgetVar="listDialog" header="..." modal="true" resizable="false" draggable="false">`
- **Target:** `<ace:dialog widgetVar="listDialog" title="..." modal="true" resizable="false" draggable="false">`
- **Key Differences:**
  - `header` → `title`
  - `widgetVar` works identically for JavaScript: `ice.ace.instance('listDialog').show()`
  - **Critical:** ICEfaces uses `ice.ace.instance('widgetVar')` NOT `PF('widgetVar')`!

#### 3.11 Convert `p:fileUpload` → `ace:fileEntry` in settings.xhtml
- **ICEfaces:** `<ace:fileEntry>` for file upload
- **Current:** `<p:fileUpload mode="advanced" accept=".json" auto="true" oncomplete="PF('importDialog').show()">`
- **Target:** `<ace:fileEntry fileEntryListener="#{settingsBean.handleFileUpload}" accept=".json" autoUpload="true" oncomplete="ice.ace.instance('importDialog').show()">`
- **Key Differences:**
  - `mode="advanced"` → default behavior
  - `fileUploadListener` → `fileEntryListener` (method signature differs!)
  - `auto` → `autoUpload`
  - **Listener Signature:** `public void handleFileUpload(FileEntryEvent event)` not `FileUploadEvent`

#### 3.12 Convert `p:remoteCommand` → `ace:ajax` in dashboard.xhtml
- **ICEfaces:** No direct `remoteCommand`. Use `<ace:ajax>` on a hidden component or `<ace:pushButton style="display:none">`
- **Current:** `<p:remoteCommand name="quickAddRC" action="#{dashboardBean.quickAddTask}" update="@form" oncomplete="console.log('Task added')" process="@this"/>`
- **Option A:** `<ace:pushButton widgetVar="quickAddRC" style="display:none" actionListener="#{dashboardBean.quickAddTask}" render="@form" execute="@this" oncomplete="console.log('Task added')"/>`
- **JavaScript:** Change `PF('quickAddRC')([{name: 'taskTitle', value: title}])` to `ice.ace.instance('quickAddRC').click()` or call the action via JavaScript
- **Option B:** Use `<ace:ajax>` on a hidden `<h:commandButton>`

#### 3.13 Convert Kanban Drag-Drop in kanban.xhtml
- **ICEfaces:** `<ace:dataTable>` supports drag-drop via `draggable="true"` and `dropZone` attributes
- **Current:** HTML5 drag-drop on `p:dataTable` rows
- **Target:** Use `<ace:dataTable draggable="true" dropZone="kanban-drop-zone" ondrag="..." ondrop="...">`
- **Alternative:** Keep HTML5 drag-drop (it's vanilla JS), just ensure the table renders compatible markup

#### 3.14 Update PF('widgetVar') JavaScript Calls to ice.ace.instance()
- **Critical Change:** All `PF('widgetVar')` calls must become `ice.ace.instance('widgetVar')`
- **Locations:**
  - dashboard.xhtml: `PF('quickAddRC')` → `ice.ace.instance('quickAddRC')`
  - settings.xhtml: `PF('listDialog').show()` → `ice.ace.instance('listDialog').show()`
  - settings.xhtml: `PF('tagDialog').show()` → `ice.ace.instance('tagDialog').show()`
  - settings.xhtml: `PF('importDialog').show()` → `ice.ace.instance('importDialog').show()`
  - settings.xhtml: `PF('importDialog').hide()` → `ice.ace.instance('importDialog').hide()`
- **Note:** ICEfaces widget API differs from PrimeFaces. Check documentation for exact method names.

#### 3.15 Build & Test ICEfaces Module
- **Command:** `cd jsf-icefaces && mvn clean package spring-boot:repackage -DskipTests`
- **Verify:** Start on port 9094, test all views
- **Special:** ICEfaces uses `icefaces-compat` for some PrimeFaces compatibility - check if needed

---

## MEDIUM PRIORITY: Testing

### 4. Unit Tests (JUnit 5 + Mockito)

**Context:** Each module needs comprehensive unit tests. Tests should be in `src/test/java/com/jsf/showcase/<module>/` mirroring the main source structure.

**Framework:** JUnit 5 (Jupiter) + Mockito + AssertJ. Spring Boot test support via `@ExtendWith(MockitoExtension.class)` and `@MockBean`/`@InjectMocks`.

#### 4.1 Create Test Directory Structure for All 5 Modules
```
jsf-*/src/test/java/com/jsf/showcase/<module>/
├── entity/
├── repository/
├── bean/
└── integration/
```

#### 4.2 Write Entity Tests (All Modules)
- **TaskTest:** Constructor, getters/setters, addTag/removeTag, equals/hashCode, toString
- **TaskListTest:** Constructor, getters/setters, archive logic, shared logic
- **TagTest:** Constructor, getters/setters, color/textColor validation
- **ActivityLogTest:** Constructor, getters/setters, EntryType enum coverage
- **EnumTests:** Priority, Status, EntryType, Horizon - all values, ordinal, name()

#### 4.3 Write Repository Tests with @DataJpaTest (All Modules)
- **Annotation:** `@DataJpaTest` + `@AutoConfigureTestDatabase(replace = Replace.NONE)` (use H2)
- **TaskRepositoryTest:**
  - `findByStatusOrderByPositionAsc` - verify ordering
  - `findByTargetDateAndEntryTypeAndStatusNotOrderByPriorityDesc` - filter by date/type/status
  - `findByTargetDateBetweenAndEntryTypeNotOrderByTargetDateAscCreatedAtAsc` - BuJo monthly
  - `findAllFiltered` - complex query with all optional parameters
  - `countByTargetDateAndEntryTypeAndStatusNot` - dashboard counts
- **TaskListRepositoryTest:** `findAllByOrderBySortOrderAsc`, `findByArchivedFalseOrderBySortOrderAsc`
- **TagRepositoryTest:** `findAllByOrderByNameAsc`, `findByNameContainingIgnoreCase`

#### 4.4 Write Managed Bean Tests (All Modules)
- **Base:** `@ExtendWith(MockitoExtension.class)`, `@InjectMocks` bean, `@Mock` repositories
- **DashboardBeanTest:**
  - `loadDashboard()` - verifies 4 task lists populated correctly
  - `quickAddTask()` - verifies task creation with title
  - `getTodayTaskCount()` / `getTomorrowTaskCount()` - count queries
  - `getHighPriorityCount()` / `getMediumPriorityCount()` / `getLowPriorityCount()`
- **ListBeanTest:**
  - `loadData()` - loads lists and tags
  - `saveList()` - create new, update existing
  - `deleteList()` - soft delete (archive)
  - `editList()` / `prepareCreateList()` - state management
- **KanbanBeanTest:**
  - `loadColumns()` - 4 status columns populated
  - `moveTask()` - status transition + position update
  - `onTaskDrop()` - drag-drop simulation
  - `updateTaskPositions()` - batch position update
- **TaskBeanTest:**
  - `prepareCreateTask()` - initializes new task with defaults
  - `saveTask()` - create and update
  - `completeTask()` / `reopenTask()` - status transitions
  - `setHorizon()` - horizon assignment
  - `addTag()` / `removeTag()` - tag management
- **BujoBeanTest:**
  - `loadDaily()` - entries for single day
  - `loadMonthly()` - entries for month range
  - `previousDay()` / `nextDay()` - navigation
  - `previousMonth()` / `nextMonth()` - navigation
  - `getTaskCount()`, `getEventCount()`, `getNoteCount()`, `getCompletedCount()`
- **FiltersBeanTest:**
  - `applyFilters()` - all filter combinations
  - `clearFilters()` - resets all fields
- **SettingsBeanTest:**
  - `saveSettings()` - session persistence
  - `resetToDefaults()` - restores all defaults
  - `handleFileUpload()` - mocked (PrimeFaces only)
- **NavigationBeanTest:**
  - `goToDashboard()`, `goToKanban()`, `goToLists()`, etc. - return correct navigation strings
  - `toggleMobileMenu()`, `toggleSideNav()` - state toggles
  - `isActive()`, `isActivePrefix()` - view detection

---

### 5. Integration Tests (Spring Boot Test + H2)

**Context:** Full Spring context tests that verify the complete request/response cycle through JSF.

#### 5.1 Create @SpringBootTest for Each Module with H2 Profile
- **Annotation:** `@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)`
- **Profile:** `@ActiveProfiles("test")` with `application-test.properties` using H2
- **Base Class:** Abstract base with `WebDriver` or `HtmlUnit` for JSF testing

#### 5.2 Test Full Request Lifecycle: GET /dashboard.xhtml Returns 200
- **Tool:** Spring's `MockMvc` with `HtmlUnitDriver` or `Testcontainers` with Selenium
- **Verify:** Page loads, navigation renders, quick-add form present, task sections render

#### 5.3 Test Task CRUD via JSF Forms
- **Create:** Submit quick-add form → verify task in database → verify redirect
- **Read:** Navigate to task-detail.xhtml?id=X → verify all fields display
- **Update:** Edit task in settings → save → verify changes persisted
- **Delete:** Delete task → verify removed from database and UI

#### 5.4 Test List/Tag CRUD via Settings Dialogs
- **List:** Open list dialog → fill form → save → verify in list table
- **Tag:** Open tag dialog → fill form → save → verify in tag table
- **Edit/Delete:** Modify existing, verify updates

#### 5.5 Test Kanban Drag-Drop Status Transitions
- **Simulate:** JavaScript drag-drop or direct bean method call
- **Verify:** Task status updated in database, position updated, columns re-render

#### 5.6 Test BuJo Daily/Monthly Log Navigation
- **Daily:** Navigate previous/next/today → verify correct date entries
- **Monthly:** Navigate previous/next/this month → verify entries grouped by day
- **Future Log:** Verify entries beyond current month appear

#### 5.7 Test Filter Queries with Various Combinations
- **Single Filters:** Tag only, List only, Status only, Priority only, Date range only
- **Combined:** Tag + Status, List + Priority + Date, all filters
- **Edge Cases:** No results, all results, invalid date ranges

---

### 6. UI Tests (Playwright)

**Context:** End-to-end browser tests using Playwright (TypeScript) for cross-browser verification.

#### 6.1 Set Up Playwright Test Project with TypeScript
- **Location:** `e2e-tests/` directory at project root
- **Config:** `playwright.config.ts` with projects for chromium, firefox, webkit
- **Base URL:** `http://localhost:9090` (configurable per module)
- **Dependencies:** `@playwright/test`, `typescript`, `ts-node`

#### 6.2 Test Dashboard Loads and Shows Quick-Add Form
- **Steps:** Navigate to `/dashboard.xhtml` → wait for network idle
- **Assertions:** Page title "Orchestra", quick-add input visible, 3 priority sections, tomorrow preview

#### 6.3 Test Navigation Between All Views via Sidebar
- **Views:** Dashboard, Lists, Kanban, Filters, Daily Log, Monthly Log, Settings
- **Assertions:** Each view loads, URL changes, sidebar highlights active view

#### 6.4 Test Task Creation via Quick-Add
- **Steps:** Type in quick-add input → click Add → wait for AJAX
- **Assertions:** Task appears in correct priority section, count updates

#### 6.5 Test Kanban Drag-and-Drop Between Columns
- **Steps:** Drag task from "Open" column → drop in "In Progress" column
- **Assertions:** Task moves visually, status updates in database, position updated

#### 6.6 Test Settings Tabs and Form Submissions
- **Tabs:** General, Notifications, Lists & Tags, Data & Sync, About
- **Forms:** Theme selector, density, startup view, list/tag CRUD dialogs
- **Assertions:** Changes persist, dialogs open/close, validation works

#### 6.7 Test Responsive Layout on Mobile Viewport
- **Viewport:** 375x667 (iPhone SE)
- **Assertions:** Sidebar collapses to hamburger menu, top nav adapts, tables scroll horizontally

#### 6.8 Test Dark/Light Theme Toggle
- **Steps:** Open Settings → General → change theme → save
- **Assertions:** CSS variables update, page re-renders with new colors

---

## LOW PRIORITY: Stitch MCP UI Design

### 7. Stitch MCP Configuration & Design Generation

**Context:** Stitch (stitch.withgoogle.com) is an AI-powered UI design tool. The project has `.vscode/mcp.json` configured but needs an API key.

#### 7.1 Get API Key from stitch.withgoogle.com
- **Action:** Visit https://stitch.withgoogle.com, sign in with Google, generate API key
- **Store:** Add to `.vscode/mcp.json` or environment variable

#### 7.2 Configure .vscode/mcp.json with API Key
- **File:** `.vscode/mcp.json` already exists with Stitch server config
- **Update:** Add `STITCH_API_KEY` environment variable or auth token

#### 7.3 Generate Dashboard Design with Stitch
- **Prompt:** Use `docs/STITCH_DESIGN_BRIEF.md` dashboard prompt
- **Output:** HTML/CSS for dashboard with design system tokens

#### 7.4 Generate Kanban Board Design with Stitch
- **Prompt:** Use STITCH_DESIGN_BRIEF.md kanban prompt
- **Output:** Drag-drop board with 4 columns, task cards

#### 7.5 Generate BuJo Daily/Monthly Log Designs
- **Prompt:** Use STITCH_DESIGN_BRIEF.md bullet journal prompts
- **Output:** Daily log with rapid logging symbols, Monthly log with calendar view

#### 7.6 Generate Settings Modal Designs
- **Prompt:** Use STITCH_DESIGN_BRIEF.md settings prompt
- **Output:** Tabbed settings with forms, dialogs

#### 7.7 Apply Design System to All Generated Screens
- **Action:** Use `apply_design_system` MCP tool with project's design system asset
- **Verify:** All screens use Manrope/Inter, #00478d primary, tonal surfaces

#### 7.8 Export HTML/CSS from Stitch and Integrate
- **Action:** Download generated code, replace/customize existing views
- **Note:** Generated code is starting point - adapt to JSF component structure

---

## LOW PRIORITY: Documentation & Polish

### 8. Documentation Updates

#### 8.1 Update README with Module-Specific Run Instructions
- **Current:** Generic Maven commands
- **Add:** Per-module ports, profiles, Docker commands, verification steps
- **Example:**
  ```bash
  # Mojarra (Spring Boot 4, JDK 27)
  cd jsf-mojarra && mvn spring-boot:run -Pdev
  # → http://localhost:9090/dashboard.xhtml
  
  # MyFaces (Spring Boot 3.4, JDK 27)
  cd jsf-myfaces && mvn spring-boot:run -Pdev
  # → http://localhost:9091/dashboard.xhtml
  ```

#### 8.2 Document Component Conversion Decisions Per Framework
- **File:** `docs/COMPONENT_CONVERSION_GUIDE.md`
- **Content:** Mapping tables for each framework, known issues, workarounds
- **Example:**
  | PrimeFaces | BootsFaces | ButterFaces | ICEfaces |
  |------------|------------|-------------|----------|
  | p:dataTable | b:dataTable | b:dataTable | ace:dataTable |
  | p:dialog | b:modalPanel | b:modalPanel | ace:dialog |
  | update="@form" | update="@form" | update="@form" | render="@form" |

#### 8.3 Add Javadoc to All Public Bean Methods
- **Scope:** All 8 beans × 5 modules = 40 classes
- **Standard:** Class-level @Description, method @param @return @throws

#### 8.4 Create CONTRIBUTING.md with Development Workflow
- **Content:** Branching strategy, commit conventions, PR process, test requirements
- **Commands:** `make test`, `make build`, `make start-all`

#### 8.5 Add Module Comparison Table to Docs
- **File:** `docs/MODULE_COMPARISON.md`
- **Content:** Feature matrix, dependency versions, known limitations per module

---

## Execution Order Recommendation

1. **Week 1:** BootsFaces conversion (15 tasks) → Build & verify
2. **Week 2:** ButterFaces conversion (15 tasks) → Build & verify  
3. **Week 3:** ICEfaces conversion (15 tasks) → Build & verify
4. **Week 4:** Unit tests (14 tasks) → All modules
5. **Week 5:** Integration tests (6 tasks) → All modules
6. **Week 6:** Playwright UI tests (8 tasks) → Cross-module
7. **Ongoing:** Stitch MCP designs (when API key available)
8. **Final:** Documentation polish (5 tasks)

---

## Quick Reference: Key File Locations

```
/home/raymondcoetzee/git/jsf-showcase/
├── pom.xml                                    # Parent POM
├── Makefile                                   # Build/run commands
├── tailwind.config.js                         # Tailwind config
├── docs/
│   ├── TASKS_REMAINING.md                     # THIS FILE
│   ├── DESIGN_SYSTEM.md                       # Design tokens
│   ├── STITCH_DESIGN_BRIEF.md                 # Stitch prompts
│   ├── README.md
│   ├── GLOSSARY.md
│   └── adr/                                   # Architecture decisions
├── jsf-mojarra/
│   ├── pom.xml                                # SB 4.0, Mojarra 4.1.1, PrimeFaces 14
│   └── src/main/
│       ├── java/com/jsf/showcase/mojarra/
│       │   ├── entity/                        # Task, TaskList, Tag, ActivityLog, enums
│       │   ├── repository/                    # Spring Data JPA repos
│       │   ├── bean/                          # 8 CDI beans (@Named)
│       │   └── MojarraApplication.java
│       └── webapp/
│           ├── template.xhtml                 # Base template (p: namespace)
│           ├── dashboard.xhtml
│           ├── lists.xhtml
│           ├── kanban.xhtml
│           ├── filters.xhtml
│           ├── task-detail.xhtml
│           ├── settings.xhtml
│           ├── bujo/daily.xhtml
│           ├── bujo/monthly.xhtml
│           └── views/taskRow.xhtml, kanbanTaskCard.xhtml
├── jsf-myfaces/                               # SB 3.4.3, JoinFaces 5.4.2, PrimeFaces
├── jsf-bootsfaces/                            # SB 2.7.18, JoinFaces 4.7.12, BootsFaces
├── jsf-butterfaces/                           # SB 2.7.18, JoinFaces 4.7.12, ButterFaces
└── jsf-icefaces/                              # SB 2.7.18, Mojarra 2.3.19, ICEfaces ACE 4.3.0
```

---

## Verification Checklist Per Module

After each module's component conversion:

- [ ] `mvn clean package spring-boot:repackage -DskipTests` - BUILD SUCCESS
- [ ] `java -jar target/*.war` - Starts without errors
- [ ] `curl http://localhost:<port>/dashboard.xhtml` - Returns 200 OK
- [ ] Browser test: Dashboard loads, quick-add works
- [ ] Browser test: Navigation to all 7 views works
- [ ] Browser test: Settings tabs switch, dialogs open/close
- [ ] Browser test: Kanban drag-drop moves tasks
- [ ] Browser test: Filters apply/clear work
- [ ] Browser test: BuJo daily/monthly navigation works
- [ ] Browser test: Task detail view shows all fields
- [ ] Mobile viewport: Sidebar toggles, layout responsive

---

*Generated 2026-12-05. Update as tasks are completed.*