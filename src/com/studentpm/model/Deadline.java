package com.studentpm.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** A calendar deadline; today through seven days ahead is considered upcoming. */
public final class Deadline {
    public static final int UPCOMING_WINDOW_DAYS = 7;

    private final LocalDate date;

    public Deadline(LocalDate date) {
        if (date == null) throw new IllegalArgumentException("Deadline date is required.");
        this.date = date;
    }

    public LocalDate getDate() { return date; }

    public boolean isOverdue(LocalDate today) {
        if (today == null) throw new IllegalArgumentException("Current date is required.");
        return date.isBefore(today);
    }

    public boolean isUpcoming(LocalDate today) {
        if (today == null) throw new IllegalArgumentException("Current date is required.");
        long daysUntilDeadline = ChronoUnit.DAYS.between(today, date);
        return daysUntilDeadline >= 0 && daysUntilDeadline <= UPCOMING_WINDOW_DAYS;
    }

    @Override
    public String toString() {
        return date.toString();
    }
}
