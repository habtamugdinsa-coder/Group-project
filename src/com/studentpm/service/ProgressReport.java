package com.studentpm.service;

import com.studentpm.model.Project;
import com.studentpm.model.Student;
import com.studentpm.model.Task;
import com.studentpm.model.TaskStatus;

import java.util.List;

/** Generates progress summaries and reports for projects and individual students. */
public class ProgressReport {

    public record Stats(int total, int completed, int inProgress, int notStarted, int overdue) {
        public double completionPercentage() {
            return total == 0 ? 0.0 : (double) completed / total * 100.0;
        }
    }

    public Stats calculateProjectStats(List<Task> tasks) {
        int completed = 0;
        int inProgress = 0;
        int notStarted = 0;
        int overdue = 0;

        if (tasks != null) {
            for (Task task : tasks) {
                if (task.getStatus() == TaskStatus.COMPLETED) {
                    completed++;
                } else if (task.getStatus() == TaskStatus.IN_PROGRESS) {
                    inProgress++;
                } else if (task.getStatus() == TaskStatus.NOT_STARTED) {
                    notStarted++;
                }

                if (task.isOverdue()) {
                    overdue++;
                }
            }
        }

        return new Stats(completed + inProgress + notStarted, completed, inProgress, notStarted, overdue);
    }

    public Stats calculateStudentStats(Student student, List<Task> tasks) {
        if (student == null) {
            throw new IllegalArgumentException("Student cannot be null.");
        }

        List<Task> studentTasks = tasks == null
                ? List.of()
                : tasks.stream()
                        .filter(task -> task.getAssignedStudentId() != null
                                && task.getAssignedStudentId().equalsIgnoreCase(student.getId()))
                        .toList();

        return calculateProjectStats(studentTasks);
    }

    /** Prints a completion report for the given project and its tasks. */
    public void generateProjectReport(Project project, List<Task> projectTasks) {
        if (project == null) {
            throw new IllegalArgumentException("Project cannot be null.");
        }

        Stats stats = calculateProjectStats(projectTasks);

        System.out.println("\n================================");
        System.out.println("      PROJECT PROGRESS REPORT");
        System.out.println("================================");
        System.out.println("Project: " + project.getTitle() + " (" + project.getId() + ")");
        System.out.println("Total Tasks: " + stats.total());
        System.out.println("Completed: " + stats.completed());
        System.out.println("In Progress: " + stats.inProgress());
        System.out.println("Not Started: " + stats.notStarted());
        System.out.println("Overdue: " + stats.overdue());
        System.out.printf("Completion: %.2f%%%n", stats.completionPercentage());
        System.out.println("================================\n");
    }

    /** Prints an individual contribution report for the given student across all tasks. */
    public void generateStudentReport(Student student, List<Task> tasks) {
        if (student == null) {
            throw new IllegalArgumentException("Student cannot be null.");
        }

        Stats stats = calculateStudentStats(student, tasks);

        System.out.println("\n================================");
        System.out.println(" INDIVIDUAL CONTRIBUTION REPORT");
        System.out.println("================================");
        System.out.println("Student: " + student.getName() + " (" + student.getId() + ")");
        System.out.println("Assigned Tasks: " + stats.total());
        System.out.println("Completed: " + stats.completed());
        System.out.println("In Progress: " + stats.inProgress());
        System.out.println("Not Started: " + stats.notStarted());
        System.out.println("Overdue: " + stats.overdue());
        System.out.printf("Completion: %.2f%%%n", stats.completionPercentage());
        System.out.println("================================\n");
    }
}
