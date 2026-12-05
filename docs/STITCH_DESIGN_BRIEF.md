# Orchestra Todo App - Stitch Design Brief

## Project Overview
**Project Name:** Orchestra - Hybrid Task Management & Bullet Journal
**Platform:** Desktop Web (JSF Facelets + Tailwind CSS)
**Design System:** Editorial Efficiency (see DESIGN_SYSTEM.md)

## Target Screens to Generate

### 1. Today's Dashboard (Primary Screen)
**Purpose:** Main entry point showing tasks due today with quick-add and tomorrow preview
**Key Elements:**
- Top Navigation Bar (persistent): Logo, Search, Notifications, User Menu
- Side Navigation Bar (persistent): Dashboard, Lists, Kanban, Filters, BuJo (Daily/Monthly), Settings
- **Main Content Area:**
  - Page Header: "Today's Dashboard" (Manrope headline-sm) + task count (Inter label-md)
  - Quick-Add Input: Minimalist input field (surface_container_low background, md radius)
  - Priority Groups (P1_HIGH, P2_MEDIUM, P3_LOW) as collapsible sections
  - Task Rows: No divider lines, 12px vertical padding, hover → surface_container_high
  - Tomorrow Preview: Compact list at bottom
- **Priority Badges:** Pill-shaped (full radius)
  - High: error text on error_container
  - Medium: tertiary text on tertiary_container
  - Low: secondary text on secondary_container

### 2. Kanban Board View
**Purpose:** Visual workflow management with status columns
**Key Elements:**
- Four Columns: TO DO → IN PROGRESS → BLOCKED → DONE
- Column Headers: Status name + task count badge
- Task Cards: surface_container_lowest background, lg (0.5rem) radius
- Drag-and-drop visual feedback: surface_container_high + ambient shadow
- WIP Limits indicator (optional)
- Empty State: surface_container_highest with centered illustration

### 3. Daily Log (BuJo Rapid Logging)
**Purpose:** Bullet Journal daily page with rapid logging notation
**Key Elements:**
- Date Header: Large, Manrope display-md
- Three Section Types (no dividers):
  - **Tasks (•)**: Bullet symbol • (U+2022), clickable to complete
  - **Events (○)**: Circle symbol ○ (U+25CB)
  - **Notes (—)**: Dash symbol — (U+2014)
- Completed Tasks: × symbol (U+00D7) with strikethrough
- "Close Day" Button: Primary gradient button, fixed bottom-right
- Migrated Tasks: Show with > symbol

### 4. Monthly Log
**Purpose:** Calendar timeline with promoted focus
**Key Elements:**
- Vertical Timeline: Days 1-31 on left rail
- Promoted Focus Panel: Right side, surface_container_low
- Critical Path Items: Highlighted with primary color accent
- Waiting Room: Muted section for blocked/deferred items
- Navigation: Previous/Next month arrows

### 5. Task Detail Editor (Modal/Full Page)
**Purpose:** Rich editor for task properties
**Key Elements:**
- Title Input: Large, Manrope headline-sm
- Rich Text Description: TipTap/Quill editor
- Metadata Grid (2 columns):
  - Due Date Picker (Glassmorphism popover)
  - Priority Select (Segmented control)
  - Status Select
  - Assignee Input
  - Horizon Select (DAILY/WEEKLY/MONTHLY/FUTURE)
  - Tags: Multi-select with pill badges
  - List Assignment: Dropdown
- Activity Log: Reverse chronological, compact entries
- Actions: Save (Primary gradient), Cancel (Tertiary), Delete (Error text)

### 6. Lists Management View
**Purpose:** Create, edit, color-code, archive lists
**Key Elements:**
- List Cards: surface_container_lowest, lg radius
- Each Card: Icon (Material Symbols), Name, Theme Color swatch, Task Count
- Color Picker: Grid of 12 predefined colors
- Archive Toggle: Switch component
- Empty State: Illustration + "Create your first list" CTA

### 7. Filters & Tags View
**Purpose:** Smart filters and tag-based filtering
**Key Elements:**
- Saved Filters Sidebar: surface_container_low
- Filter Chips: Pill badges with counts
- Tag Cloud: Alphabetical, clickable, colored backgrounds
- Active Filter Indicator: Primary vertical pill (4px) on left

## Design Tokens (from DESIGN_SYSTEM.md)

### Colors
```css
--primary: #00478d;
--primary-container: #005eb8;
--surface: #f7f9fb;
--surface-container-low: #f2f4f6;
--surface-container-lowest: #ffffff;
--surface-container-high: #eaecee;
--surface-container-highest: #e0e3e5;
--on-surface: #191c1e;
--on-surface-variant: #515f74;
--error: #ba1a1a;
--error-container: #ffdad6;
--tertiary: #00514a;
--tertiary-container: #a7f3e8;
--secondary: #515f74;
--secondary-container: #e0e3e5;
```

### Typography
```css
--font-display: 'Manrope', sans-serif;  /* Headlines */
--font-body: 'Inter', sans-serif;        /* Body, UI */
--display-md: 45px/52px, Bold;
--headline-sm: 24px/32px, Bold;
--body-md: 14px/20px, Regular;
--label-md: 12px/16px, Medium;
```

### Spacing & Radius
```css
--radius-sm: 0.125rem (2px);
--radius-md: 0.375rem (6px);
--radius-lg: 0.5rem (8px);
--radius-full: 9999px;
--space-4: 1rem (16px);
--space-3: 0.75rem (12px);
```

### Shadows
```css
--shadow-ambient: 0px 12px 32px rgba(25, 28, 30, 0.06);
--shadow-glass: 0px 4px 16px rgba(25, 28, 30, 0.08);
```

## Component Specifications

### Buttons
- **Primary:** Gradient(primary → primary-container), radius-md, on_primary text, 40px min-height
- **Secondary:** Transparent, hover → surface_container_high
- **Tertiary:** Text-only primary color, Medium weight

### Inputs
- **Default:** surface_container_low background, radius-md, no border
- **Focus:** surface_container_lowest + 2px primary border (20% opacity)

### Icons
- Google Material Symbols (outlined weight)
- 20px icon size, 40x40px touch target
- on_surface_variant default, on_surface hover

## Stitch Prompts for Screen Generation

### Prompt 1: Today's Dashboard
> "Create a desktop dashboard for a productivity app called 'Orchestra'. Left sidebar navigation (Dashboard, Lists, Kanban, Filters, Daily Log, Monthly Log, Settings). Main content shows 'Today's Dashboard' with quick-add input at top, then tasks grouped by priority (High/Medium/Low) as collapsible sections. Tasks use rapid logging symbols (• for tasks). Priority badges are pill-shaped: High=red, Medium=teal, Low=gray. Clean editorial aesthetic with Manrope headlines, Inter body, #00478d primary blue, no divider lines, tonal surface layers (white cards on light slate background). Glassmorphism date picker. 1440px wide."

### Prompt 2: Kanban Board
> "Create a Kanban board view for Orchestra productivity app. Four columns: TO DO, IN PROGRESS, BLOCKED, DONE. Each column has header with status name and task count badge. Task cards are white with 8px radius, hover shows subtle shadow. Drag-and-drop visual feedback. Persistent left sidebar nav. Editorial design system: Manrope/Inter fonts, #00478d primary, tonal surfaces, no hard borders. 1440px wide."

### Prompt 3: Daily Log (BuJo)
> "Create a Bullet Journal daily log screen for Orchestra app. Date header large (Manrope). Three sections: Tasks (• bullets), Events (○ circles), Notes (— dashes). Completed tasks show × with strikethrough. 'Close Day' floating action button (primary gradient, glassmorphism). Migrated tasks show > symbol. Left sidebar nav persists. Clean whitespace-heavy layout, tonal surfaces, Manrope/Inter typography. 1440px wide."

### Prompt 4: Task Detail Editor
> "Create a task detail editor modal for Orchestra app. Full-screen or large modal. Title input (Manrope headline), rich text description, metadata grid: due date (glassmorphism picker), priority (segmented), status, assignee, horizon (DAILY/WEEKLY/MONTHLY/FUTURE), tags (multi-select pills), list dropdown. Activity log at bottom. Save (primary gradient), Cancel, Delete actions. Editorial design system. 1440px wide."

## Implementation Notes for JSF + Tailwind

Each screen should be implemented as a Facelets template (`template.xhtml`) with `<ui:insert name="content">` for page-specific content. Tailwind CSS classes map directly to design tokens:

```html
<!-- Surface layers -->
<div class="bg-white">                    <!-- surface-container-lowest -->
<div class="bg-slate-50">                 <!-- surface -->
<div class="bg-slate-100">                <!-- surface-container-low -->
<div class="bg-slate-200">                <!-- surface-container-highest -->

<!-- Primary gradient button -->
<button class="bg-gradient-to-r from-[#00478d] to-[#005eb8] text-white rounded-md px-4 py-2">

<!-- Glassmorphism -->
<div class="bg-white/80 backdrop-blur-[12px]">

<!-- Priority badges -->
<span class="rounded-full px-2 py-0.5 text-xs font-medium bg-red-100 text-red-800">  <!-- High -->
<span class="rounded-full px-2 py-0.5 text-xs font-medium bg-teal-100 text-teal-800">  <!-- Medium -->
<span class="rounded-full px-2 py-0.5 text-xs font-medium bg-gray-100 text-gray-700">   <!-- Low -->
```

## Next Steps
1. Set up Stitch API key: `source setup-stitch.sh`
2. Create Stitch project: "Orchestra Todo App"
3. Generate screens using prompts above
4. Export HTML/CSS from Stitch
5. Map to JSF Facelets + Tailwind components per module
6. Implement managed beans for each view

## References
- DESIGN_SYSTEM.md - Complete design specification
- GLOSSARY.md - Domain terminology
- docs/adr/ - Architecture decisions