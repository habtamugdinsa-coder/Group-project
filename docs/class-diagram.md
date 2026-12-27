# UML class diagram

```mermaid
classDiagram
    class User {
        <<abstract>>
        -String id
        -String name
        +getRole() String
    }
    class Student {
        +getRole() String
    }
    User <|-- Student

    class Team {
        -String name
        -List~Student~ members
        +addMember(Student)
        +removeMember(String)
        +findMember(String) Optional
    }
    Team "1" o-- "0..*" Student : members

    class Project {
        -String id
        -String title
        -String description
        -Deadline deadline
        -Team team
        -List~Task~ tasks
    }
    Project "1" o-- "0..1" Team : team
    Project "1" *-- "0..*" Task : tasks
    Project --> Deadline : project deadline

    class Task {
        -String id
        -String title
        -Deadline deadline
        -TaskPriority priority
        -TaskStatus status
    }
    Task --> Student : assignee
    Task *-- Deadline
    Task --> TaskPriority
    Task --> TaskStatus

    class Deadline {
        -LocalDate date
        +isUpcoming(LocalDate) boolean
        +isOverdue(LocalDate) boolean
    }
    class TaskPriority {
        <<enumeration>>
        LOW
        MEDIUM
        HIGH
    }
    class TaskStatus {
        <<enumeration>>
        NOT_STARTED
        IN_PROGRESS
        COMPLETED
    }

    class ProjectManager {
        -List~Project~ projects
        -ProjectRepository repository
        +createProject(...)
        +createTask(...)
        +progressReport(String) ProgressReport
        +contributionReports(String) List
    }
    ProjectManager --> Project
    ProjectManager --> ProjectRepository

    class ProjectRepository {
        <<interface>>
        +load() List~Project~
        +save(List~Project~)
    }
    class TextFileProjectRepository {
        -Path file
    }
    ProjectRepository <|.. TextFileProjectRepository

    class ProgressReport
    class IndividualContributionReport
    ProjectManager ..> ProgressReport : generates
    ProjectManager ..> IndividualContributionReport : generates

    class StudentProjectManagerApp {
        +start(Stage)
    }
    class WorkspaceView {
        -StringProperty selectedProjectId
        +refreshProjectChoices()
    }
    class ProjectTaskQueue {
        -ExecutorService executor
        -ProjectManager manager
        +initialize(...)
        +submit(...)
    }
    class DashboardView
    class ProjectsView
    class TeamView
    class TasksView
    class DeadlinesView
    class ReportsView
    StudentProjectManagerApp --> WorkspaceView
    WorkspaceView *-- DashboardView
    WorkspaceView *-- ProjectsView
    WorkspaceView *-- TeamView
    WorkspaceView *-- TasksView
    WorkspaceView *-- DeadlinesView
    WorkspaceView *-- ReportsView
    WorkspaceView --> ProjectTaskQueue
    ProjectTaskQueue --> ProjectManager : serialized background operations

    class ConsoleApplication
    ConsoleApplication --> ProjectManager : console interface retained for tests
```

Legacy tasks imported from older files may have no assignee. New task creation and editing require an assignee from the project's team.
