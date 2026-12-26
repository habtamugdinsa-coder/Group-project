# Group-project
A Java project-management application for creating academic projects and organizing teams.

## Build and test

The project uses Java 21+ and Maven. Install Java 21 or newer and Maven 3.9+, then run:

```powershell
mvn test
```

Project data is saved automatically to:
`%USERPROFILE%\.student-project-manager\projects.tsv`

Saved projects and teams are loaded when a `ProjectCatalog` is created. This repository currently contains the project models and catalog services, without a desktop user interface.
