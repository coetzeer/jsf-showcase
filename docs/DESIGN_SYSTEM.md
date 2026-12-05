# Design System Specification: Editorial Efficiency

## 1. Overview & Creative North Star: "The Orchestrated Workspace"
This design system moves beyond the utility of a standard "to-do list" to create a high-end, editorial productivity environment. Our Creative North Star is **The Orchestrated Workspace**. 

We reject the "boxed-in" feeling of legacy productivity tools. Instead of rigid grids and heavy borders, we utilize **intentional asymmetry**, **tonal depth**, and **breathable white space**. The interface should feel like a premium physical planner—expensive paper, crisp ink, and a sense of calm authority. By leveraging high-contrast typography (Manrope for headlines) against a utilitarian body face (Inter), we create a visual rhythm that guides the user's focus toward deep work, not the interface itself.

---

## 2. Colors & Surface Philosophy
The palette is rooted in a "Cool Slate" foundation, using shifts in luminance rather than lines to define structure.

### The "No-Line" Rule
**Explicit Instruction:** 1px solid borders for sectioning are prohibited. Boundaries must be defined solely through background color shifts. Use `surface-container-low` for secondary sidebars and `surface-container-lowest` for the primary work canvas.

### Surface Hierarchy & Nesting
Treat the UI as a series of physical layers.
*   **Base Layer:** `surface` (#f7f9fb)
*   **Secondary Workspaces:** `surface-container-low` (#f2f4f6)
*   **Active Elements/Cards:** `surface-container-lowest` (#ffffff)
*   **Elevated Overlays:** `surface-container-highest` (#e0e3e5)

### The "Glass & Gradient" Rule
To elevate the "Deep Blue" primary action (#00478d), use **Signature Textures**. Instead of flat fills for primary buttons or hero progress bars, apply a subtle linear gradient from `primary` (#00478d) to `primary_container` (#005eb8). For floating action buttons or date picker popovers, use **Glassmorphism**: apply `surface_container_lowest` at 80% opacity with a 12px backdrop-blur to allow underlying task colors to bleed through softly.

---

## 3. Typography: The Editorial Scale
We use a dual-typeface system to balance character with clarity.

*   **Display & Headlines (Manrope):** Use `display-md` and `headline-sm` for page headers and project titles. The geometric nature of Manrope provides an authoritative, premium feel.
*   **Body & Labels (Inter):** All functional data—task names, descriptions, and metadata—uses Inter. It is tuned for maximum readability at small scales (e.g., `body-md` for task titles).
*   **Intentional Contrast:** Pair a `headline-sm` (Manrope, Bold) project title with a `label-md` (Inter, Medium, `on_surface_variant`) task count to create a clear information hierarchy.

---

## 4. Elevation & Depth: Tonal Layering
Traditional drop shadows are too "heavy" for a productivity-focused app. We achieve depth through the **Layering Principle**.

*   **Ambient Shadows:** For floating elements like Modals or Context Menus, use a custom shadow: `0px 12px 32px rgba(25, 28, 30, 0.06)`. The tint is derived from `on_surface`, making the shadow feel like a natural light obstruction rather than a gray smudge.
*   **The "Ghost Border" Fallback:** If high-contrast environments require a separator, use the `outline_variant` token at **15% opacity**. It should be felt, not seen.
*   **Depth through Motion:** When a task row is dragged, transition its background from `surface_container_lowest` to `surface_container_high` and apply the Ambient Shadow.

---

## 5. Components

### Task Rows & List Items
*   **Constraint:** Forbid the use of divider lines between tasks.
*   **Execution:** Use 12px of vertical padding. Separate tasks through a `surface-container-lowest` card style or simply by maintaining a rigorous vertical rhythm.
*   **Interaction:** On hover, the background should shift to `surface-container-high` with a `lg` (0.5rem) corner radius.

### Priority Badges (Status Colors)
*   **High (Error):** Use `error` text on `error_container` background.
*   **Medium (Tertiary):** Use `tertiary` (#00514a) text on `tertiary_container`.
*   **Low (Secondary):** Use `secondary` (#515f74) text on `secondary_container`.
*   **Shape:** Use `full` (9999px) roundedness for a pill-shaped "status" feel.

### Action Buttons
*   **Primary:** Gradient fill (Primary to Primary Container), `md` (0.375rem) radius, `on_primary` text.
*   **Secondary:** No fill. `surface_container_high` background on hover only.
*   **Tertiary:** Text-only using the `primary` color token, Medium weight.

### Input Fields
*   **Style:** Minimalist. No bottom line or full border. Use `surface_container_low` as a subtle background fill with a `md` corner radius.
*   **Focus State:** The background shifts to `surface_container_lowest` with a 2px `primary` "Ghost Border" (20% opacity).

### Sidebar Navigation
*   **Structure:** Set on `surface_container_low`. 
*   **Active State:** Use a "Negative Space" indicator—a small vertical pill (4px wide) in `primary` color on the far left, with the text shifting to `on_primary_fixed_variant`.

---

## 6. Do's and Don'ts

### Do
*   **DO** use whitespace as a functional tool to group related tasks.
*   **DO** use `surface_container_highest` for "Empty States" to make them feel like a natural part of the UI.
*   **DO** ensure all interactive icons have at least a 40x40px touch/click target, even if the icon itself is 20px.

### Don't
*   **DON'T** use 100% black (#000000) for text. Always use `on_surface` (#191c1e) to maintain a premium, softer contrast.
*   **DON'T** use "Standard" 4px rounded corners for everything. Mix `lg` (0.5rem) for cards and `full` for badges to create visual variety.
*   **DON'T** stack more than three levels of surface nesting. If you need more depth, use an Ambient Shadow or a Glassmorphism overlay.