# Student Project Management System

## Presentation and team guide

**Course:** CS 2010 - Object Oriented Programming with Java  
**Presentation date:** Monday, December 28, 2026  
**Project:** Student Project Management System  
**GitHub:** https://github.com/habtamugdinsa-coder/Group-project  
**Application type:** JavaFX desktop application  
**Language and libraries:** Java, JavaFX 25.0.2, Maven, JUnit 5  
**Persistent storage:** Local UTF-8 TSV text file

This document is for all five group members. It explains the system, maps the project to the course topics, suggests a 15-minute PowerPoint presentation, provides a live-demo script, and anticipates likely instructor questions.

---

# 1. One-sentence project summary

The Student Project Management System is a Java desktop application that allows users to create academic projects, organize teams of students, assign and track tasks, monitor deadlines, and calculate project completion and individual weighted contribution.

Use this short summary for the beginning of the presentation:

> We built a local Java desktop application that manages the complete lifecycle of a student project. A project can have a team, team members, tasks, priorities, statuses, and deadlines. The application uses object-oriented design, JavaFX for the graphical interface, a text-file persistence layer, Maven for build management, and JUnit for automated testing.

---

# 2. Problem area

Students working in teams often need to manage several kinds of information:

- Which projects exist
- Who belongs to each project team
- What work must be completed
- Which student is responsible for each task
- Which tasks are due soon or overdue
- Which tasks are completed
- How much work each member has contributed
- Whether data will still exist after closing the application

Without an organized system, this information is often scattered across messages, documents, spreadsheets, or individual memory.

Our system provides one organized workspace for those activities.

## The solution

The system provides six main areas:

1. **Overview** - displays project, task, upcoming, and overdue summaries.
2. **Projects** - creates, edits, and deletes projects.
3. **Team** - creates a team and adds or removes students.
4. **Tasks** - creates, edits, assigns, deletes, and updates tasks.
5. **Deadlines** - separates upcoming work from overdue work.
6. **Reports** - calculates project completion and individual weighted contributions.

The active-project picker connects the project-specific Team, Tasks, and Reports screens.

---

# 3. Major functionality

## Projects

- Create a project with an ID, title, description, and optional deadline.
- Edit project details.
- Delete a project and its associated team and tasks.
- Project IDs must be unique.
- Projects are sorted alphabetically in the project list.

## Teams

- Create one team for a project.
- Rename a team.
- Add students using a student ID and name.
- Remove students.
- Student IDs must be unique within a team.
- A student cannot be removed if tasks are still assigned to that student.

## Tasks

- Create tasks only after the project has a team and at least one member.
- Assign a task to a member of the selected project's team.
- Give a task a required deadline.
- Assign priorities:
  - Low = 1
  - Medium = 2
  - High = 3
- Track status:
  - Not Started
  - In Progress
  - Completed
- Edit or delete tasks.
- Task IDs must be unique within their project.

## Deadlines

- A task due today is upcoming.
- A task from today through seven days ahead is upcoming.
- A task past its deadline is overdue.
- Completed tasks are excluded from both deadline lists.

## Reports

- Project completion percentage =
  `completed task count / total task count * 100`
- Individual contribution uses weighted completed work.
- Weighted contribution =
  `student's completed priority weight / total completed project priority weight * 100`
- The Low, Medium, and High weights are 1, 2, and 3.
- If a project has no completed work, contribution is reported as "Not available yet."

---

# 4. System architecture

The project uses a layered design:

```text
JavaFX Application
  -> Workspace and screen classes
  -> UiSupport snapshot classes
  -> ProjectTaskQueue
  -> ProjectManager
  -> ProjectRepository interface
  -> TextFileProjectRepository
  -> local projects.tsv file
```

The domain model and the GUI are kept separate. The GUI does not directly read or write the text file. It sends operations through `ProjectTaskQueue`, which uses `ProjectManager` and the repository.

## Why this separation is useful

- Domain rules are in one place.
- GUI classes do not need to know the storage format.
- The repository can be replaced or tested with an in-memory implementation.
- Persistence rules can be changed without redesigning every screen.
- Console and GUI interfaces can use the same `ProjectManager`.

---

# 5. Package structure

```text
com.studentpm.app
  - StudentProjectManagerApp
  - ConsoleApplication

com.studentpm.model
  - User
  - Student
  - Team
  - Project
  - Task
  - Deadline
  - TaskPriority
  - TaskStatus
  - ProgressReport
  - IndividualContributionReport

com.studentpm.services
  - ProjectManager
  - ProjectRepository
  - TextFileProjectRepository
  - ProjectPersistenceException

com.studentpm.ui
  - WorkspaceView
  - ProjectTaskQueue
  - UiSupport
  - DashboardView
  - ProjectsView
  - TeamView
  - TasksView
  - DeadlinesView
  - ReportsView
```

---

# 6. Major classes and responsibilities

## `User` - abstract base class

`User` stores shared identity information:

- `id`
- `name`

It declares:

```java
public abstract String getRole();
```

This makes `User` an abstract class because the class is not intended to represent a complete user type by itself. Subclasses must define a role.

OOP concepts demonstrated:

- Abstraction
- Inheritance
- Encapsulation
- Final access to ID and name
- Identity-based `equals` and `hashCode`

## `Student`

`Student` extends `User`.

It provides:

```java
@Override
public String getRole() {
    return "Student";
}
```

`Student` is final, so it cannot be subclassed.

## `Team`

`Team` represents a named group of students.

Important responsibilities:

- Store a team name.
- Store an `ArrayList<Student>`.
- Add, remove, and find members.
- Prevent duplicate student IDs.
- Return an unmodifiable list of members.

The unmodifiable list protects the `Team` object from direct outside modification.

## `Project`

`Project` is the central domain object.

It contains:

- Project ID
- Title
- Description
- Optional deadline
- Team
- List of tasks

Important responsibilities:

- Validate required project fields.
- Reject tasks that belong to another project.
- Prevent duplicate task IDs.
- Add, replace, and remove tasks.
- Update project details.

The relationship is:

- One project can have at most one team.
- One project can have zero or more tasks.
- A team can contain zero or more students.
- A task belongs to one project.
- A task may refer to one student.

## `Task`

`Task` represents one unit of work.

It contains:

- Task ID
- Project ID
- Title
- Optional assignee
- Required deadline
- Priority
- Status

It uses:

- `Optional<Student>` for assignment, which expresses that an assignee may not exist.
- `TaskPriority` for the priority.
- `TaskStatus` for the workflow state.
- Immutable task fields in normal operation.
- `withDetails(...)` to create a replacement task when editing.

The private constructor and `restore(...)` method allow older unassigned task records to be loaded without violating normal requirements for newly created tasks.

## `Deadline`

`Deadline` uses `LocalDate` and Java time calculations.

It has two important methods:

- `isUpcoming(today)`
- `isOverdue(today)`

Upcoming means:

- Today or later
- No more than seven days from today

Overdue means:

- The deadline is before today

`Deadline` is final and immutable.

## `TaskPriority`

`TaskPriority` is an enum:

- `LOW("Low", 1)`
- `MEDIUM("Medium", 2)`
- `HIGH("High", 3)`

An enum is better than plain strings because it restricts the allowed values and prevents spelling mistakes.

The priority weight is used for individual contribution reporting.

## `TaskStatus`

`TaskStatus` is an enum:

- `NOT_STARTED`
- `IN_PROGRESS`
- `COMPLETED`

The enum stores a display label for the GUI and console.

## `ProgressReport`

`ProgressReport` summarizes one project's task statuses.

It uses:

- `EnumMap<TaskStatus, Integer>` to count each status.
- `OptionalDouble` to represent the possible absence of a percentage.

The report calculates completion from completed tasks divided by total tasks.

It should explain that the report is separate from the project object because reporting is a derived calculation rather than stored project data.

## `IndividualContributionReport`

This immutable report stores:

- Student
- Number of assigned tasks
- Number of completed tasks
- Completed priority weight
- Total completed project weight

Its contribution percentage is:

```text
student completed priority weight / project completed priority weight
```

This gives meaningful contributions: finishing a high-priority task contributes more than finishing a low-priority task.

## `ProjectManager`

`ProjectManager` is the main application service and acts as a coordinator.

It is responsible for:

- Loading projects at construction
- Listing and finding projects
- Creating, updating, and deleting projects
- Creating and renaming teams
- Adding and removing students
- Creating, editing, status-changing, and deleting tasks
- Listing upcoming and overdue tasks
- Generating progress reports
- Generating contribution reports
- Saving changes through a repository

It demonstrates the transactional rollback pattern:

1. Save the old value or remove the new object.
2. Modify the domain object.
3. Try to save.
4. If saving fails, restore the old state.

This prevents an in-memory object from appearing to change when persistence failed.

## `ProjectRepository`

`ProjectRepository` is an interface:

```java
List<Project> load();
void save(List<Project> projects);
```

It provides an abstraction for storage.

This is a strong presentation example of the interface/implementation concept:

- `ProjectManager` depends on `ProjectRepository`.
- `TextFileProjectRepository` implements the interface.
- Tests use an in-memory repository implementation.

## `TextFileProjectRepository`

This class implements:

- Local UTF-8 file loading
- UTF-8 TSV formatting
- Base64 encoding of text values
- Legacy data import
- Atomic save behavior
- Temporary-file replacement
- Damaged-file detection

The data file is stored at:

```text
%USERPROFILE%\ .student-project-manager\projects.tsv
```

For a presentation, explain the file location as the user's local `.student-project-manager` folder.

Two formats are supported:

- `V2` current format
- Legacy format from earlier project versions

The legacy loader can import older projects and explicitly create legacy tasks as unassigned.

## `ProjectPersistenceException`

This custom exception extends `RuntimeException`.

It gives persistence failures a project-specific message and preserves the original cause.

This is an example of custom exception handling.

## `StudentProjectManagerApp`

This is the JavaFX entry point.

It:

- Extends `Application`
- Creates the scene
- Loads `app.css`
- Starts a loading state
- Initializes project data
- Shows `WorkspaceView`
- Shows a startup error with a retry action

The `main` method calls `launch(...)`.

## `ProjectTaskQueue`

This class keeps data operations from directly blocking the JavaFX UI thread.

It uses:

- `ExecutorService`
- `Executors.newSingleThreadExecutor(...)`
- A daemon background thread
- `Platform.runLater(...)`

The result pattern is:

1. Perform an operation on a background thread.
2. Return or throw a result.
3. Use `Platform.runLater` to update JavaFX controls on the application thread.

## `WorkspaceView`

`WorkspaceView` creates:

- Header
- Active-project picker
- Sidebar navigation
- Page host
- Status bar
- Keyboard shortcuts

It creates one instance of every main page and refreshes the active page whenever the selected project changes.

The inner `RefreshablePage` interface requires:

- `view()`
- `refresh()`

This is an example of composition and polymorphism.

## `UiSupport`

`UiSupport` creates immutable record-style snapshots for the screens.

Examples:

- `ProjectChoice`
- `ProjectRow`
- `TeamSnapshot`
- `TaskWorkspace`
- `DeadlineSnapshot`
- `DashboardSnapshot`
- `ReportSnapshot`
- `ContributionRow`

It also provides reusable:

- Form layout
- Tables
- Dialogs
- Confirmation dialogs
- Error dialogs
- Date formatting
- Percentage formatting

## UI screen classes

### `DashboardView`

Shows:

- Project count
- Task count
- Completed task count
- Upcoming task count
- Overdue task count
- Five upcoming task records

### `ProjectsView`

Provides project creation, editing, deletion, and active-project selection.

### `TeamView`

Provides team creation or rename and student add/remove operations.

### `TasksView`

Provides task creation, editing, status changes, assignment, and deletion.

### `DeadlinesView`

Shows two tabbed lists:

- Upcoming
- Overdue

### `ReportsView`

Shows:

- Progress bar
- Completed, in-progress, and not-started counts
- Individual weighted contribution table

---

# 7. Data flow examples

## Creating a project

1. The user enters project details in `ProjectsView`.
2. `UiSupport.showFormDialog(...)` validates required fields.
3. The view sends an operation to `ProjectTaskQueue`.
4. `ProjectManager.createProject(...)` creates a `Project`.
5. `TextFileProjectRepository.save(...)` writes the project list.
6. The UI receives success and refreshes project choices.

## Creating a task

1. The user selects a project.
2. `TasksView` requests team and task data.
3. `UiSupport.taskWorkspace(...)` creates a snapshot.
4. The user enters title, assignee, deadline, and priority.
5. `ProjectManager.createTask(...)` verifies the assignee belongs to the team.
6. A `Task` is added to the `Project`.
7. The repository saves the complete project collection.

## Generating a contribution report

1. `ReportsView` sends `UiSupport.reportSnapshot(...)`.
2. `ProjectManager.contributionReports(...)` finds total completed priority weight.
3. For every team member, the manager finds assigned tasks.
4. Completed task weights are added.
5. `IndividualContributionReport` calculates the percentage.
6. `UiSupport` converts the result into display text.
7. The table and completion bar are updated.

---

# 8. Object-oriented concepts demonstrated

## Classes and objects

Classes are blueprints. Objects are created examples of those blueprints.

Examples:

- `new Project(...)`
- `new Student(...)`
- `new Task(...)`
- `new Team(...)`
- `new Deadline(...)`

## Encapsulation

Fields are private or final where appropriate.

Example:

- `Project` stores private fields.
- Values are changed through methods such as `updateDetails(...)`.
- `Task` fields are private and final.

Validation also occurs inside constructors and update methods.

## Inheritance

`Student` inherits from abstract `User`.

The hierarchy is:

```text
User
  abstract
  getRole()
        |
      Student
      getRole() returns "Student"
```

## Polymorphism

Polymorphism means one reference or interface can be implemented by multiple types.

Examples:

- `ProjectRepository` may be implemented by `TextFileProjectRepository`.
- Tests use another implementation in `InMemoryRepository`.
- Every UI refreshable page implements `WorkspaceView.RefreshablePage`.
- `Deadline` and `Task` objects can behave through their common Java object methods.

An abstract method such as `User.getRole()` is resolved differently depending on the subclass.

## Abstraction

Abstraction hides implementation details behind classes and interfaces.

Examples:

- `ProjectRepository` hides how project data is loaded and saved.
- `ProjectManager` hides domain operations behind meaningful methods.
- `User` hides shared user identity and role responsibilities.

## Composition and aggregation

- A `Project` contains a list of `Task` objects.
- A `Project` has a `Team`.
- A `Team` contains a list of `Student` objects.
- `Task` references a `Student`.

In UML terms:

- Project owns tasks more strongly (composition-like).
- Project has a team and task objects are contained in project behavior.
- Team and students are related as members.

## Immutability

Several important objects use final fields:

- `User`
- `Deadline`
- `TaskPriority`
- `TaskStatus`
- `Task`
- Report classes

Immutability helps prevent accidental changes and makes state easier to understand.

## Abstraction with `Optional`

The project uses `Optional` for values that may not exist:

- Finding a project
- Finding a task
- Finding a team member
- Finding a task assignee
- A project progress percentage
- A contribution percentage

This reduces risks associated with directly checking or dereferencing `null`.

## Constructors and validation

Constructors validate required values.

Examples:

- Blank user names and IDs are rejected.
- Task deadlines and priorities are required.
- Task assignees are required for normal task creation.
- Team names are required.

## Interfaces

The project uses interfaces and classes:

- `ProjectRepository`
- Java's `Runnable`
- Java's `Consumer`
- Java's `Function`
- JavaFX callback interfaces
- `WorkspaceView.RefreshablePage`

## Exceptions

The project distinguishes:

- `IllegalArgumentException` for invalid input or invalid domain values.
- `IllegalStateException` for operations attempted at an invalid point.
- `ProjectPersistenceException` for damaged or inaccessible persistence data.

The UI catches these and displays useful error dialogs instead of crashing.

---

# 9. Quarter syllabus topics demonstrated

The course syllabus shown to us includes:

1. Introduction to OOP and Java
2. Java basics, program flow control, arrays, strings, input/output
3. Classes, objects, methods, constructors, Javadocs
4. Command-line arguments, packages, Javadocs
5. Inheritance, polymorphism, dynamic dispatch
6. Abstract classes, interfaces, enums
7. Exceptions, unit testing, generics
8. Collections, lists, queues
9. Recursion
10. Sort and search

We do not need to claim every topic is used if it is not central. The presentation should accurately explain only the topics that are actually present.

## Topics strongly demonstrated

### Java basics and program flow

- `if`, `for`, `while`, `switch`
- Primitive and reference values
- Strings
- Constructors
- Methods
- LocalDate calculations

### Classes and objects

Nearly every domain concept is modeled as a class or enum.

### Constructors

The classes validate state in constructors.

### Methods

Methods are organized around a clear responsibility.

### Packages

The project uses:

- `com.studentpm.app`
- `com.studentpm.model`
- `com.studentpm.services`
- `com.studentpm.ui`

### Javadocs

Several classes include Javadoc-style comments describing responsibility.

### Inheritance

`Student` extends `User`.

### Polymorphism

The repository interface and UI refreshable page interface demonstrate polymorphism.

### Dynamic dispatch

Calls to `Student.getRole()` resolve to `Student`'s implementation even though the base type declares `getRole()` abstractly.

### Abstract classes

`User` is abstract.

### Interfaces

`ProjectRepository` is an interface.

### Enums

`TaskPriority` and `TaskStatus` are enums.

### Exceptions

The system uses standard and custom exceptions.

### Unit testing

JUnit 5 tests cover domain behavior and UI snapshots.

### Collections

The project uses:

- `List`
- `ArrayList`
- `Map`
- `EnumMap`
- `HashSet`
- Streams
- `Optional`

### Sort and search

- Projects are sorted by title.
- Tasks are sorted by deadline and title.
- Team and project records are searched by ID.
- Legacy data uses sets and lists.

## Topics not strongly used

Be honest if asked:

- Recursion is not a central feature.
- Command-line arguments are not used in the application entry point.
- A database is not used.
- Arrays are used only incidentally in Java; the main data structures are collections.

The rubric gives extra points for technologies outside the normal syllabus. JavaFX and JUnit are the strongest examples.

---

# 10. Technologies outside the quarter topics

Mention these in the presentation as extra complexity and investigation:

## JavaFX

The application uses:

- `Application`
- `Stage`
- `Scene`
- `BorderPane`
- `VBox`
- `HBox`
- `GridPane`
- `TableView`
- `ComboBox`
- `DatePicker`
- `Dialog`
- `ProgressBar`
- CSS styling

This is outside a basic console-only Java course.

## Maven

Maven manages:

- Java version
- JavaFX dependency
- JUnit dependency
- Compiling
- Testing
- Launching JavaFX

## JUnit 5

JUnit provides automated tests.

The test suite includes:

- Domain rule tests
- Deadline boundary tests
- Report calculation tests
- Persistence round-trip tests
- Legacy import tests
- Rollback tests
- Console workflow tests
- UI snapshot tests

## JUnit `@TempDir`

Tests create temporary directories instead of touching permanent project data.

## Java time API

`LocalDate`, `ChronoUnit`, and date formatting are used for deadlines.

## Java streams

Streams and lambda expressions perform filtering, mapping, sorting, and counting.

Examples:

- Finding a project
- Finding a team member
- Filtering completed tasks
- Calculating total priority weight
- Sorting tasks

## Java concurrency

`ExecutorService` and `Platform.runLater` keep slow operations away from the JavaFX application thread.

## Local file persistence

The project stores data as UTF-8 TSV rather than using a database.

Additional details:

- Base64 encoding protects text values containing tabs.
- Atomic move replaces the data file safely.
- A temporary file is used during saving.
- Legacy file formats can still be imported.

## CSS theme

The application stylesheet uses:

- Deep teal `#123B45`
- Teal `#168C85`
- Warm white `#F7F8F5`
- White cards
- Amber `#E6A23C`

This demonstrates separation of presentation styling from Java code.

---

# 11. Testing and quality

The latest documented test run was:

```text
BUILD SUCCESS
10 tests run
0 failures
0 errors
0 skipped
```

The test suite covers:

- Student inheritance
- Invalid task assignment
- Upcoming and overdue boundaries
- Completed task exclusion
- Project completion
- Weighted contribution
- No-completed-work behavior
- Persistence and reload
- Legacy data import
- Damaged files
- Save rollback
- Console menu behavior
- Console end-to-end workflow
- UI snapshot calculations

## Run commands

From the project root:

```powershell
mvn verify
mvn javafx:run
```

Use Java 25 and JavaFX 25.0.2 for the normal project configuration.

---

# 12. Five-person presentation assignment

The rubric requires one presenter, one live demonstrator, and three question responders.

The following is only a recommended division. Adjust names and strengths for the group.

## Person 1 - Presentation lead

Responsibilities:

- Introduce the team and project.
- Explain the problem.
- Explain the proposed solution.
- Present the major features.
- Explain the overall architecture.
- Hand over to the demo person.
- Summarize and close.
- Answer architecture and design questions if needed.

## Person 2 - Live demonstrator

Responsibilities:

- Open the application.
- Create the project.
- Create a team.
- Add team members.
- Create three tasks.
- Change statuses.
- Open the deadline and report screens.
- Close and reopen the application for persistence.
- Keep exact interaction steps ready.

## Person 3 - OOP responder

Primary topic:

- Classes and objects
- Encapsulation
- Inheritance
- Polymorphism
- Abstract classes
- Methods and constructors

## Person 4 - Data and logic responder

Primary topic:

- Reports
- Deadline calculations
- Priority weights
- Collections
- Sorting and searching
- Persistence
- Legacy formats

## Person 5 - Tools and testing responder

Primary topic:

- JavaFX
- Maven
- JUnit
- Exceptions
- Repository interface
- Concurrency
- Testing and validation
- GitHub and submission

Even with assigned topics, every member should know the complete overview. Equal participation is required.

---

# 13. 15-minute PowerPoint outline

Use one main point per slide. Avoid long paragraphs.

## Slide 1 - Title and team

Suggested title:

**Student Project Management System**

Include:

- CS 2010
- Team members
- Java and JavaFX
- December 28, 2026

Timing: 30 seconds.

## Slide 2 - Project problem

Include:

- Academic team projects contain many moving parts.
- Tasks, owners, deadlines, priorities, and progress must be coordinated.
- Individual contributions are difficult to measure.

Timing: 45 seconds.

## Slide 3 - Project solution

Include:

- One desktop workspace.
- Project, team, task, deadline, and report management.
- Local persistent storage.

Timing: 45 seconds.

## Slide 4 - Main features

Use six icons or six short bullets:

- Overview
- Projects
- Team
- Tasks
- Deadlines
- Reports

Timing: 1 minute.

## Slide 5 - Technology stack

Include:

- Java
- JavaFX
- Maven
- JUnit
- UTF-8 TSV file storage

Mark JavaFX and JUnit as outside the basic course constructs.

Timing: 45 seconds.

## Slide 6 - Architecture

Use a diagram:

```text
JavaFX UI
  -> ProjectTaskQueue
  -> ProjectManager
  -> ProjectRepository
  -> TextFileProjectRepository
  -> projects.tsv
```

Explain separation of concerns.

Timing: 1 minute.

## Slide 7 - Domain model

Show:

```text
User <- Student
Project o-- Team o-- Student
Project *-- Task
Task --> Deadline
Task --> TaskPriority
Task --> TaskStatus
```

Timing: 1 minute.

## Slide 8 - OOP concepts

Use four boxes:

- Encapsulation
- Inheritance
- Polymorphism
- Abstraction

Add composition and immutability in smaller text.

Timing: 1 minute 15 seconds.

## Slide 9 - Core logic and calculations

Include:

- Completion = completed / total
- Low = 1
- Medium = 2
- High = 3
- Contribution = completed student's weight / total completed project weight
- Upcoming = today through seven days

Timing: 1 minute.

## Slide 10 - Persistence and validation

Include:

- Local file storage
- UTF-8 TSV
- Base64 encoded fields
- Legacy import
- Atomic file replacement
- Custom exceptions
- Rollback after save failure

Timing: 45 seconds.

## Slide 11 - Testing

Include:

- JUnit 5
- 10 tests
- 0 failures
- 0 errors
- Domain, persistence, console, and UI snapshot testing

Timing: 45 seconds.

## Slide 12 - Live demonstration

Add a simple line:

**Live demo: Project -> Team -> Tasks -> Status -> Reports -> Restart**

Timing: 4 to 5 minutes.

## Slide 13 - Challenges and solutions

Include:

- Keeping the UI and domain separate
- Preventing invalid team assignments
- Handling persistence failure safely
- Importing older data
- Updating JavaFX controls on the correct thread

Timing: 1 minute.

## Slide 14 - Project complexity and learning

Include:

- Learned Java concepts used in a complete application
- Investigated GUI and testing technologies
- Built a maintainable and testable architecture
- Completed a real end-to-end workflow

Timing: 45 seconds.

## Slide 15 - Conclusion

Include:

- Problem solved
- OOP applied
- GUI and persistence delivered
- Testing and reporting included
- GitHub link

Timing: 30 seconds.

---

# 14. Live-demo preparation

## Demo data to prepare

Use simple names and IDs:

- Project: `CS2010 Presentation`
- Project ID: `CS-2010`
- Team: `Alpha`
- Students:
  - `S-101` - Amina
  - `S-102` - Ben
- Tasks:
  - `T-101` - Create presentation outline
  - `T-102` - Review project code
  - `T-103` - Prepare demo

Suggested statuses:

- High task completed
- Low task completed
- Medium task in progress

Example result:

- Two of three tasks completed = 66.7%.
- If High and Low completed, weighted share:
  - High weight = 3
  - Low weight = 1
  - Total = 4
  - High assignee = 75%
  - Low assignee = 25%

Choose deadlines based on the actual presentation date.

## Demo sequence

The demonstrator should follow this exact sequence:

### 1. Open Overview

Say:

> This is the overview dashboard. It summarizes projects, tasks, upcoming work, and overdue work.

### 2. Open Projects

- Create a new project.
- Enter a title and optional deadline.
- Select the new project in the active-project picker.

Say:

> Projects are the central container for team and task data.

### 3. Open Team

- Create a team.
- Add two students.
- Explain that each task can only be assigned to a member of this team.

### 4. Open Tasks

- Create a High task and assign it to Amina.
- Create a Low task and assign it to Ben.
- Create a Medium task.
- Change High and Low to Completed.
- Leave Medium in progress.

Say:

> The status and priority fields are enums, so invalid values cannot be selected in the normal workflow.

### 5. Open Deadlines

- Open the upcoming tab.
- Open the overdue tab if there is suitable sample data.

Say:

> Upcoming is today through seven days ahead. Completed tasks are excluded.

### 6. Open Reports

- Explain the 66.7% completion value.
- Explain the weighted contributions:
  - Amina 75%
  - Ben 25%

Say:

> Contribution does not simply count tasks. It gives priority weight to completed work.

### 7. Restart the app

Close and reopen the application.

Say:

> We will verify persistence. The project, team, tasks, status, and deadlines should still be present.

## Demo timing

- Overview: 20 seconds
- Projects: 45 seconds
- Team: 45 seconds
- Tasks: 1 minute 30 seconds
- Deadlines: 30 seconds
- Reports: 1 minute
- Restart: 30 seconds

Total: approximately 5 minutes.

---

# 15. 15-minute timing plan

Use this schedule:

| Time | Speaker | Activity |
|---|---|---|
| 0:00-0:30 | Person 1 | Title and project summary |
| 0:30-1:15 | Person 1 | Problem and solution |
| 1:15-2:15 | Person 1 | Features and architecture |
| 2:15-3:30 | Person 1 | OOP concepts |
| 3:30-8:30 | Person 2 | Live demo |
| 8:30-9:30 | Person 4 | Reports and deadline logic |
| 9:30-10:30 | Person 5 | Persistence, testing, and tools |
| 10:30-11:30 | Person 3 | OOP examples from code |
| 11:30-12:15 | Person 1 | Challenges and conclusion |
| 12:15-15:00 | Members 3, 4, 5 | Q&A |

Leave at least one minute of buffer for technical delay.

---

# 16. Important OOP talking points

These are the points the team should memorize.

## Inheritance

- `Student` is a subclass of abstract `User`.
- `Student` inherits `id` and `name`.
- `User.getRole()` is implemented by `Student`.

## Encapsulation

- Most fields are private.
- Objects provide public methods to read or change state.
- Constructors validate incoming values.

## Polymorphism

- `ProjectRepository` can refer to different implementations.
- `WorkspaceView.RefreshablePage` is implemented by six screen classes.
- UI operations are submitted through a common method.

## Abstraction

- `ProjectRepository` separates storage details from business logic.
- `ProjectManager` separates operations from screen implementation.

## Composition

- Project has tasks.
- Project has a team.
- Team has students.
- A task references a student.

## Interfaces

- `ProjectRepository` is the clearest interface example.
- Java callback interfaces and lambda types also support flexibility.

## Enums

- Enums restrict priority and status values.
- They avoid invalid free-text states.

## Exceptions

- Validation exceptions provide direct error messages.
- Persistence exceptions identify file failures.
- The UI converts failures into dialogs.

## Collections

- `ArrayList` stores teams and tasks.
- `EnumMap` counts task statuses.
- `HashSet` detects duplicate project IDs in loaded files.
- Streams filter and calculate data.

---

# 17. Likely instructor questions and answers

The answers should be spoken naturally rather than read exactly.

## "What problem does this project solve?"

**Answer:**

It organizes academic projects by storing project details, project teams, student members, assigned tasks, deadlines, priorities, statuses, and reports in one application. It helps students see upcoming work, overdue work, project progress, and weighted individual contribution.

## "Why did you choose an object-oriented design?"

**Answer:**

Each real-world concept has a clear class. `Project`, `Team`, `Student`, `Task`, and `Deadline` model domain objects. `ProjectManager` coordinates operations, and `ProjectRepository` separates persistence. This makes the application easier to maintain and test.

## "What are the main classes?"

**Answer:**

The main model classes are `User`, `Student`, `Project`, `Team`, `Task`, `Deadline`, `TaskPriority`, and `TaskStatus`. `ProjectManager` coordinates the domain operations, `TextFileProjectRepository` handles storage, and `WorkspaceView` organizes the JavaFX interface.

## "Where is inheritance used?"

**Answer:**

`Student` inherits from abstract `User`. `User` provides common ID and name behavior and declares `getRole()`. `Student` implements `getRole()` and returns "Student."

## "What is polymorphism in this project?"

**Answer:**

`ProjectManager` works with the `ProjectRepository` interface. The concrete storage implementation can be `TextFileProjectRepository`, or tests can use an in-memory repository. Also, JavaFX screen classes implement the `WorkspaceView.RefreshablePage` interface with `view()` and `refresh()`.

## "Why is `User` abstract?"

**Answer:**

It represents shared user identity but does not represent a complete specific user role. It requires subclasses to implement `getRole()`. It also prevents the application from creating a generic `User` object that has no specific role.

## "What does encapsulation mean here?"

**Answer:**

Important fields are private. Constructors and methods validate changes. For example, a `Task` cannot normally be created with a blank title or no deadline, and a team prevents duplicate member IDs.

## "What is the difference between an abstract class and an interface?"

**Answer:**

An abstract class can provide fields and implemented methods. `User` provides ID and name behavior and abstract role behavior.

An interface primarily declares a contract. `ProjectRepository` declares load and save operations without specifying the storage implementation.

## "Why did you use interfaces?"

**Answer:**

We separated business logic from the storage mechanism. `ProjectManager` depends on the `ProjectRepository` contract rather than a fixed text-file implementation. This makes testing and future database integration easier.

## "Why did you use enums?"

**Answer:**

`TaskPriority` and `TaskStatus` have fixed valid values. Enums provide type safety and prevent invalid strings such as misspelled status names.

## "What is a constructor?"

**Answer:**

A constructor initializes an object. It receives initial values and validates required state. For example, `new Task(...)` validates the ID, title, assignee requirements, deadline, priority, and status.

## "What is dynamic dispatch?"

**Answer:**

Dynamic dispatch means the JVM chooses the subclass implementation at runtime. A `Student` object overrides `User.getRole()`, so calling `getRole()` on the student resolves to "Student."

## "Why is `equals` implemented in `User` and `Project`?"

**Answer:**

Identity is used rather than comparing every field. `User` equality uses the user ID, and `Project` equality uses the project ID. This makes duplicate and lookup logic consistent.

## "Why are lists unmodifiable?"

**Answer:**

`Collections.unmodifiableList(...)` prevents external code from directly changing a team's member list or a project's task list. Objects add or remove values through controlled methods.

## "How does the system prevent invalid task assignment?"

**Answer:**

When creating or editing a task, `ProjectManager` looks for the assignee ID in the project's team. If the ID is not a team member, the task is rejected.

The UI also only offers team members in the assignee combo box.

## "Can a student be removed if they have assigned tasks?"

**Answer:**

No. The system checks whether the project contains a task assigned to that student. It asks the user to reassign or delete the task first.

## "What happens if saving fails?"

**Answer:**

The domain operation is rolled back. For example, if creating a task fails during persistence, `ProjectManager` removes the new task from the in-memory project. The custom persistence exception informs the UI.

## "How is data saved?"

**Answer:**

`TextFileProjectRepository` writes a UTF-8 TSV file. Values are Base64 encoded so text can safely contain tabs or special characters. The save uses a temporary file and moves it into place.

## "Where is the data file?"

**Answer:**

It is in:

```text
%USERPROFILE%\ .student-project-manager\projects.tsv
```

This means each Windows user's local profile contains the saved project data.

## "What happens if an older data file is loaded?"

**Answer:**

The repository detects legacy rows and imports them. Older tasks are restored as unassigned, medium priority, and not started. The UI requires users to assign a team member before changing their status.

## "How are deadline calculations made?"

**Answer:**

The system uses `LocalDate` and `ChronoUnit.DAYS.between(...)`.

- Overdue: deadline is before today.
- Upcoming: deadline is today through seven days ahead.
- Completed tasks are excluded.

## "How does project progress work?"

**Answer:**

The system divides the number of completed tasks by the total number of tasks and multiplies by 100.

If a project has no tasks, the result is unavailable.

## "How does individual contribution work?"

**Answer:**

Low, Medium, and High priorities carry weights of 1, 2, and 3. The student's completed weight is divided by the total completed priority weight for the project.

For example, a completed High task and a completed Low task produce 75% and 25%.

## "Why use priority-weighted contribution rather than task count?"

**Answer:**

Task count treats every task equally. Weighted contribution recognizes that some tasks have greater priority than others.

## "What is `Optional`?"

**Answer:**

`Optional` expresses that a value may or may not exist. We use it for missing task assignees, project lookup, task lookup, and unavailable percentages. It avoids direct `null` use in those calculations.

## "Where are collections used?"

**Answer:**

`ArrayList` stores members and tasks. `EnumMap` counts task statuses. `HashSet` detects duplicate project IDs while loading. Streams filter and sort tasks and projects.

## "Where is sorting used?"

**Answer:**

Projects are sorted by title. Tasks are sorted by deadline and then title. Reports can sort contributions by student name.

## "Where is searching used?"

**Answer:**

The system searches projects and tasks by ID and students by ID. It also filters tasks for deadline and report calculations.

## "Did you use generics?"

**Answer:**

Yes. Collections use generic types such as `List<Project>`, `List<Task>`, and `Map<TaskStatus, Integer>`. The UI also uses generic methods and JavaFX table columns.

## "Did you use lambda expressions?"

**Answer:**

Yes. Streams and callbacks use lambda expressions extensively. For example, task filtering and UI success callbacks use lambda syntax.

## "Why not use a database?"

**Answer:**

The project requirements and proposal did not require multi-user or remote access. Local TSV storage is simpler and fully persistent. The repository interface means a database implementation could be added later without changing `ProjectManager`.

## "What is Maven?"

**Answer:**

Maven manages dependencies and build tasks. It compiles the project, runs JUnit tests, manages JavaFX and JavaFX plugin dependencies, and launches the application.

## "What is JavaFX?"

**Answer:**

JavaFX is the GUI library used to build the desktop interface. It provides controls such as tables, buttons, dialogs, combo boxes, date pickers, tabs, and progress bars.

## "Why did you use JUnit?"

**Answer:**

JUnit provides repeatable automated tests for domain calculations and persistence. It catches logic regressions instead of relying only on manual testing.

## "How many tests pass?"

**Answer:**

The documented latest result contains 10 tests with 0 failures, 0 errors, and 0 skipped.

## "What does `ProjectTaskQueue` do?"

**Answer:**

It serializes local operations onto a background thread and sends UI updates back through `Platform.runLater(...)`. This avoids performing file and domain operations directly on the JavaFX application thread.

## "Can the application run offline?"

**Answer:**

Yes. It uses local files and no authentication or network service.

## "What is the difference between model, service, UI, and app packages?"

**Answer:**

- `model` contains domain objects.
- `services` coordinates business operations and persistence.
- `ui` contains JavaFX screens.
- `app` starts the application and contains the console interface.

## "What is the console application for?"

**Answer:**

The console application is an alternate interface that uses the same `ProjectManager`. It preserves the original console workflow and demonstrates that the domain and service layers are reusable.

## "What happens when no project is selected?"

**Answer:**

Project-specific screens show an empty state and instruct the user to select a project. Task, team, and report operations are disabled or refreshed accordingly.

## "How does the UI stay synchronized?"

**Answer:**

The active-project property in `WorkspaceView` triggers page refreshes when the project changes. Each screen submits a snapshot operation and replaces its table or report values after the result arrives.

## "What is a snapshot?"

**Answer:**

A snapshot is a simple immutable record containing only the data needed by a UI page. This prevents the GUI from reaching deeply into many mutable domain objects.

## "What is an aggregate object?"

**Answer:**

A project aggregates tasks and may contain a team. The team aggregates students. The project manager aggregates all projects.

## "What is composition?"

**Answer:**

Composition means an object is made of or strongly owns other objects. In this project, a project contains a task list and a team, and a team contains members.

## "What are access modifiers?"

**Answer:**

Public, private, protected, and package-private modifiers control visibility.

- `private` hides implementation fields.
- `protected` allows inherited access in `User`.
- `public` exposes required APIs.
- Package-private classes limit UI support to the UI package.

## "What is the `final` keyword?"

**Answer:**

It can prevent inheritance or reassignment.

- `Student` is final.
- `User` fields are final.
- `Task` fields are final.
- `Deadline` is final.

It helps preserve identity and reduce accidental change.

## "Can this application be extended?"

**Answer:**

Yes. The repository interface could be implemented with a database. New report classes could be added. A new UI screen could implement `RefreshablePage`. Authentication could be added without changing the model classes significantly.

## "What is the biggest challenge?"

**Answer:**

Keeping domain rules, persistence, and GUI behavior consistent while also preserving rollback and legacy import support. The layered design and JUnit tests helped manage that complexity.

## "How did testing help?"

**Answer:**

Tests identified boundary and rollback conditions that manual demo steps might miss, such as seven versus eight days, completed tasks excluded from deadlines, missing team assignments, damaged files, and save failures.

## "What did you learn outside the syllabus?"

**Answer:**

We learned JavaFX controls and layouts, CSS styling, Maven dependencies and plugins, JUnit tests, streams and lambda expressions, file I/O, background executors, and local persistence patterns.

## "Why is this project complete?"

**Answer:**

It includes project, team, task, deadline, and report workflows; validation and persistence; a GUI and console interface; legacy data support; automated tests; and documented architecture.

---

# 18. Difficult questions and safe answers

If the instructor asks about limitations or features not implemented, do not claim more than the code provides.

## "Does it support authentication?"

**Answer:**

No. It is a local desktop application with no network service or authentication. The project scope is project and task management.

## "Does it support multiple users?"

**Answer:**

It supports multiple students as team members inside projects. It does not provide separate user accounts or simultaneous remote collaboration.

## "Does it use a database?"

**Answer:**

No. It uses a local UTF-8 TSV text file. The repository interface would allow a database implementation later.

## "Does it use recursion?"

**Answer:**

No central recursion algorithm is used. The project focuses on collections, sorting, searching, object relationships, persistence, and reports.

## "Does it use command-line arguments?"

**Answer:**

The application `main` method calls JavaFX `launch(...)` but does not use custom command-line arguments.

## "Does it use arrays?"

**Answer:**

It receives arrays internally in Java APIs and splits TSV fields with `String.split(...)`, but the main system uses `ArrayList`, `List`, and other collections.

## "Is task assignment truly immutable?"

**Answer:**

A task is not modified in place for normal updates. `withDetails(...)` creates a replacement task and `Project.replaceTask(...)` swaps it into the project.

## "What if two project IDs are duplicated in the file?"

**Answer:**

The loader uses a `HashSet<String>` to reject duplicate project IDs in the data file and throws a persistence exception.

## "What if the saved file is damaged?"

**Answer:**

The repository catches parsing and I/O issues and throws `ProjectPersistenceException`, and the startup UI displays an error with a retry option.

## "What if the task assignee is removed?"

**Answer:**

The system prevents removal while assigned tasks exist. Legacy tasks may be unassigned, and new task rules require assignment.

## "Can project deadlines be blank?"

**Answer:**

Yes. Project deadlines are optional.

## "Can task deadlines be blank?"

**Answer:**

No. The normal task model requires a deadline.

## "Can project completion be unavailable?"

**Answer:**

Yes. If a project has no tasks, the completion percentage is not available.

## "Can contribution be unavailable?"

**Answer:**

Yes. If no completed work exists, the weighted contribution percentage is unavailable.

---

# 19. Presentation Q&A role cards

Print or copy these into a short personal note.

## Person 3 - OOP card

Be ready to explain:

- `Student extends User`
- `User` abstract method
- `private` fields
- `ProjectRepository` interface
- `TaskPriority` and `TaskStatus` enums
- `ProjectManager` and `TextFileProjectRepository`
- Composition in `Project`, `Team`, and `Task`

## Person 4 - Logic card

Be ready to explain:

- Completion formula
- Priority weights
- Contribution formula
- Upcoming and overdue rules
- Sorting and filtering
- Legacy data behavior

## Person 5 - Tools card

Be ready to explain:

- JavaFX controls
- Maven build
- JUnit tests
- TSV persistence
- exceptions
- background thread queue
- GitHub submission

---

# 20. Final submission checklist

The final project is due Friday, January 1, 11:59 PM through Moodle.

Before submission:

- Include the complete source code.
- Include code documentation.
- Include the GitHub link.
- Verify the README instructions.
- Run `mvn verify`.
- Run `mvn javafx:run`.
- Make sure the demo data is not necessary for normal startup.
- Confirm old legacy data can still load.
- Keep comments added after the presentation.
- Incorporate the instructor's comments in the final code.
- Check that no personal or credential data is in the repository.
- Review the GitHub repository from the public URL.

Submission item checklist:

- ZIP or Moodle source code submission
- Documentation
- UML diagram
- Test results
- GitHub link
- Final updated code

---

# 21. Final reminder for the team

Do not focus only on code syntax.

For the rubric, clearly connect the project to:

1. **Completeness and complexity**
2. **Appropriate OOP classes**
3. **Java constructs from the course**
4. **Extra technologies investigated**
5. **Equally strong live demo**
6. **Clear presentation and Q&A**

The strongest presentation phrase is:

> We used Java classes to model real-world objects, inheritance and polymorphism to reuse behavior, interfaces to separate storage from business logic, and JavaFX to provide a complete GUI. JUnit verifies the calculations and persistence, and Maven manages the build.
