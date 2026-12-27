# Student Project Management System

A Java console application for managing academic projects, teams, students, assigned tasks, deadlines, priorities, and progress reports. The application uses Java standard-library APIs at runtime; JUnit is used only for tests.

## Requirements

- Java 21 or newer
- Maven 3.9 or newer to build and run tests

## Build, test, and run

From the project directory:

```powershell
mvn verify
java -cp target/classes com.studentpm.app.StudentProjectManagerApp
```

The application saves its UTF-8 text data automatically to:

```text
%USERPROFILE%\.student-project-manager\projects.tsv
```

Projects and their teams, students, tasks, assignments, deadlines, priorities, and statuses are loaded when the application starts. Existing project files from earlier versions are imported; older tasks without recorded assignees are marked unassigned until assigned through the console.

## Task and report rules

- Task statuses are **Not Started**, **In Progress**, and **Completed**.
- Priorities are Low (weight 1), Medium (weight 2), and High (weight 3).
- A task is upcoming when its deadline is today through seven days from today, inclusive. A task is overdue when its deadline is before today. Completed tasks are excluded from both lists.
- Project progress is completed tasks divided by all project tasks. It is reported as “Not available yet” when a project has no tasks.
- Individual contribution is the student's completed task-priority weight divided by the total priority weight of all completed project tasks. It is reported as “Not available yet” until at least one task is completed.

## Deliverables

- [UML class diagram](docs/class-diagram.md)
- [Demo script](docs/demo-script.md)
- [Test cases and results](docs/test-results.md)
