# Group-project
A Java project-management application for creating academic projects and organizing teams.

## Run with JavaFX

The application uses Java 21+ and Maven. Install Java 21 or newer and Maven 3.9+, then run:

```powershell
cd "C:\Users\jituw\OneDrive\Desktop\OOP\Group-project"
mvn javafx:run
```

Run tests with:

```powershell
mvn test
```

Project data is saved automatically to:
`%USERPROFILE%\.student-project-manager\projects.tsv`

Saved projects and teams are loaded when the application starts.
