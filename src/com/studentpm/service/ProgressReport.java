package com.studentpm.service;

import com.studentpm.model.Project;
import com.studentpm.model.Task;
import com.studentpm.model.Student;
import com.studentpm.model.TaskStatus;

import java.util.List;

public class ProgressReport {

    // Project completion report
    public void generateProjectReport(Project project) {

        List<Task> tasks = project.getTasks();

        int totalTasks = tasks.size();
        int completed = 0;
        int inProgress = 0;
        int pending = 0;

        for (Task task : tasks) {

            if (task.getStatus() == TaskStatus.COMPLETED) {
                completed++;
            }
            else if (task.getStatus() == TaskStatus.IN_PROGRESS) {
                inProgress++;
            }
            else if (task.getStatus() == TaskStatus.PENDING) {
                pending++;
            }
        }

        double completionPercentage = 0;

        if (totalTasks > 0) {
            completionPercentage =
                    (double) completed / totalTasks * 100;
        }

        System.out.println("\n================================");
        System.out.println("      PROJECT PROGRESS REPORT");
        System.out.println("================================");

        System.out.println("Project: " + project.getProjectName());
        System.out.println("Total Tasks: " + totalTasks);
        System.out.println("Completed: " + completed);
        System.out.println("In Progress: " + inProgress);
        System.out.println("Pending: " + pending);

        System.out.printf("Completion: %.2f%%\n",
                completionPercentage);

        System.out.println("================================\n");
    }


    // Individual student contribution report
    public void generateStudentReport(
            Student student, List<Task> tasks) {

        int assigned = 0;
        int completed = 0;
        int inProgress = 0;
        int pending = 0;

        for (Task task : tasks) {

            if (task.getAssignedStudent() != null &&
                task.getAssignedStudent().getUserId()
                        .equals(student.getUserId())) {

                assigned++;

                if (task.getStatus() == TaskStatus.COMPLETED) {
                    completed++;
                }
                else if (task.getStatus() == TaskStatus.IN_PROGRESS) {
                    inProgress++;
                }
                else if (task.getStatus() == TaskStatus.PENDING) {
                    pending++;
                }
            }
        }

        double completionPercentage = 0;

        if (assigned > 0) {
            completionPercentage =
                    (double) completed / assigned * 100;
        }

        System.out.println("\n================================");
        System.out.println(" INDIVIDUAL CONTRIBUTION REPORT");
        System.out.println("================================");

        System.out.println("Student: " + student.getName());
        System.out.println("Assigned Tasks: " + assigned);
        System.out.println("Completed: " + completed);
        System.out.println("In Progress: " + inProgress);
        System.out.println("Pending: " + pending);

        System.out.printf("Completion: %.2f%%\n",
                completionPercentage);

        System.out.println("================================\n");
    }
}