# Glossary

This glossary defines the core domain terms used in the JSF Showcase "Orchestra" todo application.

---

## A

### ActivityLog
An audit trail record capturing actions performed on a Task (creation, updates, completion, migration). Contains the action type, details, associated task, performer, and timestamp.

### Assignee
The person responsible for a Task. Stored as a simple string (name/email) in this version; could be expanded to a User entity.

---

## B

### BootsFaces
A JSF component library that wraps Bootstrap 3/4 components as JSF tags. Used in the `jsf-bootsfaces` module.

### BuJo (Bullet Journal)
An analog productivity system by Ryder Carroll using rapid logging, collections, and migration. This application implements a digital BuJo workflow alongside traditional task management.

### ButterFaces
A JSF component library based on Bootstrap 5. Used in the `jsf-butterfaces` module.

---

## C

### CDI (Contexts and Dependency Injection)
Jakarta EE standard for dependency injection and contextual lifecycle management. Two implementations used in this showcase:
- **Weld** - Reference implementation (Mojarra, ICEfaces modules)
- **Spring DI** - Spring's built-in DI container (MyFaces, ButterFaces modules via JoinFaces)

### Close Day
A BuJo workflow action: reviewing unfinished tasks from the Daily Log and deciding to migrate them forward, promote to Monthly Log, or discard.

### Collection
In BuJo terminology, a themed list of related items. In this application, represented by **TaskList**.

### Critical Path
In the Monthly Log view, the sequence of dependent tasks that determines the minimum project duration.

---

## D

### Daily Log
The BuJo daily page showing tasks, events, and notes for today using rapid logging notation (• ○ — ×).

### Demote
A BuJo workflow action: pulling tasks from the Monthly Log down into the Daily or Weekly Log for active work.

---

## E

### EntryType
Classification of a Task item following BuJo rapid logging:
- **TASK** (•) - Actionable item to complete
- **EVENT** (○) - Time-specific occurrence
- **NOTE** (—) - Information to remember

### Event
See **EntryType**.

---

## F

### Future Log
In BuJo, a collection for items scheduled beyond the current month. In this application, represented by **Horizon.FUTURE**.

---

## H

### Horizon
The time horizon/category for a Task in BuJo methodology:
- **DAILY** - Today's tasks
- **WEEKLY** - This week's tasks
- **MONTHLY** - This month's tasks
- **FUTURE** - Someday/maybe items

---

## I

### ICEfaces
A JSF component library with AJAX push capabilities (ICEpush). Used in the `jsf-icefaces` module with the ACE component suite.

---

## J

### JoinFaces
A Spring Boot starter integration for JSF that auto-configures JSF implementations (Mojarra/MyFaces), component libraries (PrimeFaces, BootsFaces, ButterFaces), and CDI. Used in MyFaces, BootsFaces, and ButterFaces modules.

### JSF (Jakarta Faces / JavaServer Faces)
Component-based web framework for Java. This showcase demonstrates multiple implementations:
- **Mojarra** - Reference implementation (Glassfish)
- **MyFaces** - Apache implementation

---

## K

### Kanban Board
A visual workflow management method showing tasks grouped by status columns (TO DO, IN PROGRESS, BLOCKED, DONE).

---

## M

### Migration
In BuJo, the intentional act of moving unfinished tasks forward (to next day, to monthly log) or discarding them. Core to the "intentional" philosophy.

### Monthly Log
BuJo monthly overview page with calendar timeline and task list for the month.

### Mojarra
The reference implementation of Jakarta Faces (formerly JavaServer Faces). Used in `jsf-mojarra` and `jsf-icefaces` modules.

### MyFaces
Apache's implementation of Jakarta Faces. Used in `jsf-myfaces` and `jsf-butterfaces` modules via JoinFaces.

---

## N

### Note
See **EntryType**.

---

## P

### PrimeFaces
A comprehensive JSF component library with 100+ components. Used in `jsf-mojarra` and `jsf-myfaces` modules.

### Priority
Task importance level:
- **P1_HIGH** - Critical, urgent
- **P2_MEDIUM** - Important, planned
- **P3_LOW** - Nice to have, backlog

### Promote
A BuJo workflow action: elevating a task from Daily Log to Monthly Log for longer-term tracking.

---

## S

### Smart Filter
A saved, named query for tasks (e.g., "High Priority Bugs", "Due This Week", "Assigned to Me").

### Status
Current state of a Task:
- **OPEN** - Created, not yet started
- **IN_PROGRESS** - Actively being worked on
- **BLOCKED** - Waiting on external dependency
- **DONE** - Completed
- **MIGRATED** - Moved to another horizon (BuJo)

---

## T

### Tag
A label for categorizing tasks (e.g., #Strategy, #Design, #Infrastructure). Many-to-many with Task.

### Task
The core domain entity representing a single actionable item, event, or note. Unifies traditional todo items and BuJo rapid logging entries.

### TaskList
A named collection of Tasks (equivalent to a Project in Todoist or Collection in BuJo). Has name, description, icon, color, sharing, and archive status.

---

## W

### Weld
The reference implementation of Jakarta CDI. Used in Mojarra, BootsFaces, and ICEfaces modules.

### Waiting Room
In the Monthly Log, a holding area for tasks that are not yet actionable but shouldn't be forgotten.

### Weekly Log
BuJo weekly overview page showing tasks for the current week.

---

## Cross-References

| Term | Module | Implementation |
|------|--------|----------------|
| Task | All | JPA Entity |
| TaskList | All | JPA Entity |
| Tag | All | JPA Entity |
| ActivityLog | All | JPA Entity |
| Priority | All | Enum |
| Status | All | Enum |
| EntryType | All | Enum |
| Horizon | All | Enum |

---

*This glossary is maintained alongside the code. When domain language evolves, update this file.*