
package com.studentpm.model;

import java.time.LocalDate;

public class Deadline {

    private LocalDate dueDate;

    public Deadline(LocalDate dueDate) {
        updateDueDate(dueDate);
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        updateDueDate(dueDate);
    }

    private void updateDueDate(LocalDate dueDate) {
        if (dueDate == null) {
            throw new IllegalArgumentException(
                "Deadline cannot be empty."
            );
        }

        this.dueDate = dueDate;
    }

    public boolean isOverdue() {
        return dueDate.isBefore(LocalDate.now());
    }

    public boolean isDueToday() {
        return dueDate.equals(LocalDate.now());
    }

    @Override
    public String toString() {
        return dueDate.toString();
    }
}
