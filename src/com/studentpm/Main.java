
package com.studentpm;

import com.studentpm.model.Project;
import com.studentpm.model.Team;
import com.studentpm.services.ProjectCatalog;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Optional;
import java.util.Scanner;

public class Main {

    private static final Scanner input = new Scanner(System.in);
    private static final ProjectCatalog projectCatalog =
            new ProjectCatalog();

    public static void main(String[] args) {

        int choice;

        do {
            displayMainMenu();

            choice = readInt("Enter your choice: ");

            switch (choice) {

                case 1:
                    projectMenu();
                    break;

                case 2:
                    System.out.println(
                        "Team Management is not connected yet."
                    );
                    break;

                case 3:
                    System.out.println(
                        "Task Management is not connected yet."
                    );
                    break;

                case 4:
                    System.out.println(
                        "Deadline Management is not connected yet."
                    );
                    break;

                case 5:
                    System.out.println(
                        "Progress Tracking is not connected yet."
                    );
                    break;

                case 6:
                    System.out.println(
                        "Progress Reporting is not connected yet."
                    );
                    break;

                case 0:
                    System.out.println(
                        "Thank you for using SPMS!"
                    );
                    break;

                default:
                    System.out.println(
                        "Invalid choice. Please try again."
                    );
            }

        } while (choice != 0);

        // Do not close System.in here.
    }

    // Display Main Menu
    private static void displayMainMenu() {

        System.out.println("\n====================================");
        System.out.println("  STUDENT PROJECT MANAGEMENT SYSTEM");
        System.out.println("====================================");
        System.out.println("1. Project Management");
        System.out.println("2. Team Management");
        System.out.println("3. Task Management");
        System.out.println("4. Deadline Management");
        System.out.println("5. Progress Tracking");
        System.out.println("6. Progress Reporting");
        System.out.println("0. Exit");
        System.out.println("------------------------------------");
    }

    // Project Management Menu
    private static void projectMenu() {

        int choice;

        do {
            System.out.println(
                "\n========== PROJECT MANAGEMENT =========="
            );

            System.out.println("1. Create Project");
            System.out.println("2. Display All Projects");
            System.out.println("3. Search Project");
            System.out.println("4. Update Project");
            System.out.println("5. Delete Project");
            System.out.println("0. Back to Main Menu");

            choice = readInt("Enter your choice: ");

            switch (choice) {

                case 1:
                    createProject();
                    break;

                case 2:
                    displayProjects();
                    break;

                case 3:
                    searchProject();
                    break;

                case 4:
                    updateProject();
                    break;

                case 5:
                    deleteProject();
                    break;

                case 0:
                    System.out.println(
                        "Returning to main menu..."
                    );
                    break;

                default:
                    System.out.println("Invalid choice.");
            }

        } while (choice != 0);
    }

    // Create Project
    private static void createProject() {

        try {
            System.out.println("\n--- Create New Project ---");

            System.out.print("Enter Project ID: ");
            String id = input.nextLine().trim();

            System.out.print("Enter Project Title: ");
            String title = input.nextLine().trim();

            System.out.print("Enter Project Description: ");
            String description = input.nextLine().trim();

            System.out.print("Enter Team Name: ");
            String teamName = input.nextLine().trim();

            Team team = new Team(teamName);

            System.out.print(
                "Enter Project Deadline (YYYY-MM-DD): "
            );

            LocalDate deadline =
                    LocalDate.parse(input.nextLine().trim());

            // Validate project deadline
            if (deadline.isBefore(LocalDate.now())) {
                System.out.println(
                    "Project deadline cannot be in the past."
                );
                return;
            }

            Project project = projectCatalog.create(
                id,
                title,
                description,
                team,
                deadline
            );

            System.out.println(
                "Project created successfully!"
            );

            System.out.println(project);

        } catch (IllegalArgumentException |
                 DateTimeParseException e) {

            System.out.println("Error: " + e.getMessage());
        }
    }

    // Display All Projects
    private static void displayProjects() {

        System.out.println("\n--- All Projects ---");

        var projects = projectCatalog.listAll();

        if (projects.isEmpty()) {
            System.out.println("No projects available.");
            return;
        }

        for (Project project : projects) {

            System.out.println("----------------------------");
            System.out.println(
                "Project ID: " + project.getId()
            );
            System.out.println(
                "Title: " + project.getTitle()
            );
            System.out.println(
                "Description: " + project.getDescription()
            );
            System.out.println(
                "Team: " + project.getTeam().getName()
            );
            System.out.println(
                "Deadline: " + project.getDeadline()
            );
        }
    }

    // Search Project
    private static void searchProject() {

        System.out.print(
            "Enter project ID or search keyword: "
        );

        String query = input.nextLine().trim();

        var results = projectCatalog.search(query);

        if (results.isEmpty()) {

            System.out.println(
                "No matching projects found."
            );

        } else {

            System.out.println("\n--- Search Results ---");

            for (Project project : results) {
                System.out.println("----------------------------");
                System.out.println(project);
            }
        }
    }

    // Update Project
    private static void updateProject() {

        try {
            System.out.print(
                "Enter Project ID to update: "
            );

            String id = input.nextLine().trim();

            Optional<Project> existing =
                    projectCatalog.findById(id);

            if (existing.isEmpty()) {
                System.out.println("Project not found.");
                return;
            }

            Project project = existing.get();

            System.out.print("Enter New Title: ");
            String title = input.nextLine().trim();

            System.out.print("Enter New Description: ");
            String description = input.nextLine().trim();

            System.out.print(
                "Enter New Deadline (YYYY-MM-DD): "
            );

            LocalDate deadline =
                    LocalDate.parse(input.nextLine().trim());

            // Validate updated deadline
            if (deadline.isBefore(LocalDate.now())) {
                System.out.println(
                    "Project deadline cannot be in the past."
                );
                return;
            }

            projectCatalog.update(
                id,
                title,
                description,
                project.getTeam(),
                deadline
            );

            System.out.println(
                "Project updated successfully!"
            );

        } catch (IllegalArgumentException |
                 DateTimeParseException e) {

            System.out.println("Error: " + e.getMessage());
        }
    }

    // Delete Project
    private static void deleteProject() {

        System.out.print(
            "Enter Project ID to delete: "
        );

        String id = input.nextLine().trim();

        if (projectCatalog.delete(id)) {

            System.out.println(
                "Project deleted successfully!"
            );

        } else {

            System.out.println("Project not found.");
        }
    }

    // Read Integer Safely
    private static int readInt(String message) {

        while (true) {

            System.out.print(message);

            try {
                return Integer.parseInt(
                    input.nextLine().trim()
                );

            } catch (NumberFormatException e) {

                System.out.println(
                    "Please enter a valid number."
                );
            }
        }
    }
}
