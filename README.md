# Student Project Management System (Group 6)

A Java console application for managing student academic projects, teams, tasks, deadlines, progress tracking, reporting, and local file storage.

## Project Structure

- `src/com/studentpm/Main.java` — CLI entry point and menus (Projects, Teams, Tasks, Deadlines, Progress Tracking, Progress Reporting)
- `src/com/studentpm/model/` — Domain models (`User`, `Student`, `Team`, `Project`, `Task`, `Deadline`, `TaskPriority`, `TaskStatus`)
- `src/com/studentpm/service/` — Core services (`ProjectCatalog`, `TaskManager`, `ProgressReport`)
- `src/com/studentpm/storage/` — Plain-text persistence (`FileStorage`, stores files in `data/`)
- `src/com/studentpm/ui/` — Shared console input helpers (`Console`)
- `frontend/` — Standalone static HTML/CSS/JS task-list starter (not connected to the Java backend)

## Compile & Run

From the repository root:

```powershell
javac -d out (Get-ChildItem -Recurse src -Filter *.java | ForEach-Object FullName)
java -cp out com.studentpm.Main
```

Or on bash/Linux/macOS:

```bash
javac -d out $(find src -name '*.java')
java -cp out com.studentpm.Main
```
