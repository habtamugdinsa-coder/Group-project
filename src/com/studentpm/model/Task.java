
package com.studentpm.model;

public class Task {

    private String taskId;
    private String title;
    private String description;
    private String projectId;
    private String assignedStudentId;
    private Deadline deadline;
    private TaskStatus status;
    private TaskPriority priority;

    // Constructor
    public Task(String taskId, String title,
                String description, String projectId,
                Deadline deadline, TaskPriority priority) {

        if (taskId == null || taskId.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Task ID cannot be empty."
            );
        }
        if (projectId == null || projectId.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Project ID cannot be empty."
            );
        }

        this.taskId = taskId.trim();
        updateTitle(title);
        this.description = description;
        this.projectId = projectId.trim();
        updateDeadline(deadline);
        updatePriority(priority);
        this.status = TaskStatus.NOT_STARTED;
    }

    // Getters
    public String getTaskId() {
        return taskId;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getProjectId() {
        return projectId;
    }

    public String getAssignedStudentId() {
        return assignedStudentId;
    }

    public Deadline getDeadline() {
        return deadline;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public TaskPriority getPriority() {
        return priority;
    }

    // Setters
    public void setTitle(String title) {
        updateTitle(title);
    }

    private void updateTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Task title cannot be empty."
            );
        }
        this.title = title;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setDeadline(Deadline deadline) {
        updateDeadline(deadline);
    }

    private void updateDeadline(Deadline deadline) {
        if (deadline == null) {
            throw new IllegalArgumentException(
                "Deadline cannot be null."
            );
        }
        this.deadline = deadline;
    }

    public void setPriority(TaskPriority priority) {
        updatePriority(priority);
    }

    private void updatePriority(TaskPriority priority) {
        if (priority == null) {
            throw new IllegalArgumentException(
                "Priority cannot be null."
            );
        }
        this.priority = priority;
    }

    public void setStatus(TaskStatus status) {
        if (status == null) {
            throw new IllegalArgumentException(
                "Status cannot be null."
            );
        }
        this.status = status;
    }

    public void assignToStudent(String studentId) {
        if (studentId == null || studentId.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Student ID cannot be empty."
            );
        }
        this.assignedStudentId = studentId;
    }

    public boolean isOverdue() {
        return status != TaskStatus.COMPLETED
                && deadline.isOverdue();
    }

    // Display task information
    @Override
    public String toString() {
        return "Task ID: " + taskId +
               "\nTitle: " + title +
               "\nDescription: " + description +
               "\nProject ID: " + projectId +
               "\nAssigned Student: " +
                    (assignedStudentId == null
                    ? "Not Assigned" : assignedStudentId) +
               "\nDeadline: " + deadline +
               "\nPriority: " + priority +
               "\nStatus: " + status +
               "\nOverdue: " + (isOverdue() ? "Yes" : "No");
    }
}
