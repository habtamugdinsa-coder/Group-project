
package com.studentpm.service;

import com.studentpm.model.Task;
import com.studentpm.model.TaskPriority;
import com.studentpm.model.TaskStatus;
import java.util.ArrayList;
import java.util.List;

public class TaskManager {

    private ArrayList<Task> tasks;

    // Constructor
    public TaskManager() {
        tasks = new ArrayList<>();
    }

    // Create a new task
    public void addTask(Task task) {

        if (task == null) {
            throw new IllegalArgumentException(
                "Task cannot be null."
            );
        }

        if (task.getTaskId() == null || task.getTaskId().trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Task ID cannot be empty."
            );
        }

        if (findTaskById(task.getTaskId()) != null) {
            throw new IllegalArgumentException(
                "Task ID already exists."
            );
        }

        tasks.add(task);

        System.out.println("Task added successfully!");
    }

    // Find task by ID
    public Task findTaskById(String taskId) {

        if (taskId == null || taskId.trim().isEmpty()) {
            return null;
        }

        for (Task task : tasks) {

            if (task.getTaskId() != null
                    && task.getTaskId().equalsIgnoreCase(taskId)) {
                return task;
            }
        }

        return null;
    }

    private Task findTaskOrNotify(String taskId) {
        Task task = findTaskById(taskId);
        if (task == null) {
            System.out.println("Task not found!");
        }
        return task;
    }

    // Assign task to student
    public void assignTask(String taskId, String studentId) {

        Task task = findTaskOrNotify(taskId);
        if (task == null) {
            return;
        }

        task.assignToStudent(studentId);

        System.out.println("Task assigned successfully!");
    }

    // Update task status
    public void updateTaskStatus(
            String taskId, TaskStatus status) {

        Task task = findTaskOrNotify(taskId);
        if (task == null) {
            return;
        }

        task.setStatus(status);

        System.out.println("Task status updated!");
    }

    // Update task priority
    public void updateTaskPriority(
            String taskId, TaskPriority priority) {

        Task task = findTaskOrNotify(taskId);
        if (task == null) {
            return;
        }

        task.setPriority(priority);

        System.out.println("Task priority updated!");
    }

    // Display all tasks
    public void displayAllTasks() {

        if (tasks.isEmpty()) {
            System.out.println("No tasks available.");
            return;
        }

        for (Task task : tasks) {
            System.out.println("----------------------");
            System.out.println(task);
        }
    }

    // Display tasks assigned to a student
    public void displayStudentTasks(String studentId) {

        if (studentId == null || studentId.trim().isEmpty()) {
            System.out.println("No tasks found for this student.");
            return;
        }

        boolean found = false;

        for (Task task : tasks) {

            if (task.getAssignedStudentId() != null
                    && task.getAssignedStudentId().equalsIgnoreCase(studentId)) {

                System.out.println("----------------------");
                System.out.println(task);
                found = true;
            }
        }

        if (!found) {
            System.out.println("No tasks found for this student.");
        }
    }

    // Find overdue tasks
    public List<Task> getOverdueTasks() {

        ArrayList<Task> overdueTasks = new ArrayList<>();

        for (Task task : tasks) {

            if (task.isOverdue()) {
                overdueTasks.add(task);
            }
        }

        return overdueTasks;
    }

    // Display overdue tasks
    public void displayOverdueTasks() {

        List<Task> overdueTasks = getOverdueTasks();

        if (overdueTasks.isEmpty()) {
            System.out.println("No overdue tasks!");
            return;
        }

        System.out.println("OVERDUE TASKS:");

        for (Task task : overdueTasks) {
            System.out.println("----------------------");
            System.out.println(task);
        }
    }

    // Get all tasks
    public List<Task> getAllTasks() {
        return new ArrayList<>(tasks);
    }
}
