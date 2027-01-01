# Student Project Management System

A JavaFX desktop application for organizing academic projects, teams, assigned tasks, deadlines, and progress reports. Project data is stored locally in a UTF-8 text file; there is no database or network service. A sign-in home page protects access to the app; all accounts on one computer share the same project data.

## Requirements

- Java 25 (latest LTS) or newer
- Maven 3.9 or newer

In PowerShell, confirm `java -version` and `mvn -version` work before building. If either command is not recognized, install the missing tool or add its `bin` directory to `PATH`, then open a new terminal.

## Build, test, and launch

From the project directory:

```powershell
mvn verify
mvn javafx:run
```

The application saves data automatically to:

```text
%USERPROFILE%\.student-project-manager\projects.tsv
```

Existing project files from earlier versions are imported. Older tasks without recorded assignees appear as unassigned and can be assigned to a team member from the Tasks screen.

## Workflows

- Create, edit, and delete academic projects; project deadlines are optional.
- Create or rename a project team and add or remove students.
- Create, edit, assign, and delete tasks. Task assignees must belong to the project's team.
- Navigate between Overview, Projects, Team, Tasks, Deadlines, and Reports. The active project picker scopes team, task, and report screens.
- Track task priorities and the statuses **Not Started**, **In Progress**, and **Completed**.
- Review upcoming tasks (due today through seven days ahead, inclusive) and overdue tasks. Completed tasks are excluded from both lists.
- View project completion and individual contribution reports. Contribution uses completed priority weights: Low=1, Medium=2, High=3. A report displays “Not available yet” when there is no completed work to measure.

## Project documentation

- [UML class diagram](docs/class-diagram.md)
- [Demo script](docs/demo-script.md)
- [Test cases and results](docs/test-results.md)
