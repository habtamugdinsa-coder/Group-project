package com.studentpm.model;

import java.util.OptionalDouble;

/** Assignment counts and weighted completed-work share for one student. */
public final class IndividualContributionReport {
    private final Student student;
    private final int assignedTaskCount;
    private final int completedTaskCount;
    private final int completedPriorityWeight;
    private final int totalCompletedPriorityWeight;

    public IndividualContributionReport(Student student, int assignedTaskCount, int completedTaskCount,
                                        int completedPriorityWeight, int totalCompletedPriorityWeight) {
        this.student = student;
        this.assignedTaskCount = assignedTaskCount;
        this.completedTaskCount = completedTaskCount;
        this.completedPriorityWeight = completedPriorityWeight;
        this.totalCompletedPriorityWeight = totalCompletedPriorityWeight;
    }

    public Student getStudent() { return student; }
    public int getAssignedTaskCount() { return assignedTaskCount; }
    public int getCompletedTaskCount() { return completedTaskCount; }
    public int getCompletedPriorityWeight() { return completedPriorityWeight; }

    public OptionalDouble getContributionPercentage() {
        if (totalCompletedPriorityWeight == 0) return OptionalDouble.empty();
        return OptionalDouble.of(100.0 * completedPriorityWeight / totalCompletedPriorityWeight);
    }
}
