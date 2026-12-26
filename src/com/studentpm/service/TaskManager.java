
package com.studentpm.service;

import com.studentpm.model.Deadline;
import com.studentpm.model.Task;
import com.studentpm.model.TaskPriority;
import com.studentpm.model.TaskStatus;
import java.util.ArrayList;
import java.util.Comparator;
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

    // Add a validated task without console output (e.g., when loading from storage)
    public void loadTask(Task task) {
        if (task == null) {
            throw new IllegalArgumentException("Task cannot be null.");
        }
        if (task.getTaskId() == null || task.getTaskId().trim().isEmpty()) {
            throw new IllegalArgumentException("Task ID cannot be empty.");
        }
        if (findTaskById(task.getTaskId()) != null) {
            throw new IllegalArgumentException("Task ID already exists.");
        }
        tasks.add(task);
    }

    // Update task details
    public boolean updateTask(
            String taskId,
            String title,
            String description,
            Deadline deadline,
            TaskPriority priority) {

        Task task = findTaskOrNotify(taskId);
        if (task == null) {
            return false;
        }

        task.setTitle(title);
        task.setDescription(description);
        task.setDeadline(deadline);
        task.setPriority(priority);
        return true;
    }

    // Update task deadline
    public boolean updateTaskDeadline(String taskId, Deadline deadline) {
        Task task = findTaskOrNotify(taskId);
        if (task == null) {
            return false;
        }
        task.setDeadline(deadline);
        return true;
    }

    // Delete task by ID
    public boolean deleteTask(String taskId) {
        if (taskId == null || taskId.trim().isEmpty()) {
            return false;
        }
        String target = taskId.trim();
        return tasks.removeIf(task ->
                task.getTaskId() != null && task.getTaskId().equalsIgnoreCase(target));
    }

    // Remove all tasks belonging to a project; returns how many were removed
    public int removeTasksByProject(String projectId) {
        if (projectId == null || projectId.trim().isEmpty()) {
            return 0;
        }
        String target = projectId.trim();
        int before = tasks.size();
        tasks.removeIf(task ->
                task.getProjectId() != null && task.getProjectId().equalsIgnoreCase(target));
        return before - tasks.size();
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
    public boolean assignTask(String taskId, String studentId) {

        Task task = findTaskOrNotify(taskId);
        if (task == null) {
            return false;
        }

        task.assignToStudent(studentId);

        System.out.println("Task assigned successfully!");
        return true;
    }

    // Update task status
    public boolean updateTaskStatus(
            String taskId, TaskStatus status) {

        Task task = findTaskOrNotify(taskId);
        if (task == null) {
            return false;
        }

        task.setStatus(status);

        System.out.println("Task status updated!");
        return true;
    }

    // Update task priority
    public boolean updateTaskPriority(
            String taskId, TaskPriority priority) {

        Task task = findTaskOrNotify(taskId);
        if (task == null) {
            return false;
        }

        task.setPriority(priority);

        System.out.println("Task priority updated!");
        return true;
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

    // Get tasks belonging to a project
    public List<Task> getTasksByProject(String projectId) {
        if (projectId == null || projectId.trim().isEmpty()) {
            return List.of();
        }
        String target = projectId.trim();
        ArrayList<Task> result = new ArrayList<>();
        for (Task task : tasks) {
            if (task.getProjectId() != null && task.getProjectId().equalsIgnoreCase(target)) {
                result.add(task);
            }
        }
        return result;
    }

    // Get tasks assigned to a student
    public List<Task> getTasksByStudent(String studentId) {
        if (studentId == null || studentId.trim().isEmpty()) {
            return List.of();
        }
        String target = studentId.trim();
        ArrayList<Task> result = new ArrayList<>();
        for (Task task : tasks) {
            if (task.getAssignedStudentId() != null
                    && task.getAssignedStudentId().equalsIgnoreCase(target)) {
                result.add(task);
            }
        }
        return result;
    }

    // Get tasks due today that are not yet completed
    public List<Task> getDueTodayTasks() {
        ArrayList<Task> dueToday = new ArrayList<>();
        for (Task task : tasks) {
            if (task.getStatus() != TaskStatus.COMPLETED && task.getDeadline().isDueToday()) {
                dueToday.add(task);
            }
        }
        return dueToday;
    }

    // Get all tasks ordered by due date
    public List<Task> getTasksSortedByDeadline() {
        ArrayList<Task> sorted = new ArrayList<>(tasks);
        sorted.sort(Comparator.comparing(task -> task.getDeadline().getDueDate()));
        return sorted;
    }

    // Get all tasks
    public List<Task> getAllTasks() {
        return new ArrayList<>(tasks);
    }
}
